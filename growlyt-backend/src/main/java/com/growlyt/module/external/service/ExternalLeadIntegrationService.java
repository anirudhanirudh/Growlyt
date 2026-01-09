package com.growlyt.module.external.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.entity.EmbedForm;
import com.growlyt.module.external.entity.ExternalLead;
import com.growlyt.module.external.entity.ExternalSite;
import com.growlyt.module.external.repository.EmbedFormRepository;
import com.growlyt.module.external.repository.ExternalLeadRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.lead.entity.Lead;
import com.growlyt.module.lead.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Service for External Site Lead Management Integration (BE-350).
 * Enables full lead management capabilities for external sites.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalLeadIntegrationService {

    private final ExternalSiteRepository externalSiteRepository;
    private final ExternalLeadRepository externalLeadRepository;
    private final EmbedFormRepository embedFormRepository;
    private final LeadRepository leadRepository;

    /**
     * Process external form submission with full lead management.
     */
    @Transactional
    public ExternalLead processFormSubmission(
            UUID organizationId,
            UUID formId,
            Map<String, Object> formData,
            String sourceUrl,
            Map<String, String> utmParams) {

        EmbedForm form = embedFormRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));

        log.info("Processing form submission for form: {}", form.getName());

        // Extract common fields from form data
        String email = extractString(formData, "email");
        String firstName = extractString(formData, "firstName", "first_name");
        String lastName = extractString(formData, "lastName", "last_name");
        String phone = extractString(formData, "phone", "telephone");
        String company = extractString(formData, "company", "organization");

        // Find or create main lead
        Lead mainLead = null;
        if (email != null && !email.isBlank()) {
            mainLead = leadRepository.findByOrganizationIdAndEmail(organizationId, email)
                    .orElseGet(() -> createMainLead(organizationId, email, firstName, lastName, phone, company));
        }

        // Create external lead record
        ExternalLead externalLead = ExternalLead.builder()
                .organizationId(organizationId)
                .externalSiteId(form.getExternalSiteId())
                .embedFormId(formId)
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .company(company)
                .sourceUrl(sourceUrl)
                .sourcePage(extractPageTitle(sourceUrl))
                .utmSource(utmParams != null ? utmParams.get("utm_source") : null)
                .utmMedium(utmParams != null ? utmParams.get("utm_medium") : null)
                .utmCampaign(utmParams != null ? utmParams.get("utm_campaign") : null)
                .formData(formData)
                .status("NEW")
                .score(calculateInitialScore(form, formData))
                .syncedToMainLeads(mainLead != null)
                .mainLeadId(mainLead != null ? mainLead.getId() : null)
                .build();

        externalLead = externalLeadRepository.save(externalLead);

        // Update form submission count
        embedFormRepository.incrementSubmissionCount(formId);

        log.info("Created external lead {} from form {}", externalLead.getId(), formId);

        return externalLead;
    }

    /**
     * Get external leads for an organization.
     */
    @Transactional(readOnly = true)
    public Page<ExternalLead> getExternalLeads(
            UUID organizationId,
            UUID externalSiteId,
            String status,
            Pageable pageable) {

        if (externalSiteId != null) {
            if (status != null) {
                return externalLeadRepository.findByOrganizationIdAndExternalSiteIdAndStatus(
                        organizationId, externalSiteId, status, pageable);
            }
            return externalLeadRepository.findByOrganizationIdAndExternalSiteId(
                    organizationId, externalSiteId, pageable);
        }

        if (status != null) {
            return externalLeadRepository.findByOrganizationIdAndStatus(
                    organizationId, status, pageable);
        }

        return externalLeadRepository.findByOrganizationId(organizationId, pageable);
    }

    /**
     * Get external lead by ID.
     */
    @Transactional(readOnly = true)
    public ExternalLead getExternalLead(UUID organizationId, UUID leadId) {
        return externalLeadRepository.findByIdAndOrganizationId(leadId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External lead not found"));
    }

    /**
     * Update external lead status.
     */
    @Transactional
    public ExternalLead updateLeadStatus(UUID organizationId, UUID leadId, String status) {
        ExternalLead lead = getExternalLead(organizationId, leadId);
        lead.setStatus(status);
        return externalLeadRepository.save(lead);
    }

    /**
     * Sync external lead to main leads.
     */
    @Transactional
    public ExternalLead syncToMainLead(UUID organizationId, UUID externalLeadId) {
        ExternalLead externalLead = getExternalLead(organizationId, externalLeadId);

        if (externalLead.getSyncedToMainLeads()) {
            log.info("Lead {} already synced to main leads", externalLeadId);
            return externalLead;
        }

        // Create or update main lead
        Lead mainLead = leadRepository.findByOrganizationIdAndEmail(organizationId, externalLead.getEmail())
                .orElseGet(() -> createMainLead(
                        organizationId,
                        externalLead.getEmail(),
                        externalLead.getFirstName(),
                        externalLead.getLastName(),
                        externalLead.getPhone(),
                        externalLead.getCompany()
                ));

        externalLead.setSyncedToMainLeads(true);
        externalLead.setMainLeadId(mainLead.getId());

        return externalLeadRepository.save(externalLead);
    }

    /**
     * Get lead statistics for external site.
     */
    @Transactional(readOnly = true)
    public LeadStats getLeadStats(UUID organizationId, UUID externalSiteId) {
        long total = externalLeadRepository.countByOrganizationIdAndExternalSiteId(organizationId, externalSiteId);
        long newLeads = externalLeadRepository.countByExternalSiteIdAndStatus(externalSiteId, "NEW");
        long contacted = externalLeadRepository.countByExternalSiteIdAndStatus(externalSiteId, "CONTACTED");
        long qualified = externalLeadRepository.countByExternalSiteIdAndStatus(externalSiteId, "QUALIFIED");
        long converted = externalLeadRepository.countByExternalSiteIdAndStatus(externalSiteId, "CONVERTED");

        return new LeadStats(total, newLeads, contacted, qualified, converted);
    }

    // ==================== Helper Methods ====================

    private Lead createMainLead(UUID organizationId, String email, String firstName,
                                String lastName, String phone, String company) {
        Lead lead = Lead.builder()
                .organizationId(organizationId)
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .company(company)
                .sourceType(com.growlyt.module.lead.entity.LeadSourceType.OTHER)
                .sourceDetail("EXTERNAL_FORM")
                .status(com.growlyt.module.lead.entity.LeadStatus.NEW)
                .temperature(com.growlyt.module.lead.entity.LeadTemperature.COLD)
                .score(0)
                .build();
        return leadRepository.save(lead);
    }

    private String extractString(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value != null && !value.toString().isBlank()) {
                return value.toString();
            }
        }
        return null;
    }

    private String extractPageTitle(String url) {
        if (url == null) return null;
        // Extract page path as title
        try {
            java.net.URL parsedUrl = new java.net.URL(url);
            String path = parsedUrl.getPath();
            return path.equals("/") ? "Home" : path.substring(path.lastIndexOf('/') + 1);
        } catch (Exception e) {
            return null;
        }
    }

    private Integer calculateInitialScore(EmbedForm form, Map<String, Object> formData) {
        int score = form.getScoringBonus() != null ? form.getScoringBonus() : 10;

        // Add points for completed fields
        if (formData.containsKey("email")) score += 5;
        if (formData.containsKey("phone")) score += 5;
        if (formData.containsKey("company")) score += 3;

        return score;
    }

    public record LeadStats(long total, long newLeads, long contacted, long qualified, long converted) {}
}
