package com.growlyt.module.sales.service;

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
    private final SalesLeadMapper mapper;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[1-9]\\d{1,14}$");

    // ==================== CRUD Operations ====================

    @Transactional
    public SalesLeadResponse createLead(CreateSalesLeadRequest request, Long orgId) {
        log.info("Creating new sales lead for org: {}", orgId);

        SalesLead entity = mapper.toEntity(request);
        entity.setOrganizationId(orgId);
        entity.setStatus(SalesLeadStatus.NEW.name());
        entity.setStatusChangedAt(Instant.now());

        // Initial validation
        validateContactInfo(entity);

        SalesLead saved = salesLeadRepository.save(entity);
        log.info("Created lead: {} for org: {}", saved.getId(), orgId);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SalesLeadResponse getLead(Long id, Long orgId) {
        SalesLead entity = salesLeadRepository.findById(id)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<SalesLeadResponse> listLeads(Long orgId, String status, String priority,
                                              String search, Pageable pageable) {
        Page<SalesLead> page = salesLeadRepository.findByFilters(orgId, status, priority, search, pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional
    public SalesLeadResponse updateLead(Long id, CreateSalesLeadRequest request, Long orgId) {
        SalesLead entity = salesLeadRepository.findById(id)
                .filter(l -> l.getOrganizationId().equals(orgId))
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
    public void deleteLead(Long id, Long orgId) {
        SalesLead entity = salesLeadRepository.findById(id)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));
        salesLeadRepository.delete(entity);
        log.info("Deleted lead: {} for org: {}", id, orgId);
    }

    // ==================== Import Operations ====================

    @Transactional
    public ImportLeadsResponse importLeads(ImportLeadsRequest request, Long orgId, Long userId) {
        log.info("Starting lead import for org: {}, leads: {}", orgId, request.getLeads().size());

        LeadImport importRecord = LeadImport.builder()
                .organizationId(orgId)
                .createdBy(userId)
                .source(request.getSource())
                .totalRecords(request.getLeads().size())
                .status(ImportStatus.PROCESSING.name())
                .startedAt(Instant.now())
                .build();
        importRecord = leadImportRepository.save(importRecord);

        int imported = 0;
        int duplicates = 0;
        int invalid = 0;
        List<ImportLeadsResponse.ImportError> errors = new ArrayList<>();

        for (int i = 0; i < request.getLeads().size(); i++) {
            CreateSalesLeadRequest leadRequest = request.getLeads().get(i);
            try {
                // Check for duplicates
                if (isDuplicate(leadRequest, orgId)) {
                    duplicates++;
                    if (request.getSkipDuplicates()) {
                        continue;
                    }
                }

                createLead(leadRequest, orgId);
                imported++;
            } catch (Exception e) {
                invalid++;
                errors.add(ImportLeadsResponse.ImportError.builder()
                        .row(i + 1)
                        .field(null)
                        .message(e.getMessage())
                        .build());
            }
        }

        // Update import record
        importRecord.setProcessedRecords(imported);
        importRecord.setDuplicateRecords(duplicates);
        importRecord.setErrorRecords(invalid);
        importRecord.setStatus(ImportStatus.COMPLETED.name());
        importRecord.setCompletedAt(Instant.now());
        leadImportRepository.save(importRecord);

        return ImportLeadsResponse.builder()
                .importId(importRecord.getId())
                .totalRecords(request.getLeads().size())
                .importedRecords(imported)
                .duplicateRecords(duplicates)
                .errorRecords(invalid)
                .errors(errors)
                .build();
    }

    private boolean isDuplicate(CreateSalesLeadRequest request, Long orgId) {
        if (request.getEmail() != null) {
            return salesLeadRepository.existsByOrganizationIdAndEmail(orgId, request.getEmail());
        }
        if (request.getPhone() != null) {
            return salesLeadRepository.existsByOrganizationIdAndPhone(orgId, request.getPhone());
        }
        return false;
    }

    // ==================== Validation Operations ====================

    @Transactional
    public ValidateLeadResponse validateLead(Long id, Long orgId) {
        log.info("Validating lead: {}", id);

        SalesLead entity = salesLeadRepository.findById(id)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        entity.setStatus(SalesLeadStatus.VALIDATING.name());
        entity.setStatusChangedAt(Instant.now());

        ValidateLeadResponse.EmailValidationResult emailResult = null;
        ValidateLeadResponse.PhoneValidationResult phoneResult = null;

        // Validate email
        if (entity.getEmail() != null) {
            emailResult = validateEmail(entity.getEmail());
            entity.setEmailValidation(emailResult.getStatus());
            entity.setEmailValidationDetails(Map.of(
                    "deliverable", emailResult.getDeliverable(),
                    "format", emailResult.getFormat(),
                    "mxRecords", emailResult.getMxRecords(),
                    "disposable", emailResult.getDisposable(),
                    "catchAll", emailResult.getCatchAll()
            ));
        }

        // Validate phone
        if (entity.getPhone() != null) {
            phoneResult = validatePhone(entity.getPhone());
            entity.setPhoneValidation(phoneResult.getStatus());
            entity.setPhoneType(phoneResult.getType());
            entity.setPhoneValidationDetails(Map.of(
                    "carrier", phoneResult.getCarrier() != null ? phoneResult.getCarrier() : "",
                    "lineType", phoneResult.getLineType() != null ? phoneResult.getLineType() : "",
                    "countryCode", phoneResult.getCountryCode() != null ? phoneResult.getCountryCode() : ""
            ));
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
        // Basic email validation - in production would use external service
        boolean formatValid = EMAIL_PATTERN.matcher(email).matches();
        String domain = email.substring(email.indexOf('@') + 1);

        // Check for disposable email domains
        List<String> disposableDomains = List.of("mailinator.com", "guerrillamail.com", "tempmail.com");
        boolean isDisposable = disposableDomains.stream()
                .anyMatch(d -> domain.toLowerCase().endsWith(d));

        // Check for role-based emails
        List<String> rolePrefixes = List.of("info@", "admin@", "support@", "sales@", "contact@");
        boolean isRole = rolePrefixes.stream()
                .anyMatch(p -> email.toLowerCase().startsWith(p));

        String status = formatValid && !isDisposable ? ValidationStatus.VALID.name() : ValidationStatus.INVALID.name();

        return ValidateLeadResponse.EmailValidationResult.builder()
                .status(status)
                .deliverable(formatValid && !isDisposable)
                .format(formatValid ? "VALID" : "INVALID")
                .mxRecords(formatValid) // Would check actual MX records in production
                .disposable(isDisposable)
                .role(isRole)
                .catchAll(false)
                .provider(determineEmailProvider(domain))
                .build();
    }

    private ValidateLeadResponse.PhoneValidationResult validatePhone(String phone) {
        // Basic phone validation - in production would use Twilio Lookup
        String normalized = phone.replaceAll("[^0-9+]", "");
        boolean formatValid = PHONE_PATTERN.matcher(normalized).matches();

        String countryCode = "US";
        if (normalized.startsWith("+1")) {
            countryCode = "US";
        } else if (normalized.startsWith("+44")) {
            countryCode = "GB";
        } else if (normalized.startsWith("+91")) {
            countryCode = "IN";
        }

        return ValidateLeadResponse.PhoneValidationResult.builder()
                .status(formatValid ? ValidationStatus.VALID.name() : ValidationStatus.INVALID.name())
                .type("MOBILE") // Would detect in production
                .carrier(null)
                .lineType("MOBILE")
                .countryCode(countryCode)
                .formatted(formatPhoneNumber(normalized))
                .build();
    }

    private String determineEmailProvider(String domain) {
        if (domain.contains("gmail")) return "GMAIL";
        if (domain.contains("outlook") || domain.contains("hotmail")) return "MICROSOFT";
        if (domain.contains("yahoo")) return "YAHOO";
        return "OTHER";
    }

    private String formatPhoneNumber(String phone) {
        if (phone.length() == 10) {
            return String.format("(%s) %s-%s",
                    phone.substring(0, 3),
                    phone.substring(3, 6),
                    phone.substring(6));
        }
        return phone;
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
    public EnrichLeadResponse enrichLead(Long id, Long orgId) {
        log.info("Enriching lead: {}", id);

        SalesLead entity = salesLeadRepository.findById(id)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        entity.setEnrichmentStatus("ENRICHING");

        // Mock enrichment - in production would use Clearbit, Apollo, etc.
        Map<String, Object> enrichedData = performEnrichment(entity);

        entity.setEnrichedData(enrichedData);
        entity.setEnrichmentStatus("ENRICHED");

        // Update entity with enriched data
        if (enrichedData.containsKey("linkedinUrl")) {
            entity.setLinkedinUrl((String) enrichedData.get("linkedinUrl"));
        }
        if (enrichedData.containsKey("industry")) {
            entity.setCompanyIndustry((String) enrichedData.get("industry"));
        }
        if (enrichedData.containsKey("companySize")) {
            entity.setCompanySize((String) enrichedData.get("companySize"));
        }
        if (enrichedData.containsKey("revenue")) {
            entity.setCompanyRevenue((String) enrichedData.get("revenue"));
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
                        .revenue(entity.getCompanyRevenue())
                        .website((String) enrichedData.get("website"))
                        .linkedinUrl((String) enrichedData.get("companyLinkedin"))
                        .technologies((List<String>) enrichedData.get("technologies"))
                        .build())
                .build();
    }

    private Map<String, Object> performEnrichment(SalesLead entity) {
        // Mock enrichment data - in production would call external APIs
        Map<String, Object> data = new HashMap<>();
        data.put("linkedinUrl", "https://linkedin.com/in/" +
                (entity.getFirstName() != null ? entity.getFirstName().toLowerCase() : "user"));
        data.put("seniority", determineSeniority(entity.getJobTitle()));
        data.put("department", determineDepartment(entity.getJobTitle()));
        data.put("industry", "Technology");
        data.put("companySize", "51-200");
        data.put("revenue", "$10M-$50M");
        data.put("website", "https://" + (entity.getCompany() != null ?
                entity.getCompany().toLowerCase().replaceAll("\\s+", "") + ".com" : "company.com"));
        data.put("technologies", List.of("AWS", "React", "PostgreSQL"));
        return data;
    }

    private String determineSeniority(String title) {
        if (title == null) return "UNKNOWN";
        String lower = title.toLowerCase();
        if (lower.contains("ceo") || lower.contains("founder") || lower.contains("president")) {
            return "C_LEVEL";
        }
        if (lower.contains("vp") || lower.contains("vice president") || lower.contains("director")) {
            return "VP";
        }
        if (lower.contains("manager") || lower.contains("head")) {
            return "MANAGER";
        }
        if (lower.contains("senior") || lower.contains("lead")) {
            return "SENIOR";
        }
        return "INDIVIDUAL_CONTRIBUTOR";
    }

    private String determineDepartment(String title) {
        if (title == null) return "UNKNOWN";
        String lower = title.toLowerCase();
        if (lower.contains("engineer") || lower.contains("developer") || lower.contains("tech")) {
            return "ENGINEERING";
        }
        if (lower.contains("sales") || lower.contains("account")) {
            return "SALES";
        }
        if (lower.contains("marketing")) {
            return "MARKETING";
        }
        if (lower.contains("finance") || lower.contains("accounting")) {
            return "FINANCE";
        }
        if (lower.contains("hr") || lower.contains("human")) {
            return "HR";
        }
        return "OTHER";
    }

    // ==================== Scoring Operations ====================

    @Transactional
    public SalesLeadResponse scoreLead(Long id, Long orgId) {
        log.info("Scoring lead: {}", id);

        SalesLead entity = salesLeadRepository.findById(id)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + id));

        // Calculate fit score (0-100)
        int fitScore = calculateFitScore(entity);
        entity.setFitScore(fitScore);

        // Calculate intent score (0-100)
        int intentScore = calculateIntentScore(entity);
        entity.setIntentScore(intentScore);

        // Calculate timing score (0-100)
        int timingScore = calculateTimingScore(entity);
        entity.setTimingScore(timingScore);

        // Calculate total score
        int totalScore = (fitScore + intentScore + timingScore) / 3;
        entity.setTotalScore(totalScore);

        // Determine priority
        entity.setPriority(LeadPriority.fromScore(totalScore).name());

        // Calculate conversion probability
        entity.setConversionProbability(BigDecimal.valueOf(totalScore / 100.0));

        // Estimate deal value
        entity.setPredictedDealValue(estimateDealValue(entity));

        // Determine best contact time and channel
        entity.setBestContactTime(determineBestContactTime(entity));
        entity.setBestContactChannel(determineBestChannel(entity));

        entity.setStatus(SalesLeadStatus.SCORED.name());
        entity.setStatusChangedAt(Instant.now());
        salesLeadRepository.save(entity);

        return mapper.toResponse(entity);
    }

    private int calculateFitScore(SalesLead entity) {
        int score = 50; // Base score

        // Job title seniority
        String seniority = determineSeniority(entity.getJobTitle());
        score += switch (seniority) {
            case "C_LEVEL" -> 30;
            case "VP" -> 25;
            case "MANAGER" -> 15;
            case "SENIOR" -> 10;
            default -> 0;
        };

        // Company size
        if (entity.getCompanySize() != null) {
            if (entity.getCompanySize().contains("500") || entity.getCompanySize().contains("1000")) {
                score += 15;
            } else if (entity.getCompanySize().contains("200") || entity.getCompanySize().contains("100")) {
                score += 10;
            }
        }

        // Valid contact info
        if (ValidationStatus.VALID.name().equals(entity.getEmailValidation())) {
            score += 5;
        }
        if (ValidationStatus.VALID.name().equals(entity.getPhoneValidation())) {
            score += 5;
        }

        return Math.min(100, score);
    }

    private int calculateIntentScore(SalesLead entity) {
        int score = 30; // Base score

        // Source-based scoring
        if (entity.getSource() != null) {
            score += switch (entity.getSource().toUpperCase()) {
                case "DEMO_REQUEST" -> 40;
                case "CONTACT_FORM" -> 30;
                case "WEBINAR" -> 25;
                case "WHITEPAPER" -> 20;
                case "REFERRAL" -> 35;
                case "COLD_OUTREACH" -> 5;
                default -> 10;
            };
        }

        // Engagement-based scoring
        if (entity.getEmailAttempts() != null && entity.getEmailAttempts() > 0) {
            score += Math.min(20, entity.getEmailAttempts() * 5);
        }

        return Math.min(100, score);
    }

    private int calculateTimingScore(SalesLead entity) {
        int score = 50; // Base score

        // Recent creation is better
        if (entity.getCreatedAt() != null) {
            long daysSinceCreation = java.time.Duration.between(
                    entity.getCreatedAt(), Instant.now()).toDays();
            if (daysSinceCreation < 7) {
                score += 30;
            } else if (daysSinceCreation < 30) {
                score += 15;
            }
        }

        // Recent contact is better
        if (entity.getLastContactedAt() != null) {
            long daysSinceContact = java.time.Duration.between(
                    entity.getLastContactedAt(), Instant.now()).toDays();
            if (daysSinceContact < 3) {
                score += 20;
            } else if (daysSinceContact < 7) {
                score += 10;
            }
        }

        return Math.min(100, score);
    }

    private BigDecimal estimateDealValue(SalesLead entity) {
        BigDecimal baseValue = BigDecimal.valueOf(5000);

        // Adjust based on company size
        if (entity.getCompanySize() != null) {
            if (entity.getCompanySize().contains("500") || entity.getCompanySize().contains("1000")) {
                baseValue = baseValue.multiply(BigDecimal.valueOf(5));
            } else if (entity.getCompanySize().contains("200")) {
                baseValue = baseValue.multiply(BigDecimal.valueOf(3));
            } else if (entity.getCompanySize().contains("100")) {
                baseValue = baseValue.multiply(BigDecimal.valueOf(2));
            }
        }

        return baseValue;
    }

    private String determineBestContactTime(SalesLead entity) {
        // In production, would analyze engagement patterns
        return "10:00-11:00 AM " + (entity.getPhoneValidationDetails() != null &&
                entity.getPhoneValidationDetails().containsKey("timezone") ?
                entity.getPhoneValidationDetails().get("timezone") : "EST");
    }

    private String determineBestChannel(SalesLead entity) {
        if (ValidationStatus.VALID.name().equals(entity.getPhoneValidation()) &&
            "MOBILE".equals(entity.getPhoneType())) {
            return "PHONE";
        }
        if (ValidationStatus.VALID.name().equals(entity.getEmailValidation())) {
            return "EMAIL";
        }
        return "MULTI_CHANNEL";
    }

    // ==================== Queue Management ====================

    @Transactional(readOnly = true)
    public List<SalesLeadResponse> getHotLeads(Long orgId, int limit) {
        List<SalesLead> hotLeads = salesLeadRepository.findHotLeads(orgId, Pageable.ofSize(limit));
        return mapper.toResponseList(hotLeads);
    }

    @Transactional(readOnly = true)
    public List<SalesLeadResponse> getLeadsPendingValidation(Long orgId) {
        List<SalesLead> leads = salesLeadRepository.findPendingValidation(orgId);
        return mapper.toResponseList(leads);
    }

    @Async
    @Transactional
    public CompletableFuture<Void> batchValidate(Long orgId) {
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
    public CompletableFuture<Void> batchEnrich(Long orgId) {
        log.info("Starting batch enrichment for org: {}", orgId);
        List<SalesLead> validated = salesLeadRepository.findByOrganizationIdAndStatus(
                orgId, SalesLeadStatus.VALIDATED.name());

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
