package com.growlyt.module.sales.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.mapper.SalesLeadMapper;
import com.growlyt.module.sales.repository.LeadImportRepository;
import com.growlyt.module.sales.repository.SalesLeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

/**
 * Service for Sales Lead management including validation, enrichment, and scoring.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesLeadService {

    private final SalesLeadRepository salesLeadRepository;
    private final LeadImportRepository leadImportRepository;
    private final OrganizationRepository organizationRepository;
    private final SalesLeadMapper mapper;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[1-9]\\d{1,14}$");

    // ==================== CRUD Operations ====================

    @Transactional
    public SalesLeadResponse createLead(CreateSalesLeadRequest request, UUID orgId) {
        log.info("Creating new sales lead for org: {}", orgId);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesLead entity = mapper.toEntity(request);
        entity.setOrganization(org);
        entity.setStatus(SalesLeadStatus.NEW.name());
        entity.setStatusChangedAt(Instant.now());

        // Initial validation
        validateContactInfo(entity);

        SalesLead saved = salesLeadRepository.save(entity);
        log.info("Created lead: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SalesLeadResponse getLead(UUID id, UUID orgId) {
        SalesLead entity = salesLeadRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<SalesLeadResponse> listLeads(UUID orgId, String status, String priority,
                                              String emailValidation, Pageable pageable) {
        Page<SalesLead> page = salesLeadRepository.findWithFilters(orgId, status, priority, emailValidation, pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional
    public SalesLeadResponse updateLead(UUID id, CreateSalesLeadRequest request, UUID orgId) {
        SalesLead entity = salesLeadRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        if (request.getEmail() != null) entity.setEmail(request.getEmail());
        if (request.getPhone() != null) entity.setPhone(request.getPhone());
        if (request.getFirstName() != null) entity.setFirstName(request.getFirstName());
        if (request.getLastName() != null) entity.setLastName(request.getLastName());
        if (request.getCompany() != null) entity.setCompany(request.getCompany());
        if (request.getJobTitle() != null) entity.setJobTitle(request.getJobTitle());
        if (request.getCustomFields() != null) entity.setCustomFields(request.getCustomFields());
        if (request.getTags() != null) entity.setTags(request.getTags());

        SalesLead saved = salesLeadRepository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional
    public void deleteLead(UUID id, UUID orgId) {
        SalesLead entity = salesLeadRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));
        salesLeadRepository.delete(entity);
        log.info("Deleted lead: {} for org: {}", id, orgId);
    }

    // ==================== Import Operations ====================

    @Transactional
    public ImportLeadsResponse importLeads(ImportLeadsRequest request, UUID orgId) {
        log.info("Starting lead import for org: {} from file: {}", orgId, request.getFileUrl());

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        LeadImport importRecord = LeadImport.builder()
                .organization(org)
                .source(request.getSource())
                .fileName(request.getFileName())
                .fileUrl(request.getFileUrl())
                .columnMapping(request.getMapping())
                .status(ImportStatus.PENDING.name())
                .build();

        importRecord = leadImportRepository.save(importRecord);
        importRecord.start();

        // In production, this would parse the file and import leads
        // For now, return the import record status
        importRecord.complete();
        leadImportRepository.save(importRecord);

        return ImportLeadsResponse.builder()
                .importId(importRecord.getId())
                .status(importRecord.getStatus())
                .totalRows(importRecord.getTotalRows())
                .processed(importRecord.getProcessedRows())
                .valid(importRecord.getValidRows())
                .invalid(importRecord.getInvalidRows())
                .duplicates(importRecord.getDuplicateRows())
                .estimatedTimeSeconds(importRecord.getEstimatedTimeRemainingSeconds())
                .build();
    }

    @Transactional(readOnly = true)
    public ImportLeadsResponse getImportStatus(UUID importId, UUID orgId) {
        LeadImport importRecord = leadImportRepository.findById(importId)
                .filter(i -> i.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Import not found: " + importId));

        return ImportLeadsResponse.builder()
                .importId(importRecord.getId())
                .status(importRecord.getStatus())
                .totalRows(importRecord.getTotalRows())
                .processed(importRecord.getProcessedRows())
                .valid(importRecord.getValidRows())
                .invalid(importRecord.getInvalidRows())
                .duplicates(importRecord.getDuplicateRows())
                .estimatedTimeSeconds(importRecord.getEstimatedTimeRemainingSeconds())
                .build();
    }

    // ==================== Validation Operations ====================

    @Transactional
    public ValidateLeadResponse validateLead(UUID id, UUID orgId) {
        log.info("Validating lead: {}", id);

        SalesLead entity = salesLeadRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        entity.setStatus(SalesLeadStatus.VALIDATING.name());
        entity.setStatusChangedAt(Instant.now());

        ValidateLeadResponse.EmailValidationResult emailResult = null;
        ValidateLeadResponse.PhoneValidationResult phoneResult = null;

        // Validate email
        if (entity.getEmail() != null) {
            emailResult = validateEmail(entity.getEmail());
            entity.setEmailValidation(emailResult.getStatus());
        }

        // Validate phone
        if (entity.getPhone() != null) {
            phoneResult = validatePhone(entity.getPhone());
            entity.setPhoneValidation(phoneResult.getStatus());
            entity.setPhoneType(phoneResult.getType());
        }

        entity.setStatus(SalesLeadStatus.VALIDATED.name());
        entity.setStatusChangedAt(Instant.now());
        salesLeadRepository.save(entity);

        return ValidateLeadResponse.builder()
                .leadId(id)
                .emailValidation(emailResult)
                .phoneValidation(phoneResult)
                .overallStatus(determineOverallStatus(emailResult, phoneResult))
                .build();
    }

    private ValidateLeadResponse.EmailValidationResult validateEmail(String email) {
        boolean formatValid = EMAIL_PATTERN.matcher(email).matches();
        String domain = email.substring(email.indexOf('@') + 1);

        List<String> disposableDomains = List.of("mailinator.com", "guerrillamail.com", "tempmail.com");
        boolean isDisposable = disposableDomains.stream()
                .anyMatch(d -> domain.toLowerCase().endsWith(d));

        String status = formatValid && !isDisposable ? ValidationStatus.VALID.name() : ValidationStatus.INVALID.name();

        return ValidateLeadResponse.EmailValidationResult.builder()
                .status(status)
                .deliverable(formatValid && !isDisposable)
                .format(formatValid ? "VALID" : "INVALID")
                .mxRecords(formatValid)
                .disposable(isDisposable)
                .catchAll(false)
                .build();
    }

    private ValidateLeadResponse.PhoneValidationResult validatePhone(String phone) {
        String normalized = phone.replaceAll("[^0-9+]", "");
        boolean formatValid = PHONE_PATTERN.matcher(normalized).matches();

        String countryCode = "US";
        if (normalized.startsWith("+1")) countryCode = "US";
        else if (normalized.startsWith("+44")) countryCode = "GB";
        else if (normalized.startsWith("+91")) countryCode = "IN";

        return ValidateLeadResponse.PhoneValidationResult.builder()
                .status(formatValid ? ValidationStatus.VALID.name() : ValidationStatus.INVALID.name())
                .type("MOBILE")
                .lineType("MOBILE")
                .countryCode(countryCode)
                .formatted(phone)
                .build();
    }

    private String determineOverallStatus(ValidateLeadResponse.EmailValidationResult email,
                                          ValidateLeadResponse.PhoneValidationResult phone) {
        if (email != null && ValidationStatus.VALID.name().equals(email.getStatus()) &&
            phone != null && ValidationStatus.VALID.name().equals(phone.getStatus())) {
            return "FULLY_VALIDATED";
        }
        if ((email != null && ValidationStatus.VALID.name().equals(email.getStatus())) ||
            (phone != null && ValidationStatus.VALID.name().equals(phone.getStatus()))) {
            return "PARTIALLY_VALIDATED";
        }
        return "VALIDATION_FAILED";
    }

    private void validateContactInfo(SalesLead entity) {
        if (entity.getEmail() != null) {
            entity.setEmailValidation(
                    EMAIL_PATTERN.matcher(entity.getEmail()).matches() ?
                            ValidationStatus.VALID.name() : ValidationStatus.INVALID.name());
        }
        if (entity.getPhone() != null) {
            String normalized = entity.getPhone().replaceAll("[^0-9+]", "");
            entity.setPhoneValidation(
                    PHONE_PATTERN.matcher(normalized).matches() ?
                            ValidationStatus.VALID.name() : ValidationStatus.INVALID.name());
        }
    }

    // ==================== Enrichment Operations ====================

    @Transactional
    public EnrichLeadResponse enrichLead(UUID id, UUID orgId) {
        log.info("Enriching lead: {}", id);

        SalesLead entity = salesLeadRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        entity.setEnrichmentStatus("ENRICHING");

        // Mock enrichment
        Map<String, Object> enrichedData = performEnrichment(entity);
        entity.setEnrichedData(enrichedData);
        entity.setEnrichmentStatus("ENRICHED");

        if (enrichedData.containsKey("linkedinUrl")) {
            entity.setLinkedinUrl((String) enrichedData.get("linkedinUrl"));
        }
        if (enrichedData.containsKey("industry")) {
            entity.setCompanyIndustry((String) enrichedData.get("industry"));
        }
        if (enrichedData.containsKey("companySize")) {
            entity.setCompanySize((String) enrichedData.get("companySize"));
        }

        entity.setStatus(SalesLeadStatus.ENRICHED.name());
        entity.setStatusChangedAt(Instant.now());
        salesLeadRepository.save(entity);

        return EnrichLeadResponse.builder()
                .leadId(id)
                .status("ENRICHED")
                .person(EnrichLeadResponse.PersonData.builder()
                        .fullName(entity.getFullName())
                        .linkedinUrl(entity.getLinkedinUrl())
                        .title(entity.getJobTitle())
                        .seniority((String) enrichedData.get("seniority"))
                        .department((String) enrichedData.get("department"))
                        .build())
                .company(EnrichLeadResponse.CompanyData.builder()
                        .name(entity.getCompany())
                        .industry(entity.getCompanyIndustry())
                        .size(entity.getCompanySize())
                        .website((String) enrichedData.get("website"))
                        .build())
                .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> performEnrichment(SalesLead entity) {
        Map<String, Object> data = new HashMap<>();
        data.put("linkedinUrl", "https://linkedin.com/in/" +
                (entity.getFirstName() != null ? entity.getFirstName().toLowerCase() : "user"));
        data.put("seniority", determineSeniority(entity.getJobTitle()));
        data.put("department", determineDepartment(entity.getJobTitle()));
        data.put("industry", "Technology");
        data.put("companySize", "51-200");
        data.put("website", "https://" + (entity.getCompany() != null ?
                entity.getCompany().toLowerCase().replaceAll("\\s+", "") + ".com" : "company.com"));
        return data;
    }

    private String determineSeniority(String title) {
        if (title == null) return "UNKNOWN";
        String lower = title.toLowerCase();
        if (lower.contains("ceo") || lower.contains("founder")) return "C_LEVEL";
        if (lower.contains("vp") || lower.contains("director")) return "VP";
        if (lower.contains("manager") || lower.contains("head")) return "MANAGER";
        if (lower.contains("senior") || lower.contains("lead")) return "SENIOR";
        return "INDIVIDUAL_CONTRIBUTOR";
    }

    private String determineDepartment(String title) {
        if (title == null) return "UNKNOWN";
        String lower = title.toLowerCase();
        if (lower.contains("engineer") || lower.contains("developer")) return "ENGINEERING";
        if (lower.contains("sales") || lower.contains("account")) return "SALES";
        if (lower.contains("marketing")) return "MARKETING";
        return "OTHER";
    }

    // ==================== Scoring Operations ====================

    @Transactional
    public SalesLeadResponse scoreLead(UUID id, UUID orgId) {
        log.info("Scoring lead: {}", id);

        SalesLead entity = salesLeadRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        int fitScore = calculateFitScore(entity);
        entity.setFitScore(fitScore);

        int intentScore = calculateIntentScore(entity);
        entity.setIntentScore(intentScore);

        int timingScore = calculateTimingScore(entity);
        entity.setTimingScore(timingScore);

        int totalScore = (fitScore + intentScore + timingScore) / 3;
        entity.setTotalScore(totalScore);
        entity.setPriority(LeadPriority.fromScore(totalScore).name());
        entity.setConversionProbability(BigDecimal.valueOf(totalScore / 100.0));

        entity.setStatus(SalesLeadStatus.SCORED.name());
        entity.setStatusChangedAt(Instant.now());
        salesLeadRepository.save(entity);

        return mapper.toResponse(entity);
    }

    private int calculateFitScore(SalesLead entity) {
        int score = 50;
        String seniority = determineSeniority(entity.getJobTitle());
        score += switch (seniority) {
            case "C_LEVEL" -> 30;
            case "VP" -> 25;
            case "MANAGER" -> 15;
            case "SENIOR" -> 10;
            default -> 0;
        };
        if (ValidationStatus.VALID.name().equals(entity.getEmailValidation())) score += 5;
        if (ValidationStatus.VALID.name().equals(entity.getPhoneValidation())) score += 5;
        return Math.min(100, score);
    }

    private int calculateIntentScore(SalesLead entity) {
        int score = 30;
        if (entity.getSource() != null) {
            score += switch (entity.getSource().toUpperCase()) {
                case "DEMO_REQUEST" -> 40;
                case "CONTACT_FORM" -> 30;
                case "WEBINAR" -> 25;
                case "REFERRAL" -> 35;
                default -> 10;
            };
        }
        return Math.min(100, score);
    }

    private int calculateTimingScore(SalesLead entity) {
        int score = 50;
        if (entity.getCreatedAt() != null) {
            long daysSinceCreation = java.time.Duration.between(
                    entity.getCreatedAt(), Instant.now()).toDays();
            if (daysSinceCreation < 7) score += 30;
            else if (daysSinceCreation < 30) score += 15;
        }
        return Math.min(100, score);
    }

    // ==================== Queue Management ====================

    @Transactional(readOnly = true)
    public List<SalesLeadResponse> getHotLeads(UUID orgId, int limit) {
        List<SalesLead> hotLeads = salesLeadRepository.findHotLeadsReadyToCall(orgId, Pageable.ofSize(limit));
        return mapper.toResponseList(hotLeads);
    }

    @Transactional(readOnly = true)
    public List<SalesLeadResponse> getLeadsPendingValidation(UUID orgId) {
        List<SalesLead> leads = salesLeadRepository.findPendingValidation(orgId);
        return mapper.toResponseList(leads);
    }

    @Async
    @Transactional
    public CompletableFuture<Void> batchValidate(UUID orgId) {
        log.info("Starting batch validation for org: {}", orgId);
        List<SalesLead> pending = salesLeadRepository.findPendingValidation(orgId);

        for (SalesLead lead : pending) {
            try {
                validateLead(lead.getId(), orgId);
            } catch (Exception e) {
                log.error("Failed to validate lead: {}", lead.getId(), e);
            }
        }

        return CompletableFuture.completedFuture(null);
    }

    @Async
    @Transactional
    public CompletableFuture<Void> batchEnrich(UUID orgId) {
        log.info("Starting batch enrichment for org: {}", orgId);
        List<SalesLead> validated = salesLeadRepository.findPendingEnrichment(orgId);

        for (SalesLead lead : validated) {
            try {
                enrichLead(lead.getId(), orgId);
            } catch (Exception e) {
                log.error("Failed to enrich lead: {}", lead.getId(), e);
            }
        }

        return CompletableFuture.completedFuture(null);
    }
}
