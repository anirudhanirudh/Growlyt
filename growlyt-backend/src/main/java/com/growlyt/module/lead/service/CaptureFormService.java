package com.growlyt.module.lead.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.entity.*;
import com.growlyt.module.lead.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for capture form operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaptureFormService {

    private final CaptureFormRepository formRepository;
    private final FormSubmissionRepository submissionRepository;
    private final LeadService leadService;
    private final LeadScoringService scoringService;
    private final NurtureService nurtureService;

    @Value("${growlyt.forms.base-url:http://localhost:3000}")
    private String formsBaseUrl;

    /**
     * List forms for organization.
     */
    @Transactional(readOnly = true)
    public Page<CaptureFormResponse> listForms(UUID organizationId, Pageable pageable) {
        Page<CaptureForm> forms = formRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
        return forms.map(f -> CaptureFormResponse.from(f, formsBaseUrl));
    }

    /**
     * Get all active forms.
     */
    @Transactional(readOnly = true)
    public List<CaptureFormResponse> getActiveForms(UUID organizationId) {
        List<CaptureForm> forms = formRepository.findByOrganizationIdAndIsActiveTrueOrderByName(organizationId);
        return forms.stream().map(f -> CaptureFormResponse.from(f, formsBaseUrl)).toList();
    }

    /**
     * Get form by ID.
     */
    @Transactional(readOnly = true)
    public CaptureFormResponse getForm(UUID formId, UUID organizationId) {
        CaptureForm form = findFormByIdAndOrg(formId, organizationId);
        return CaptureFormResponse.from(form, formsBaseUrl);
    }

    /**
     * Get form for public rendering (no org check).
     */
    @Transactional(readOnly = true)
    public CaptureForm getFormForCapture(UUID formId) {
        return formRepository.findById(formId)
                .filter(CaptureForm::getIsActive)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found or inactive: " + formId));
    }

    /**
     * Create a new form.
     */
    @Transactional
    public CaptureFormResponse createForm(CreateCaptureFormRequest request, UUID organizationId) {
        CaptureForm form = CaptureForm.builder()
                .organizationId(organizationId)
                .websiteId(request.getWebsiteId())
                .name(request.getName())
                .formType(request.getFormType() != null ? request.getFormType() : FormType.CONTACT)
                .description(request.getDescription())
                .fields(request.getFields())
                .submitButtonText(request.getSubmitButtonText() != null ? request.getSubmitButtonText() : "Submit")
                .settings(request.getSettings() != null ? request.getSettings() : new HashMap<>())
                .styling(request.getStyling() != null ? request.getStyling() : new HashMap<>())
                .leadMagnetUrl(request.getLeadMagnetUrl())
                .autoAssignTo(request.getAutoAssignTo())
                .nurtureSequenceId(request.getNurtureSequenceId())
                .tagsToAdd(request.getTagsToAdd() != null ? request.getTagsToAdd() : new ArrayList<>())
                .notifyEmails(request.getNotifyEmails() != null ? request.getNotifyEmails() : new ArrayList<>())
                .notifySlackWebhook(request.getNotifySlackWebhook())
                .isActive(true)
                .submissionCount(0)
                .build();

        form = formRepository.save(form);
        log.info("Created capture form {} for org {}", form.getId(), organizationId);
        return CaptureFormResponse.from(form, formsBaseUrl);
    }

    /**
     * Update form.
     */
    @Transactional
    public CaptureFormResponse updateForm(UUID formId, CreateCaptureFormRequest request, UUID organizationId) {
        CaptureForm form = findFormByIdAndOrg(formId, organizationId);

        form.setName(request.getName());
        if (request.getFormType() != null) form.setFormType(request.getFormType());
        form.setDescription(request.getDescription());
        form.setWebsiteId(request.getWebsiteId());
        form.setFields(request.getFields());
        if (request.getSubmitButtonText() != null) form.setSubmitButtonText(request.getSubmitButtonText());
        if (request.getSettings() != null) form.setSettings(request.getSettings());
        if (request.getStyling() != null) form.setStyling(request.getStyling());
        form.setLeadMagnetUrl(request.getLeadMagnetUrl());
        form.setAutoAssignTo(request.getAutoAssignTo());
        form.setNurtureSequenceId(request.getNurtureSequenceId());
        if (request.getTagsToAdd() != null) form.setTagsToAdd(request.getTagsToAdd());
        if (request.getNotifyEmails() != null) form.setNotifyEmails(request.getNotifyEmails());
        form.setNotifySlackWebhook(request.getNotifySlackWebhook());

        form = formRepository.save(form);
        log.info("Updated capture form {}", formId);
        return CaptureFormResponse.from(form, formsBaseUrl);
    }

    /**
     * Delete form.
     */
    @Transactional
    public void deleteForm(UUID formId, UUID organizationId) {
        CaptureForm form = findFormByIdAndOrg(formId, organizationId);
        formRepository.delete(form);
        log.info("Deleted capture form {}", formId);
    }

    /**
     * Toggle form active status.
     */
    @Transactional
    public CaptureFormResponse toggleFormActive(UUID formId, UUID organizationId) {
        CaptureForm form = findFormByIdAndOrg(formId, organizationId);
        form.setIsActive(!form.getIsActive());
        form = formRepository.save(form);
        log.info("Toggled form {} active status to {}", formId, form.getIsActive());
        return CaptureFormResponse.from(form, formsBaseUrl);
    }

    /**
     * Process form submission (public endpoint).
     */
    @Transactional
    public LeadCaptureResponse processSubmission(LeadCaptureRequest request, String ipAddress) {
        log.info("Processing form submission for form {}", request.getFormId());

        CaptureForm form = getFormForCapture(request.getFormId());
        UUID organizationId = form.getOrganizationId();

        // Extract email from submission data
        String email = extractEmail(request.getData(), form.getFields());
        if (email == null) {
            log.warn("No email found in form submission for form {}", request.getFormId());
            return LeadCaptureResponse.builder()
                    .success(false)
                    .message("Email is required")
                    .build();
        }

        // Save form submission
        FormSubmission submission = FormSubmission.builder()
                .formId(form.getId())
                .organizationId(organizationId)
                .data(request.getData())
                .pageUrl(request.getPageUrl())
                .referrerUrl(request.getReferrerUrl())
                .ipAddress(ipAddress)
                .userAgent(request.getUserAgent())
                .utmSource(request.getUtmSource())
                .utmMedium(request.getUtmMedium())
                .utmCampaign(request.getUtmCampaign())
                .utmContent(request.getUtmContent())
                .utmTerm(request.getUtmTerm())
                .isProcessed(false)
                .build();

        submission = submissionRepository.save(submission);

        // Find or create lead
        Lead lead = leadService.findOrCreateLead(organizationId, email, request.getData());
        boolean isNewLead = lead.getCreatedAt().isAfter(Instant.now().minusSeconds(5));

        // Update submission with lead ID
        submission.setLeadId(lead.getId());
        submission.markProcessed();
        submissionRepository.save(submission);

        // Update lead with form info
        if (lead.getFirstFormId() == null) {
            lead.setFirstFormId(form.getId());
        }

        // Add UTM params if provided
        if (request.getUtmSource() != null && lead.getUtmSource() == null) {
            lead.setUtmSource(request.getUtmSource());
            lead.setUtmMedium(request.getUtmMedium());
            lead.setUtmCampaign(request.getUtmCampaign());
            lead.setUtmContent(request.getUtmContent());
            lead.setUtmTerm(request.getUtmTerm());
        }

        // Add tags
        if (form.getTagsToAdd() != null) {
            for (String tag : form.getTagsToAdd()) {
                lead.addTag(tag);
            }
        }

        // Auto-assign
        if (form.getAutoAssignTo() != null && lead.getAssignedTo() == null) {
            lead.setAssignedTo(form.getAutoAssignTo());
            lead.setAssignedAt(Instant.now());
        }

        // Record activity
        leadService.recordActivity(lead.getId(), organizationId, LeadActivity.TYPE_FORM_SUBMIT,
                Map.of("formId", form.getId().toString(), "formName", form.getName()), null);

        // Apply scoring
        int scoreDelta = scoringService.applyActivityScore(lead.getId(), organizationId,
                LeadActivity.TYPE_FORM_SUBMIT, Map.of("form_type", form.getFormType().name()));

        // Increment form submission count
        formRepository.incrementSubmissionCount(form.getId());

        // Enroll in nurture sequence if configured
        if (form.getNurtureSequenceId() != null) {
            try {
                nurtureService.enrollLead(lead.getId(), form.getNurtureSequenceId(), organizationId);
            } catch (Exception e) {
                log.warn("Failed to enroll lead in nurture sequence: {}", e.getMessage());
            }
        }

        // TODO: Send notifications (email, Slack)
        sendNotifications(form, lead, request.getData());

        // Get success message and redirect from form settings
        Map<String, Object> settings = form.getSettings();
        String successMessage = settings != null ? (String) settings.get("successMessage") : null;
        String redirectUrl = settings != null ? (String) settings.get("redirectUrl") : null;

        if (successMessage == null) {
            successMessage = "Thank you! We'll be in touch soon.";
        }

        log.info("Processed form submission - lead: {}, isNew: {}, scoreDelta: {}", lead.getId(), isNewLead, scoreDelta);

        return LeadCaptureResponse.builder()
                .success(true)
                .leadId(lead.getId())
                .message(successMessage)
                .redirect(redirectUrl)
                .isNew(isNewLead)
                .build();
    }

    /**
     * Get embed code for form.
     */
    @Transactional(readOnly = true)
    public Map<String, String> getEmbedCode(UUID formId, UUID organizationId) {
        CaptureForm form = findFormByIdAndOrg(formId, organizationId);
        String id = form.getId().toString();

        Map<String, String> embedCode = new HashMap<>();
        embedCode.put("iframe", "<iframe src=\"" + formsBaseUrl + "/forms/" + id + "\" width=\"100%\" height=\"500\" frameborder=\"0\"></iframe>");
        embedCode.put("script", "<script src=\"" + formsBaseUrl + "/forms/" + id + "/embed.js\" async></script><div id=\"growlyt-form-" + id + "\"></div>");
        embedCode.put("directUrl", formsBaseUrl + "/forms/" + id);

        return embedCode;
    }

    // Private helper methods

    private CaptureForm findFormByIdAndOrg(UUID formId, UUID organizationId) {
        return formRepository.findByIdAndOrganizationId(formId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found: " + formId));
    }

    @SuppressWarnings("unchecked")
    private String extractEmail(Map<String, Object> data, List<Map<String, Object>> fields) {
        // First, look for email field type in field definitions
        for (Map<String, Object> field : fields) {
            String type = (String) field.get("type");
            String name = (String) field.get("name");

            if ("email".equals(type) && data.containsKey(name)) {
                return data.get(name).toString().toLowerCase();
            }
        }

        // Fall back to common email field names
        for (String key : Arrays.asList("email", "Email", "EMAIL", "e-mail", "emailAddress")) {
            if (data.containsKey(key) && data.get(key) != null) {
                return data.get(key).toString().toLowerCase();
            }
        }

        return null;
    }

    private void sendNotifications(CaptureForm form, Lead lead, Map<String, Object> data) {
        // Send email notifications
        if (form.getNotifyEmails() != null && !form.getNotifyEmails().isEmpty()) {
            // TODO: Implement email notification
            log.info("Would send email notification to: {}", form.getNotifyEmails());
        }

        // Send Slack notification
        if (form.getNotifySlackWebhook() != null && !form.getNotifySlackWebhook().isBlank()) {
            // TODO: Implement Slack notification
            log.info("Would send Slack notification to webhook");
        }
    }
}
