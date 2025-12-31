package com.growlyt.module.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.storage.MinioService;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.ExportJob;
import com.growlyt.module.integration.entity.ImportJob;
import com.growlyt.module.integration.repository.ExportJobRepository;
import com.growlyt.module.integration.repository.ImportJobRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Service for data import and export operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportExportService {

    private final ImportJobRepository importJobRepository;
    private final ExportJobRepository exportJobRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final MinioService minioService;
    private final ObjectMapper objectMapper;

    private static final Set<String> VALID_IMPORT_TYPES = Set.of("leads", "content", "keywords", "contacts");
    private static final Set<String> VALID_EXPORT_TYPES = Set.of("leads", "content", "analytics", "keywords", "full_backup");
    private static final Set<String> VALID_FORMATS = Set.of("csv", "json", "xlsx");

    /**
     * Start an import job from uploaded file.
     */
    @Transactional
    public ImportJobResponse startImport(UUID organizationId, StartImportRequest request,
                                         MultipartFile file, UUID userId) {
        validateAccess(organizationId, userId, "data:import");

        if (!VALID_IMPORT_TYPES.contains(request.getImportType())) {
            throw new BusinessException("INVALID_TYPE", "Invalid import type: " + request.getImportType());
        }

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate file
        if (file == null || file.isEmpty()) {
            throw new BusinessException("FILE_REQUIRED", "File is required for import");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".csv") && !filename.endsWith(".json") && !filename.endsWith(".xlsx"))) {
            throw new BusinessException("INVALID_FILE_TYPE", "Only CSV, JSON, and XLSX files are supported");
        }

        // Upload file to storage
        String fileUrl;
        try {
            String storagePath = String.format("imports/%s/%s_%s",
                    organizationId, UUID.randomUUID(), filename);
            fileUrl = minioService.uploadFile(
                    minioService.getUploadsBucket(),
                    storagePath,
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType());
        } catch (Exception e) {
            log.error("Failed to upload import file: {}", e.getMessage());
            throw new BusinessException("UPLOAD_FAILED", "Failed to upload file");
        }

        // Create import job
        ImportJob job = ImportJob.builder()
                .organization(org)
                .importType(request.getImportType())
                .sourceType("file")
                .fileName(filename)
                .fileSize((int) file.getSize())
                .fileUrl(fileUrl)
                .fieldMapping(request.getFieldMapping())
                .options(request.getOptions() != null ? Map.of(
                        "skipDuplicates", request.getOptions().getSkipDuplicates(),
                        "updateExisting", request.getOptions().getUpdateExisting(),
                        "duplicateField", request.getOptions().getDuplicateField()
                ) : new HashMap<>())
                .createdBy(user)
                .build();

        job = importJobRepository.save(job);

        auditService.logAsync("ImportJob", job.getId(), "CREATE", null,
                Map.of("type", request.getImportType(), "file", filename));

        log.info("Created import job {} for org {}", job.getId(), organizationId);

        // Start async processing
        processImportAsync(job);

        return toImportResponse(job);
    }

    /**
     * Get import job status.
     */
    @Transactional(readOnly = true)
    public ImportJobResponse getImportJob(UUID jobId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "data:import");

        ImportJob job = importJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("ImportJob", "id", jobId));

        if (!job.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Import job does not belong to organization");
        }

        return toImportResponse(job);
    }

    /**
     * List recent import jobs.
     */
    @Transactional(readOnly = true)
    public Page<ImportJobResponse> listImportJobs(UUID organizationId, UUID userId, Pageable pageable) {
        validateAccess(organizationId, userId, "data:import");

        return importJobRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable)
                .map(this::toImportResponse);
    }

    /**
     * Cancel an import job.
     */
    @Transactional
    public void cancelImport(UUID jobId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "data:import");

        ImportJob job = importJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("ImportJob", "id", jobId));

        if (!job.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Import job does not belong to organization");
        }

        if (!"pending".equals(job.getStatus()) && !"processing".equals(job.getStatus())) {
            throw new BusinessException("CANNOT_CANCEL", "Cannot cancel job in status: " + job.getStatus());
        }

        job.setStatus("cancelled");
        job.setCompletedAt(Instant.now());
        importJobRepository.save(job);

        log.info("Cancelled import job {} for org {}", jobId, organizationId);
    }

    /**
     * Start an export job.
     */
    @Transactional
    public ExportJobResponse startExport(UUID organizationId, StartExportRequest request, UUID userId) {
        validateAccess(organizationId, userId, "data:export");

        if (!VALID_EXPORT_TYPES.contains(request.getExportType())) {
            throw new BusinessException("INVALID_TYPE", "Invalid export type: " + request.getExportType());
        }

        if (!VALID_FORMATS.contains(request.getFormat())) {
            throw new BusinessException("INVALID_FORMAT", "Invalid format: " + request.getFormat());
        }

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Create export job
        ExportJob job = ExportJob.builder()
                .organization(org)
                .exportType(request.getExportType())
                .format(request.getFormat())
                .filters(request.getFilters() != null ? Map.of(
                        "dateFrom", request.getFilters().getDateFrom(),
                        "dateTo", request.getFilters().getDateTo(),
                        "status", request.getFilters().getStatus(),
                        "source", request.getFilters().getSource()
                ) : new HashMap<>())
                .fields(request.getFields() != null ? request.getFields() : new ArrayList<>())
                .createdBy(user)
                .build();

        job = exportJobRepository.save(job);

        auditService.logAsync("ExportJob", job.getId(), "CREATE", null,
                Map.of("type", request.getExportType(), "format", request.getFormat()));

        log.info("Created export job {} for org {}", job.getId(), organizationId);

        // Start async processing
        processExportAsync(job);

        return toExportResponse(job);
    }

    /**
     * Get export job status.
     */
    @Transactional(readOnly = true)
    public ExportJobResponse getExportJob(UUID jobId, UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "data:export");

        ExportJob job = exportJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("ExportJob", "id", jobId));

        if (!job.getOrganization().getId().equals(organizationId)) {
            throw new ForbiddenException("Export job does not belong to organization");
        }

        return toExportResponse(job);
    }

    /**
     * List recent export jobs.
     */
    @Transactional(readOnly = true)
    public Page<ExportJobResponse> listExportJobs(UUID organizationId, UUID userId, Pageable pageable) {
        validateAccess(organizationId, userId, "data:export");

        return exportJobRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable)
                .map(this::toExportResponse);
    }

    /**
     * Get downloadable exports.
     */
    @Transactional(readOnly = true)
    public List<ExportJobResponse> getDownloadableExports(UUID organizationId, UUID userId) {
        validateAccess(organizationId, userId, "data:export");

        return exportJobRepository.findDownloadableExports(organizationId, Instant.now()).stream()
                .map(this::toExportResponse)
                .toList();
    }

    // --- Async Processing Methods ---

    @Async
    protected void processImportAsync(ImportJob job) {
        try {
            job.start();
            importJobRepository.save(job);

            log.info("Processing import job {}", job.getId());

            // Simulate import processing
            // In real implementation, download file, parse, and import data
            Thread.sleep(3000);

            // Simulated results
            int totalRecords = 100;
            int successful = 95;
            int failed = 5;

            job.setTotalRecords(totalRecords);
            job.updateProgress(totalRecords, successful, failed);

            // Add some sample errors
            job.addError(10, "Invalid email format", "not-an-email");
            job.addError(25, "Duplicate entry", "john@example.com");
            job.addError(42, "Required field missing", null);
            job.addError(67, "Invalid date format", "not-a-date");
            job.addError(89, "Value too long", "a".repeat(300));

            job.complete();
            importJobRepository.save(job);

            log.info("Import job {} completed: {} successful, {} failed",
                    job.getId(), successful, failed);

        } catch (Exception e) {
            log.error("Import job {} failed: {}", job.getId(), e.getMessage(), e);
            job.fail(e.getMessage());
            importJobRepository.save(job);
        }
    }

    @Async
    protected void processExportAsync(ExportJob job) {
        try {
            job.start();
            exportJobRepository.save(job);

            log.info("Processing export job {}", job.getId());

            // Generate export file
            String format = job.getFormat();
            String exportType = job.getExportType();

            // Simulated data
            List<Map<String, Object>> data = generateSampleData(exportType, 100);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            if ("csv".equals(format)) {
                generateCsvExport(data, outputStream);
            } else if ("json".equals(format)) {
                generateJsonExport(data, outputStream);
            }

            byte[] fileContent = outputStream.toByteArray();

            // Upload to storage
            String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                    .withZone(java.time.ZoneId.systemDefault())
                    .format(Instant.now());
            String fileName = String.format("%s_export_%s.%s", exportType, timestamp, format);
            String storagePath = String.format("exports/%s/%s", job.getOrganization().getId(), fileName);

            String fileUrl = minioService.uploadFile(
                    minioService.getUploadsBucket(),
                    storagePath,
                    new ByteArrayInputStream(fileContent),
                    fileContent.length,
                    "csv".equals(format) ? "text/csv" : "application/json"
            );

            job.complete(fileUrl, fileContent.length, fileName, data.size());
            exportJobRepository.save(job);

            log.info("Export job {} completed: {} records, {} bytes",
                    job.getId(), data.size(), fileContent.length);

        } catch (Exception e) {
            log.error("Export job {} failed: {}", job.getId(), e.getMessage(), e);
            job.fail(e.getMessage());
            exportJobRepository.save(job);
        }
    }

    // --- Private Helper Methods ---

    private void validateAccess(UUID organizationId, UUID userId, String permission) {
        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this organization"));

        List<String> permissions = member.getRole().getPermissions();
        if (!permissions.contains("*") && !permissions.contains(permission)) {
            throw new ForbiddenException("Insufficient permissions");
        }
    }

    private List<Map<String, Object>> generateSampleData(String type, int count) {
        List<Map<String, Object>> data = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            Map<String, Object> row = new LinkedHashMap<>();

            switch (type) {
                case "leads" -> {
                    row.put("id", UUID.randomUUID().toString());
                    row.put("email", "lead" + i + "@example.com");
                    row.put("firstName", "First" + i);
                    row.put("lastName", "Last" + i);
                    row.put("company", "Company " + i);
                    row.put("source", "Website");
                    row.put("score", (int) (Math.random() * 100));
                    row.put("status", i % 3 == 0 ? "qualified" : "new");
                    row.put("createdAt", Instant.now().toString());
                }
                case "content" -> {
                    row.put("id", UUID.randomUUID().toString());
                    row.put("title", "Article Title " + i);
                    row.put("slug", "article-" + i);
                    row.put("status", i % 2 == 0 ? "published" : "draft");
                    row.put("author", "Author " + (i % 5 + 1));
                    row.put("wordCount", 500 + (int) (Math.random() * 1500));
                    row.put("createdAt", Instant.now().toString());
                }
                case "keywords" -> {
                    row.put("id", UUID.randomUUID().toString());
                    row.put("keyword", "keyword " + i);
                    row.put("searchVolume", 100 + (int) (Math.random() * 10000));
                    row.put("difficulty", (int) (Math.random() * 100));
                    row.put("currentRank", i % 10 == 0 ? null : (int) (Math.random() * 50) + 1);
                    row.put("url", "https://example.com/page-" + i);
                }
                default -> {
                    row.put("id", i);
                    row.put("data", "Sample data " + i);
                }
            }

            data.add(row);
        }

        return data;
    }

    private void generateCsvExport(List<Map<String, Object>> data, OutputStream outputStream) throws IOException {
        if (data.isEmpty()) {
            return;
        }

        try (Writer writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(
                     data.get(0).keySet().toArray(new String[0])))) {

            for (Map<String, Object> row : data) {
                printer.printRecord(row.values());
            }
        }
    }

    private void generateJsonExport(List<Map<String, Object>> data, OutputStream outputStream) throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputStream, data);
    }

    private ImportJobResponse toImportResponse(ImportJob job) {
        return ImportJobResponse.builder()
                .id(job.getId())
                .importType(job.getImportType())
                .sourceType(job.getSourceType())
                .fileName(job.getFileName())
                .fileSize(job.getFileSize())
                .status(job.getStatus())
                .totalRecords(job.getTotalRecords())
                .processedRecords(job.getProcessedRecords())
                .successfulRecords(job.getSuccessfulRecords())
                .failedRecords(job.getFailedRecords())
                .progressPercentage(job.getProgressPercentage())
                .errorLog(job.getErrorLog())
                .fieldMapping(job.getFieldMapping())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .durationMs(job.getDurationMs())
                .createdAt(job.getCreatedAt())
                .createdBy(job.getCreatedBy() != null ? job.getCreatedBy().getId() : null)
                .build();
    }

    private ExportJobResponse toExportResponse(ExportJob job) {
        return ExportJobResponse.builder()
                .id(job.getId())
                .exportType(job.getExportType())
                .format(job.getFormat())
                .status(job.getStatus())
                .totalRecords(job.getTotalRecords())
                .fileUrl(job.isReadyForDownload() ? job.getFileUrl() : null)
                .fileSize(job.getFileSize())
                .fileSizeFormatted(job.getFormattedFileSize())
                .fileName(job.getFileName())
                .expiresAt(job.getExpiresAt())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .durationMs(job.getDurationMs())
                .createdAt(job.getCreatedAt())
                .createdBy(job.getCreatedBy() != null ? job.getCreatedBy().getId() : null)
                .build();
    }
}
