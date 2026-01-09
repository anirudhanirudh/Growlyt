package com.growlyt.module.external.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.EmbedFormDto;
import com.growlyt.module.external.entity.EmbedForm;
import com.growlyt.module.external.entity.ExternalLead;
import com.growlyt.module.external.repository.EmbedFormRepository;
import com.growlyt.module.external.repository.ExternalLeadRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Embeddable Forms (BE-347).
 * Handles form creation, lead capture, and analytics.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmbedFormService {

    private final EmbedFormRepository formRepository;
    private final ExternalLeadRepository leadRepository;
    private final AuditService auditService;

    @Value("${growlyt.embed.base-url:https://embed.growlyt.site}")
    private String embedBaseUrl;

    @Value("${growlyt.embed.script-url:https://cdn.growlyt.site/embed.js}")
    private String embedScriptUrl;

    // ===== FORM MANAGEMENT =====

    /**
     * Create a new embed form.
     */
    @Transactional
    public EmbedFormDto.FormResponse createForm(
            UUID organizationId,
            EmbedFormDto.CreateFormRequest request,
            UUID userId) {

        EmbedForm form = EmbedForm.builder()
                .organizationId(organizationId)
                .externalSiteId(request.getExternalSiteId())
                .name(request.getName())
                .formType(request.getFormType() != null ? request.getFormType() : "LEAD_CAPTURE")
                .fields(request.getFields())
                .styling(request.getStyling() != null ? request.getStyling() : Map.of())
                .settings(request.getSettings() != null ? request.getSettings() : Map.of())
                .allowedDomains(request.getAllowedDomains() != null ? request.getAllowedDomains() : new ArrayList<>())
                .webhookUrl(request.getWebhookUrl())
                .emailNotification(request.getEmailNotification() != null ? request.getEmailNotification() : true)
                .notificationEmails(request.getNotificationEmails() != null ? request.getNotificationEmails() : new ArrayList<>())
                .successMessage(request.getSuccessMessage() != null ? request.getSuccessMessage() : "Thank you for your submission!")
                .redirectUrl(request.getRedirectUrl())
                .createdBy(userId)
                .build();

        EmbedForm saved = formRepository.save(form);

        // Generate embed code
        String embedCode = generateEmbedCode(saved);
        saved.setEmbedCode(embedCode);
        saved.setEmbedScriptUrl(embedScriptUrl);
        saved = formRepository.save(saved);

        log.info("Created embed form {} for org: {}", saved.getId(), organizationId);
        auditService.logAction("EMBED_FORM_CREATED", organizationId,
                Map.of("formId", saved.getId().toString(), "formName", saved.getName()));

        return mapToFormResponse(saved);
    }

    /**
     * Update an existing form.
     */
    @Transactional
    public EmbedFormDto.FormResponse updateForm(
            UUID organizationId,
            UUID formId,
            EmbedFormDto.UpdateFormRequest request) {

        EmbedForm form = formRepository.findByOrganizationIdAndId(organizationId, formId)
                .orElseThrow(() -> new ResourceNotFoundException("Embed form not found"));

        if (request.getName() != null) form.setName(request.getName());
        if (request.getFormType() != null) form.setFormType(request.getFormType());
        if (request.getFields() != null) form.setFields(request.getFields());
        if (request.getStyling() != null) form.setStyling(request.getStyling());
        if (request.getSettings() != null) form.setSettings(request.getSettings());
        if (request.getAllowedDomains() != null) form.setAllowedDomains(request.getAllowedDomains());
        if (request.getIsActive() != null) form.setIsActive(request.getIsActive());
        if (request.getWebhookUrl() != null) form.setWebhookUrl(request.getWebhookUrl());
        if (request.getEmailNotification() != null) form.setEmailNotification(request.getEmailNotification());
        if (request.getNotificationEmails() != null) form.setNotificationEmails(request.getNotificationEmails());
        if (request.getSuccessMessage() != null) form.setSuccessMessage(request.getSuccessMessage());
        if (request.getRedirectUrl() != null) form.setRedirectUrl(request.getRedirectUrl());

        // Regenerate embed code if fields changed
        if (request.getFields() != null) {
            form.setEmbedCode(generateEmbedCode(form));
        }

        EmbedForm saved = formRepository.save(form);

        log.debug("Updated embed form: {}", formId);

        return mapToFormResponse(saved);
    }

    /**
     * Get form by ID.
     */
    @Transactional(readOnly = true)
    public EmbedFormDto.FormResponse getForm(UUID organizationId, UUID formId) {
        EmbedForm form = formRepository.findByOrganizationIdAndId(organizationId, formId)
                .orElseThrow(() -> new ResourceNotFoundException("Embed form not found"));
        return mapToFormResponse(form);
    }

    /**
     * Get all forms for organization.
     */
    @Transactional(readOnly = true)
    public Page<EmbedFormDto.FormResponse> getForms(UUID organizationId, Pageable pageable) {
        return formRepository.findByOrganizationId(organizationId, pageable)
                .map(this::mapToFormResponse);
    }

    /**
     * Delete a form.
     */
    @Transactional
    public void deleteForm(UUID organizationId, UUID formId) {
        EmbedForm form = formRepository.findByOrganizationIdAndId(organizationId, formId)
                .orElseThrow(() -> new ResourceNotFoundException("Embed form not found"));

        formRepository.delete(form);

        log.info("Deleted embed form {} for org: {}", formId, organizationId);
        auditService.logAction("EMBED_FORM_DELETED", organizationId,
                Map.of("formId", formId.toString()));
    }

    /**
     * Get embed code for a form.
     */
    @Transactional(readOnly = true)
    public EmbedFormDto.EmbedCodeResponse getEmbedCode(UUID organizationId, UUID formId) {
        EmbedForm form = formRepository.findByOrganizationIdAndId(organizationId, formId)
                .orElseThrow(() -> new ResourceNotFoundException("Embed form not found"));

        String htmlEmbed = generateHtmlEmbed(form);
        String scriptEmbed = generateScriptEmbed(form);
        String iframeEmbed = generateIframeEmbed(form);

        Map<String, String> installationGuide = Map.of(
                "html", "Add this HTML snippet where you want the form to appear",
                "script", "Add this script tag to your page's <head> or before </body>",
                "iframe", "Use this iframe embed for sandboxed form display"
        );

        return EmbedFormDto.EmbedCodeResponse.builder()
                .formId(formId)
                .htmlEmbed(htmlEmbed)
                .scriptEmbed(scriptEmbed)
                .iframeEmbed(iframeEmbed)
                .embedScriptUrl(embedScriptUrl)
                .installationGuide(installationGuide)
                .build();
    }

    // ===== LEAD CAPTURE =====

    /**
     * Submit a lead from an embed form.
     * This is the public endpoint called by the embed script.
     */
    @Transactional
    public EmbedFormDto.SubmitLeadResponse submitLead(
            UUID formId,
            EmbedFormDto.SubmitLeadRequest request,
            String ipAddress,
            String userAgent) {

        // Find the form (no org check - public endpoint)
        EmbedForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));

        if (!form.getIsActive()) {
            throw new BusinessException("This form is no longer accepting submissions");
        }

        // Check for duplicate submission
        if (request.getEmail() != null &&
                leadRepository.existsByOrganizationIdAndEmailAndEmbedFormId(
                        form.getOrganizationId(), request.getEmail(), formId)) {
            // Return success to avoid revealing existing leads
            return EmbedFormDto.SubmitLeadResponse.builder()
                    .leadId(null)
                    .success(true)
                    .message(form.getSuccessMessage())
                    .redirectUrl(form.getRedirectUrl())
                    .build();
        }

        // Create the lead
        ExternalLead lead = ExternalLead.builder()
                .organizationId(form.getOrganizationId())
                .externalSiteId(form.getExternalSiteId())
                .embedFormId(formId)
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .company(request.getCompany())
                .sourceUrl(request.getSourceUrl())
                .sourcePage(request.getSourcePage())
                .referrer(request.getReferrer())
                .utmSource(request.getUtmSource())
                .utmMedium(request.getUtmMedium())
                .utmCampaign(request.getUtmCampaign())
                .formData(request.getFormData() != null ? request.getFormData() : Map.of())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .deviceType(detectDeviceType(userAgent))
                .status("NEW")
                .build();

        ExternalLead saved = leadRepository.save(lead);

        // Update form submission count
        formRepository.incrementSubmissionCount(formId);

        log.info("New lead submitted from form {} - email: {}", formId, request.getEmail());

        // TODO: Send webhook notification if configured
        // TODO: Send email notification if configured
        // TODO: Sync to main leads table

        return EmbedFormDto.SubmitLeadResponse.builder()
                .leadId(saved.getId())
                .success(true)
                .message(form.getSuccessMessage())
                .redirectUrl(form.getRedirectUrl())
                .build();
    }

    /**
     * Track form view.
     */
    @Transactional
    public void trackFormView(UUID formId) {
        formRepository.incrementViewCount(formId);
    }

    /**
     * Get leads for organization.
     */
    @Transactional(readOnly = true)
    public Page<EmbedFormDto.LeadResponse> getLeads(
            UUID organizationId,
            UUID formId,
            String status,
            Pageable pageable) {

        Page<ExternalLead> leads;

        if (formId != null) {
            leads = leadRepository.findByOrganizationIdAndEmbedFormId(organizationId, formId, pageable);
        } else if (status != null) {
            leads = leadRepository.findByOrganizationIdAndStatus(organizationId, status, pageable);
        } else {
            leads = leadRepository.findByOrganizationId(organizationId, pageable);
        }

        return leads.map(this::mapToLeadResponse);
    }

    /**
     * Get a specific lead.
     */
    @Transactional(readOnly = true)
    public EmbedFormDto.LeadResponse getLead(UUID organizationId, UUID leadId) {
        ExternalLead lead = leadRepository.findByOrganizationIdAndId(organizationId, leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
        return mapToLeadResponse(lead);
    }

    /**
     * Update a lead.
     */
    @Transactional
    public EmbedFormDto.LeadResponse updateLead(
            UUID organizationId,
            UUID leadId,
            EmbedFormDto.UpdateLeadRequest request) {

        ExternalLead lead = leadRepository.findByOrganizationIdAndId(organizationId, leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        if (request.getStatus() != null) lead.setStatus(request.getStatus());
        if (request.getScore() != null) lead.setScore(request.getScore());
        if (request.getFirstName() != null) lead.setFirstName(request.getFirstName());
        if (request.getLastName() != null) lead.setLastName(request.getLastName());
        if (request.getPhone() != null) lead.setPhone(request.getPhone());
        if (request.getCompany() != null) lead.setCompany(request.getCompany());

        ExternalLead saved = leadRepository.save(lead);

        log.debug("Updated lead: {}", leadId);

        return mapToLeadResponse(saved);
    }

    // ===== ANALYTICS =====

    /**
     * Get forms summary.
     */
    @Transactional(readOnly = true)
    public EmbedFormDto.FormsSummary getFormsSummary(UUID organizationId) {
        List<EmbedForm> forms = formRepository.findByOrganizationId(organizationId);

        int totalForms = forms.size();
        int activeForms = (int) forms.stream().filter(EmbedForm::getIsActive).count();
        long totalSubmissions = forms.stream().mapToLong(f -> f.getSubmissionCount() != null ? f.getSubmissionCount() : 0).sum();
        long totalViews = forms.stream().mapToLong(f -> f.getViewCount() != null ? f.getViewCount() : 0).sum();

        BigDecimal avgConversionRate = BigDecimal.ZERO;
        if (totalViews > 0) {
            avgConversionRate = BigDecimal.valueOf((double) totalSubmissions / totalViews * 100)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        Map<String, Integer> byFormType = forms.stream()
                .collect(Collectors.groupingBy(
                        EmbedForm::getFormType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return EmbedFormDto.FormsSummary.builder()
                .totalForms(totalForms)
                .activeForms(activeForms)
                .totalSubmissions(totalSubmissions)
                .totalViews(totalViews)
                .avgConversionRate(avgConversionRate)
                .byFormType(byFormType)
                .build();
    }

    /**
     * Get leads summary.
     */
    @Transactional(readOnly = true)
    public EmbedFormDto.LeadsSummary getLeadsSummary(UUID organizationId) {
        List<Object[]> statusCounts = leadRepository.countByStatus(organizationId);

        Map<String, Long> byStatus = new HashMap<>();
        long totalLeads = 0;
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            byStatus.put(status, count);
            totalLeads += count;
        }

        Instant today = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Instant weekAgo = today.minus(7, ChronoUnit.DAYS);

        long newLeadsToday = leadRepository.findRecentLeads(organizationId, today).size();
        long newLeadsThisWeek = leadRepository.findRecentLeads(organizationId, weekAgo).size();

        List<Object[]> leadsByDay = leadRepository.getLeadsByDay(organizationId, weekAgo);
        List<EmbedFormDto.LeadsByDay> leadsTrend = leadsByDay.stream()
                .map(row -> EmbedFormDto.LeadsByDay.builder()
                        .date(row[0].toString())
                        .count((Long) row[1])
                        .build())
                .toList();

        long syncedToCrm = leadRepository.findByOrganizationId(organizationId).stream()
                .filter(ExternalLead::getSyncedToCrm)
                .count();

        long syncedToMainLeads = leadRepository.findByOrganizationId(organizationId).stream()
                .filter(ExternalLead::getSyncedToMainLeads)
                .count();

        return EmbedFormDto.LeadsSummary.builder()
                .totalLeads(totalLeads)
                .byStatus(byStatus)
                .syncedToCrm(syncedToCrm)
                .syncedToMainLeads(syncedToMainLeads)
                .newLeadsToday(newLeadsToday)
                .newLeadsThisWeek(newLeadsThisWeek)
                .leadsTrend(leadsTrend)
                .build();
    }

    // ===== PRIVATE HELPER METHODS =====

    private String generateEmbedCode(EmbedForm form) {
        return String.format("""
                <div id="growlyt-form-%s" data-form-id="%s"></div>
                <script src="%s" async></script>
                """,
                form.getId(),
                form.getId(),
                embedScriptUrl);
    }

    private String generateHtmlEmbed(EmbedForm form) {
        return String.format("""
                <!-- Growlyt Embed Form -->
                <div id="growlyt-form-%s" data-form-id="%s"></div>
                <script src="%s" async></script>
                <!-- End Growlyt Embed Form -->
                """,
                form.getId(),
                form.getId(),
                embedScriptUrl);
    }

    private String generateScriptEmbed(EmbedForm form) {
        return String.format("""
                <script>
                  (function(w,d,s,o,f,js,fjs){
                    w['GrowlytForm']=o;w[o]=w[o]||function(){(w[o].q=w[o].q||[]).push(arguments)};
                    js=d.createElement(s),fjs=d.getElementsByTagName(s)[0];
                    js.id=o;js.src=f;js.async=1;fjs.parentNode.insertBefore(js,fjs);
                  }(window,document,'script','glf','%s'));
                  glf('init', '%s');
                </script>
                """,
                embedScriptUrl,
                form.getId());
    }

    private String generateIframeEmbed(EmbedForm form) {
        return String.format("""
                <iframe
                  src="%s/form/%s"
                  width="100%%"
                  height="500"
                  frameborder="0"
                  style="border: none;">
                </iframe>
                """,
                embedBaseUrl,
                form.getId());
    }

    private String detectDeviceType(String userAgent) {
        if (userAgent == null) return "unknown";
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "mobile";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            return "tablet";
        } else {
            return "desktop";
        }
    }

    private EmbedFormDto.FormResponse mapToFormResponse(EmbedForm form) {
        return EmbedFormDto.FormResponse.builder()
                .id(form.getId())
                .organizationId(form.getOrganizationId())
                .externalSiteId(form.getExternalSiteId())
                .name(form.getName())
                .formType(form.getFormType())
                .fields(form.getFields())
                .styling(form.getStyling())
                .settings(form.getSettings())
                .embedCode(form.getEmbedCode())
                .embedScriptUrl(form.getEmbedScriptUrl())
                .allowedDomains(form.getAllowedDomains())
                .isActive(form.getIsActive())
                .submissionCount(form.getSubmissionCount())
                .viewCount(form.getViewCount())
                .conversionRate(form.getConversionRate())
                .webhookUrl(form.getWebhookUrl())
                .emailNotification(form.getEmailNotification())
                .notificationEmails(form.getNotificationEmails())
                .successMessage(form.getSuccessMessage())
                .redirectUrl(form.getRedirectUrl())
                .createdAt(form.getCreatedAt())
                .updatedAt(form.getUpdatedAt())
                .build();
    }

    private EmbedFormDto.LeadResponse mapToLeadResponse(ExternalLead lead) {
        return EmbedFormDto.LeadResponse.builder()
                .id(lead.getId())
                .organizationId(lead.getOrganizationId())
                .externalSiteId(lead.getExternalSiteId())
                .embedFormId(lead.getEmbedFormId())
                .email(lead.getEmail())
                .firstName(lead.getFirstName())
                .lastName(lead.getLastName())
                .fullName(lead.getFullName())
                .phone(lead.getPhone())
                .company(lead.getCompany())
                .sourceUrl(lead.getSourceUrl())
                .sourcePage(lead.getSourcePage())
                .referrer(lead.getReferrer())
                .utmSource(lead.getUtmSource())
                .utmMedium(lead.getUtmMedium())
                .utmCampaign(lead.getUtmCampaign())
                .formData(lead.getFormData())
                .deviceType(lead.getDeviceType())
                .country(lead.getCountry())
                .city(lead.getCity())
                .status(lead.getStatus())
                .score(lead.getScore())
                .syncedToCrm(lead.getSyncedToCrm())
                .crmLeadId(lead.getCrmLeadId())
                .syncedToMainLeads(lead.getSyncedToMainLeads())
                .mainLeadId(lead.getMainLeadId())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build();
    }
}
