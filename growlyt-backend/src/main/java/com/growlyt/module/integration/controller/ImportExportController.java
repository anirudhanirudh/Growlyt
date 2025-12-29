package com.growlyt.module.integration.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.service.ImportExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for data import and export operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Import/Export", description = "Data import and export APIs")
public class ImportExportController {

    private final ImportExportService importExportService;

    // --- Import Endpoints ---

    /**
     * Start import from file.
     */
    @PostMapping(value = "/import/{type}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Start import", description = "Upload a file and start data import")
    public ResponseEntity<ApiResponse<ImportJobResponse>> startImport(
            @PathVariable String type,
            @RequestParam UUID organizationId,
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "config", required = false) StartImportRequest config,
            @AuthenticationPrincipal UserPrincipal principal) {

        if (config == null) {
            config = StartImportRequest.builder().importType(type).build();
        } else {
            config.setImportType(type);
        }

        ImportJobResponse response = importExportService.startImport(
                organizationId, config, file, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Import started"));
    }

    /**
     * Get import job status.
     */
    @GetMapping("/import/jobs/{id}")
    @Operation(summary = "Get import status", description = "Get the status of an import job")
    public ResponseEntity<ApiResponse<ImportJobResponse>> getImportJob(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ImportJobResponse response = importExportService.getImportJob(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List import jobs.
     */
    @GetMapping("/import/jobs")
    @Operation(summary = "List import jobs", description = "Get recent import job history")
    public ResponseEntity<ApiResponse<PagedResponse<ImportJobResponse>>> listImportJobs(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ImportJobResponse> page = importExportService.listImportJobs(
                organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Cancel import job.
     */
    @PostMapping("/import/jobs/{id}/cancel")
    @Operation(summary = "Cancel import", description = "Cancel a pending or processing import job")
    public ResponseEntity<ApiResponse<Void>> cancelImport(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        importExportService.cancelImport(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Import cancelled"));
    }

    // --- Export Endpoints ---

    /**
     * Start export.
     */
    @PostMapping("/export/{type}")
    @Operation(summary = "Start export", description = "Start a data export job")
    public ResponseEntity<ApiResponse<ExportJobResponse>> startExport(
            @PathVariable String type,
            @RequestParam UUID organizationId,
            @Valid @RequestBody(required = false) StartExportRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        if (request == null) {
            request = StartExportRequest.builder()
                    .exportType(type)
                    .format("csv")
                    .build();
        } else {
            request.setExportType(type);
        }

        ExportJobResponse response = importExportService.startExport(
                organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Export started"));
    }

    /**
     * Get export job status.
     */
    @GetMapping("/export/jobs/{id}")
    @Operation(summary = "Get export status", description = "Get the status of an export job")
    public ResponseEntity<ApiResponse<ExportJobResponse>> getExportJob(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExportJobResponse response = importExportService.getExportJob(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List export jobs.
     */
    @GetMapping("/export/jobs")
    @Operation(summary = "List export jobs", description = "Get recent export job history")
    public ResponseEntity<ApiResponse<PagedResponse<ExportJobResponse>>> listExportJobs(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ExportJobResponse> page = importExportService.listExportJobs(
                organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Get downloadable exports.
     */
    @GetMapping("/export/downloads")
    @Operation(summary = "Get downloads", description = "Get list of downloadable export files")
    public ResponseEntity<ApiResponse<List<ExportJobResponse>>> getDownloadableExports(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ExportJobResponse> response = importExportService.getDownloadableExports(
                organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
