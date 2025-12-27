package com.growlyt.module.lead.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.entity.*;
import com.growlyt.module.lead.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for email template operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailTemplateService {

    private final EmailTemplateRepository templateRepository;
    private final LeadRepository leadRepository;

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{\\s*(\\w+)\\s*}}");

    /**
     * List templates for organization.
     */
    @Transactional(readOnly = true)
    public Page<EmailTemplateResponse> listTemplates(UUID organizationId, Pageable pageable) {
        Page<EmailTemplate> templates = templateRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
        return templates.map(EmailTemplateResponse::from);
    }

    /**
     * Get all active templates.
     */
    @Transactional(readOnly = true)
    public List<EmailTemplateResponse> getActiveTemplates(UUID organizationId) {
        List<EmailTemplate> templates = templateRepository.findByOrganizationIdAndIsActiveTrueOrderByName(organizationId);
        return templates.stream().map(EmailTemplateResponse::from).toList();
    }

    /**
     * Get template by ID.
     */
    @Transactional(readOnly = true)
    public EmailTemplateResponse getTemplate(UUID templateId, UUID organizationId) {
        EmailTemplate template = findTemplateByIdAndOrg(templateId, organizationId);
        return EmailTemplateResponse.from(template);
    }

    /**
     * Create template.
     */
    @Transactional
    public EmailTemplateResponse createTemplate(CreateEmailTemplateRequest request, UUID organizationId) {
        EmailTemplate template = EmailTemplate.builder()
                .organizationId(organizationId)
                .name(request.getName())
                .subject(request.getSubject())
                .previewText(request.getPreviewText())
                .htmlContent(request.getHtmlContent())
                .textContent(request.getTextContent())
                .templateType(request.getTemplateType() != null ? request.getTemplateType() : EmailTemplate.TYPE_CUSTOM)
                .isActive(true)
                .sendCount(0)
                .openCount(0)
                .clickCount(0)
                .build();

        template = templateRepository.save(template);
        log.info("Created email template {} for org {}", template.getId(), organizationId);
        return EmailTemplateResponse.from(template);
    }

    /**
     * Update template.
     */
    @Transactional
    public EmailTemplateResponse updateTemplate(UUID templateId, CreateEmailTemplateRequest request, UUID organizationId) {
        EmailTemplate template = findTemplateByIdAndOrg(templateId, organizationId);

        template.setName(request.getName());
        template.setSubject(request.getSubject());
        template.setPreviewText(request.getPreviewText());
        template.setHtmlContent(request.getHtmlContent());
        template.setTextContent(request.getTextContent());
        if (request.getTemplateType() != null) template.setTemplateType(request.getTemplateType());

        template = templateRepository.save(template);
        log.info("Updated email template {}", templateId);
        return EmailTemplateResponse.from(template);
    }

    /**
     * Delete template.
     */
    @Transactional
    public void deleteTemplate(UUID templateId, UUID organizationId) {
        EmailTemplate template = findTemplateByIdAndOrg(templateId, organizationId);
        templateRepository.delete(template);
        log.info("Deleted email template {}", templateId);
    }

    /**
     * Preview template with sample data.
     */
    @Transactional(readOnly = true)
    public EmailPreviewResponse previewTemplate(UUID templateId, UUID organizationId, EmailPreviewRequest request) {
        EmailTemplate template = findTemplateByIdAndOrg(templateId, organizationId);

        Map<String, String> variables = new HashMap<>();

        // Load lead data if provided
        if (request.getLeadId() != null) {
            Lead lead = leadRepository.findById(request.getLeadId())
                    .filter(l -> l.getOrganizationId().equals(organizationId))
                    .orElse(null);

            if (lead != null) {
                variables.put("first_name", lead.getFirstName() != null ? lead.getFirstName() : "");
                variables.put("last_name", lead.getLastName() != null ? lead.getLastName() : "");
                variables.put("email", lead.getEmail());
                variables.put("company", lead.getCompany() != null ? lead.getCompany() : "");
                variables.put("job_title", lead.getJobTitle() != null ? lead.getJobTitle() : "");
            }
        }

        // Override with sample data if provided
        if (request.getSampleData() != null) {
            variables.putAll(request.getSampleData());
        }

        // Add default sample data for missing fields
        addDefaultSampleData(variables);

        // Render template
        String renderedSubject = renderTemplate(template.getSubject(), variables);
        String renderedPreviewText = template.getPreviewText() != null
                ? renderTemplate(template.getPreviewText(), variables) : null;
        String renderedHtml = renderTemplate(template.getHtmlContent(), variables);
        String renderedText = template.getTextContent() != null
                ? renderTemplate(template.getTextContent(), variables) : null;

        return EmailPreviewResponse.builder()
                .subject(renderedSubject)
                .previewText(renderedPreviewText)
                .htmlContent(renderedHtml)
                .textContent(renderedText)
                .build();
    }

    /**
     * Send test email.
     */
    @Transactional
    public void sendTestEmail(UUID templateId, UUID organizationId, SendTestEmailRequest request) {
        EmailTemplate template = findTemplateByIdAndOrg(templateId, organizationId);

        Map<String, String> variables = new HashMap<>();

        // Load lead data if provided
        if (request.getLeadId() != null) {
            Lead lead = leadRepository.findById(request.getLeadId())
                    .filter(l -> l.getOrganizationId().equals(organizationId))
                    .orElse(null);

            if (lead != null) {
                variables.put("first_name", lead.getFirstName() != null ? lead.getFirstName() : "");
                variables.put("last_name", lead.getLastName() != null ? lead.getLastName() : "");
                variables.put("email", lead.getEmail());
                variables.put("company", lead.getCompany() != null ? lead.getCompany() : "");
                variables.put("job_title", lead.getJobTitle() != null ? lead.getJobTitle() : "");
            }
        }

        // Override with sample data
        if (request.getSampleData() != null) {
            variables.putAll(request.getSampleData());
        }

        addDefaultSampleData(variables);

        // Render template
        String renderedSubject = renderTemplate(template.getSubject(), variables);
        String renderedHtml = renderTemplate(template.getHtmlContent(), variables);
        String renderedText = template.getTextContent() != null
                ? renderTemplate(template.getTextContent(), variables) : null;

        // TODO: Actually send the email via email service
        log.info("Would send test email to {} with subject: {}", request.getEmail(), renderedSubject);

        // Update template with test info
        template.setTestEmailSentTo(request.getEmail());
        template.setTestEmailSentAt(Instant.now());
        templateRepository.save(template);
    }

    /**
     * Render email for a lead.
     */
    @Transactional(readOnly = true)
    public EmailPreviewResponse renderForLead(UUID templateId, UUID organizationId, UUID leadId) {
        EmailTemplate template = findTemplateByIdAndOrg(templateId, organizationId);
        Lead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));

        Map<String, String> variables = buildLeadVariables(lead, organizationId);

        return EmailPreviewResponse.builder()
                .subject(renderTemplate(template.getSubject(), variables))
                .previewText(template.getPreviewText() != null
                        ? renderTemplate(template.getPreviewText(), variables) : null)
                .htmlContent(renderTemplate(template.getHtmlContent(), variables))
                .textContent(template.getTextContent() != null
                        ? renderTemplate(template.getTextContent(), variables) : null)
                .build();
    }

    /**
     * Get template entity.
     */
    @Transactional(readOnly = true)
    public EmailTemplate getTemplateEntity(UUID templateId, UUID organizationId) {
        return findTemplateByIdAndOrg(templateId, organizationId);
    }

    // Private helper methods

    private EmailTemplate findTemplateByIdAndOrg(UUID templateId, UUID organizationId) {
        return templateRepository.findByIdAndOrganizationId(templateId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + templateId));
    }

    private String renderTemplate(String template, Map<String, String> variables) {
        if (template == null) return null;

        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String variable = matcher.group(1);
            String replacement = variables.getOrDefault(variable, "");
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private void addDefaultSampleData(Map<String, String> variables) {
        variables.putIfAbsent("first_name", "John");
        variables.putIfAbsent("last_name", "Doe");
        variables.putIfAbsent("email", "john.doe@example.com");
        variables.putIfAbsent("company", "Acme Inc.");
        variables.putIfAbsent("job_title", "Marketing Manager");
        variables.putIfAbsent("unsubscribe_link", "#unsubscribe");
        variables.putIfAbsent("view_in_browser_link", "#browser");
        variables.putIfAbsent("current_year", String.valueOf(Year.now().getValue()));
        variables.putIfAbsent("organization_name", "Growlyt");
    }

    private Map<String, String> buildLeadVariables(Lead lead, UUID organizationId) {
        Map<String, String> variables = new HashMap<>();

        variables.put("first_name", lead.getFirstName() != null ? lead.getFirstName() : "");
        variables.put("last_name", lead.getLastName() != null ? lead.getLastName() : "");
        variables.put("email", lead.getEmail());
        variables.put("company", lead.getCompany() != null ? lead.getCompany() : "");
        variables.put("job_title", lead.getJobTitle() != null ? lead.getJobTitle() : "");
        variables.put("unsubscribe_link", buildUnsubscribeLink(lead.getId()));
        variables.put("view_in_browser_link", "#");
        variables.put("current_year", String.valueOf(Year.now().getValue()));
        variables.put("organization_name", "Growlyt"); // TODO: Get from organization

        return variables;
    }

    private String buildUnsubscribeLink(UUID leadId) {
        // TODO: Build proper unsubscribe link
        return "/unsubscribe?lead=" + leadId;
    }
}
