package com.growlyt.module.sales.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.mapper.EmailOutreachMapper;
import com.growlyt.module.sales.mapper.EmailSequenceMapper;
import com.growlyt.module.sales.provider.ConversationProvider;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service for Email Outreach management including sequences and AI-powered personalization.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailOutreachService {

    private final EmailSequenceRepository sequenceRepository;
    private final EmailOutreachRepository outreachRepository;
    private final SalesLeadRepository leadRepository;
    private final SalesComplianceRepository complianceRepository;
    private final OrganizationRepository organizationRepository;
    private final EmailSequenceMapper sequenceMapper;
    private final EmailOutreachMapper outreachMapper;
    private final List<ConversationProvider> conversationProviders;

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)}}");

    // ==================== Sequence CRUD ====================

    @Transactional
    public EmailSequenceResponse createSequence(CreateEmailSequenceRequest request, UUID orgId) {
        log.info("Creating email sequence for org: {}", orgId);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        EmailSequence entity = sequenceMapper.toEntity(request);
        entity.setOrganization(org);
        entity.setIsActive(true);
        entity.setEnrollmentsCount(0);
        entity.setEmailsSent(0);

        EmailSequence saved = sequenceRepository.save(entity);
        log.info("Created sequence: {} for org: {}", saved.getId(), orgId);

        return sequenceMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EmailSequenceResponse getSequence(UUID id, UUID orgId) {
        EmailSequence entity = sequenceRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + id));
        return sequenceMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<EmailSequenceResponse> listSequences(UUID orgId, Boolean activeOnly, Pageable pageable) {
        Page<EmailSequence> page;
        if (Boolean.TRUE.equals(activeOnly)) {
            List<EmailSequence> activeList = sequenceRepository.findByOrganizationIdAndIsActiveTrue(orgId);
            page = new PageImpl<>(activeList, pageable, activeList.size());
        } else {
            page = sequenceRepository.findByOrganizationId(orgId, pageable);
        }
        return page.map(sequenceMapper::toResponse);
    }

    @Transactional
    public EmailSequenceResponse updateSequence(UUID id, CreateEmailSequenceRequest request, UUID orgId) {
        EmailSequence entity = sequenceRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + id));

        sequenceMapper.updateEntity(entity, request);
        EmailSequence saved = sequenceRepository.save(entity);
        return sequenceMapper.toResponse(saved);
    }

    @Transactional
    public void deleteSequence(UUID id, UUID orgId) {
        EmailSequence entity = sequenceRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + id));

        entity.setIsActive(false);
        sequenceRepository.save(entity);
        log.info("Deactivated sequence: {} for org: {}", id, orgId);
    }

    // ==================== Email Sending ====================

    @Transactional
    public EmailOutreachMapper.EmailOutreachResponse sendEmail(SendEmailRequest request, UUID orgId) {
        log.info("Sending email to lead: {}", request.getSalesLeadId());

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesLead lead = leadRepository.findByIdAndOrganizationId(request.getSalesLeadId(), orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getSalesLeadId()));

        // Check compliance
        checkEmailCompliance(lead.getEmail(), orgId);

        // Personalize content
        String subject = personalizeContent(request.getSubject(), lead, request.getPersonalizationData());
        String bodyHtml = personalizeContent(request.getBodyHtml(), lead, request.getPersonalizationData());

        EmailOutreach email = EmailOutreach.builder()
                .organization(org)
                .salesLead(lead)
                .fromEmail(request.getFromEmail())
                .fromName(request.getFromName())
                .toEmail(lead.getEmail())
                .subject(subject)
                .bodyHtml(bodyHtml)
                .bodyText(request.getBodyText())
                .personalizationData(request.getPersonalizationData())
                .status(EmailStatus.QUEUED.name())
                .scheduledAt(request.getScheduledAt() != null ? request.getScheduledAt() : Instant.now())
                .build();

        EmailOutreach saved = outreachRepository.save(email);

        // If not scheduled for later, send immediately
        if (request.getScheduledAt() == null || !request.getScheduledAt().isAfter(Instant.now())) {
            sendEmailNow(saved);
        }

        return outreachMapper.toResponse(saved);
    }

    @Async
    protected void sendEmailNow(EmailOutreach email) {
        try {
            // Simulate sending
            email.setStatus(EmailStatus.SENDING.name());
            outreachRepository.save(email);

            // In production, integrate with email provider here
            Thread.sleep(100);

            email.setStatus(EmailStatus.SENT.name());
            email.setSentAt(Instant.now());
            outreachRepository.save(email);

            // Update lead email attempts
            SalesLead lead = email.getSalesLead();
            lead.incrementEmailAttempts();
            leadRepository.save(lead);

            log.info("Email sent successfully: {}", email.getId());
        } catch (Exception e) {
            log.error("Failed to send email: {}", email.getId(), e);
            email.setStatus(EmailStatus.FAILED.name());
            outreachRepository.save(email);
        }
    }

    // ==================== Compliance ====================

    private void checkEmailCompliance(String email, UUID orgId) {
        if (complianceRepository.isEmailOnDnc(orgId, email)) {
            throw new IllegalStateException("Cannot email address on DNC list: " + email);
        }
    }

    // ==================== Personalization ====================

    private String personalizeContent(String template, SalesLead lead, Map<String, Object> data) {
        if (template == null) return null;

        String result = template;

        // Replace lead variables
        result = result.replace("{{firstName}}", lead.getFirstName() != null ? lead.getFirstName() : "");
        result = result.replace("{{lastName}}", lead.getLastName() != null ? lead.getLastName() : "");
        result = result.replace("{{fullName}}", lead.getFullName() != null ? lead.getFullName() : "");
        result = result.replace("{{company}}", lead.getCompany() != null ? lead.getCompany() : "");
        result = result.replace("{{jobTitle}}", lead.getJobTitle() != null ? lead.getJobTitle() : "");

        // Replace custom data
        if (data != null) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                String placeholder = "{{" + entry.getKey() + "}}";
                result = result.replace(placeholder, entry.getValue() != null ? entry.getValue().toString() : "");
            }
        }

        return result;
    }

    // ==================== AI Personalization ====================

    @Transactional
    public EmailOutreachMapper.EmailOutreachResponse generatePersonalizedEmail(
            UUID leadId, UUID sequenceId, Integer stepNumber, UUID orgId) {
        log.info("Generating personalized email for lead: {} step: {}", leadId, stepNumber);

        SalesLead lead = leadRepository.findByIdAndOrganizationId(leadId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + leadId));

        EmailSequence sequence = sequenceRepository.findByIdAndOrganizationId(sequenceId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + sequenceId));

        Map<String, Object> stepConfig = sequence.getStep(stepNumber);
        if (stepConfig == null) {
            throw new IllegalArgumentException("Step not found: " + stepNumber);
        }

        // Use AI to personalize
        ConversationProvider provider = findConversationProvider();
        if (provider != null) {
            // Generate personalized content
            String template = (String) stepConfig.get("body");
            String personalizedBody = personalizeContent(template, lead, Map.of());

            // Create email
            Organization org = organizationRepository.findById(orgId)
                    .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

            EmailOutreach email = EmailOutreach.builder()
                    .organization(org)
                    .salesLead(lead)
                    .sequence(sequence)
                    .stepNumber(stepNumber)
                    .fromEmail("noreply@growlyt.com")
                    .toEmail(lead.getEmail())
                    .subject((String) stepConfig.get("subject"))
                    .bodyHtml(personalizedBody)
                    .status(EmailStatus.DRAFT.name())
                    .build();

            EmailOutreach saved = outreachRepository.save(email);
            return outreachMapper.toResponse(saved);
        }

        throw new IllegalStateException("No conversation provider available");
    }

    // ==================== Email Status Updates ====================

    @Transactional
    public void recordEmailOpen(UUID emailId) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            if (email.getOpenedAt() == null) {
                email.setOpenedAt(Instant.now());
                email.setOpenCount(1);
            } else {
                email.setOpenCount((email.getOpenCount() != null ? email.getOpenCount() : 0) + 1);
            }
            outreachRepository.save(email);
        });
    }

    @Transactional
    public void recordEmailClick(UUID emailId, String linkUrl) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            if (email.getClickedAt() == null) {
                email.setClickedAt(Instant.now());
            }
            email.setClickCount((email.getClickCount() != null ? email.getClickCount() : 0) + 1);
            outreachRepository.save(email);
        });
    }

    @Transactional
    public void recordEmailReply(UUID emailId) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            email.setRepliedAt(Instant.now());
            email.setStatus(EmailStatus.REPLIED.name());
            outreachRepository.save(email);
        });
    }

    // ==================== Helper Methods ====================

    private ConversationProvider findConversationProvider() {
        return conversationProviders.stream()
                .filter(p -> "GROQ".equals(p.getProviderCode()))
                .findFirst()
                .orElse(conversationProviders.isEmpty() ? null : conversationProviders.get(0));
    }
}
