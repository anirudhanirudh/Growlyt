package com.growlyt.module.sales.service;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.mapper.EmailOutreachMapper;
import com.growlyt.module.sales.mapper.EmailSequenceMapper;
import com.growlyt.module.sales.provider.ConversationProvider;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    private final EmailSequenceMapper sequenceMapper;
    private final EmailOutreachMapper outreachMapper;
    private final List<ConversationProvider> conversationProviders;

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)}}");

    // ==================== Sequence CRUD ====================

    @Transactional
    public EmailSequenceResponse createSequence(CreateEmailSequenceRequest request, Long orgId) {
        log.info("Creating email sequence for org: {}", orgId);

        EmailSequence entity = sequenceMapper.toEntity(request);
        entity.setOrganizationId(orgId);
        entity.setIsActive(true);
        entity.setTotalSent(0);
        entity.setTotalOpened(0);
        entity.setTotalClicked(0);
        entity.setTotalReplied(0);
        entity.setTotalUnsubscribed(0);

        EmailSequence saved = sequenceRepository.save(entity);
        log.info("Created sequence: {} for org: {}", saved.getId(), orgId);

        return sequenceMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EmailSequenceResponse getSequence(Long id, Long orgId) {
        EmailSequence entity = sequenceRepository.findById(id)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + id));
        return sequenceMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<EmailSequenceResponse> listSequences(Long orgId, Boolean activeOnly, Pageable pageable) {
        Page<EmailSequence> page;
        if (Boolean.TRUE.equals(activeOnly)) {
            page = sequenceRepository.findByOrganizationIdAndIsActiveTrue(orgId, pageable);
        } else {
            page = sequenceRepository.findByOrganizationId(orgId, pageable);
        }
        return page.map(sequenceMapper::toResponse);
    }

    @Transactional
    public EmailSequenceResponse updateSequence(Long id, CreateEmailSequenceRequest request, Long orgId) {
        EmailSequence entity = sequenceRepository.findById(id)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + id));

        sequenceMapper.updateEntity(entity, request);
        EmailSequence saved = sequenceRepository.save(entity);
        return sequenceMapper.toResponse(saved);
    }

    @Transactional
    public void deleteSequence(Long id, Long orgId) {
        EmailSequence entity = sequenceRepository.findById(id)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + id));

        entity.setIsActive(false);
        sequenceRepository.save(entity);
        log.info("Deactivated sequence: {} for org: {}", id, orgId);
    }

    // ==================== Email Sending ====================

    @Transactional
    public EmailOutreachMapper.EmailOutreachResponse sendEmail(SendEmailRequest request, Long orgId) {
        log.info("Sending email to lead: {}", request.getLeadId());

        SalesLead lead = leadRepository.findById(request.getLeadId())
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getLeadId()));

        // Check compliance
        checkEmailCompliance(lead.getEmail(), orgId);

        // Personalize content
        String subject = personalizeContent(request.getSubject(), lead, request.getPersonalizationData());
        String body = personalizeContent(request.getBody(), lead, request.getPersonalizationData());

        EmailOutreach email = EmailOutreach.builder()
                .organizationId(orgId)
                .salesLead(lead)
                .sequenceId(request.getSequenceId())
                .sequenceStep(request.getSequenceStep())
                .subject(subject)
                .body(body)
                .personalizationData(request.getPersonalizationData())
                .status(EmailStatus.QUEUED.name())
                .scheduledAt(request.getScheduledAt() != null ? request.getScheduledAt() : Instant.now())
                .build();

        EmailOutreach saved = outreachRepository.save(email);

        // If not scheduled for later, send immediately
        if (request.getScheduledAt() == null || !request.getScheduledAt().isAfter(Instant.now())) {
            sendEmailNow(saved);
        }

        // Update lead outreach tracking
        lead.setEmailAttempts(lead.getEmailAttempts() != null ? lead.getEmailAttempts() + 1 : 1);
        lead.setLastContactedAt(Instant.now());
        leadRepository.save(lead);

        log.info("Email queued: {} for lead: {}", saved.getId(), lead.getId());
        return outreachMapper.toResponse(saved);
    }

    private void sendEmailNow(EmailOutreach email) {
        // In production, this would integrate with email provider (SendGrid, Mailgun, etc.)
        email.setStatus(EmailStatus.SENT.name());
        email.setSentAt(Instant.now());
        outreachRepository.save(email);

        // Update sequence stats
        if (email.getSequenceId() != null) {
            sequenceRepository.findById(email.getSequenceId()).ifPresent(seq -> {
                seq.setTotalSent(seq.getTotalSent() + 1);
                sequenceRepository.save(seq);
            });
        }

        log.info("Email sent: {}", email.getId());
    }

    private void checkEmailCompliance(String email, Long orgId) {
        Optional<SalesCompliance> compliance = complianceRepository
                .findByOrganizationIdAndContactTypeAndContactValue(orgId, "EMAIL", email);

        if (compliance.isPresent()) {
            if (Boolean.TRUE.equals(compliance.get().getDncListed())) {
                throw new IllegalStateException("Cannot email address on suppression list: " + email);
            }
            if (Boolean.TRUE.equals(compliance.get().getOptedOut())) {
                throw new IllegalStateException("Email address has opted out: " + email);
            }
        }
    }

    // ==================== AI Email Generation ====================

    @Transactional
    public GenerateEmailResponse generateEmail(GenerateEmailRequest request, Long orgId) {
        log.info("Generating AI email for org: {}", orgId);

        ConversationProvider provider = findConversationProvider();

        // Build lead context
        String leadContext = "";
        if (request.getLeadId() != null) {
            SalesLead lead = leadRepository.findById(request.getLeadId()).orElse(null);
            if (lead != null) {
                leadContext = String.format("%s %s at %s (%s)",
                        lead.getFirstName(),
                        lead.getLastName(),
                        lead.getCompany(),
                        lead.getJobTitle());
            }
        }

        ConversationProvider.EmailGenerationResponse generated = provider.generateEmail(
                new ConversationProvider.EmailGenerationRequest(
                        leadContext,
                        request.getPurpose(),
                        request.getPreviousInteraction(),
                        request.getTone(),
                        request.getPersonalizationData()
                )
        );

        return GenerateEmailResponse.builder()
                .subject(generated.subject())
                .body(generated.body())
                .variables(generated.variables())
                .tone(generated.detectedTone())
                .build();
    }

    // ==================== Sequence Enrollment ====================

    @Transactional
    public void enrollInSequence(Long leadId, Long sequenceId, Long orgId) {
        log.info("Enrolling lead {} in sequence {}", leadId, sequenceId);

        SalesLead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + leadId));

        EmailSequence sequence = sequenceRepository.findById(sequenceId)
                .filter(s -> s.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Sequence not found: " + sequenceId));

        // Check if already enrolled
        boolean alreadyEnrolled = outreachRepository.existsBySalesLeadIdAndSequenceId(leadId, sequenceId);
        if (alreadyEnrolled) {
            log.warn("Lead {} already enrolled in sequence {}", leadId, sequenceId);
            return;
        }

        // Schedule first email
        List<Map<String, Object>> steps = sequence.getSteps();
        if (steps != null && !steps.isEmpty()) {
            Map<String, Object> firstStep = steps.get(0);

            Instant scheduledAt = Instant.now();
            if (firstStep.containsKey("delayDays")) {
                scheduledAt = scheduledAt.plus(((Number) firstStep.get("delayDays")).longValue(), ChronoUnit.DAYS);
            }
            if (firstStep.containsKey("delayHours")) {
                scheduledAt = scheduledAt.plus(((Number) firstStep.get("delayHours")).longValue(), ChronoUnit.HOURS);
            }

            EmailOutreach email = EmailOutreach.builder()
                    .organizationId(orgId)
                    .salesLead(lead)
                    .sequenceId(sequenceId)
                    .sequenceStep(1)
                    .subject((String) firstStep.get("subject"))
                    .body((String) firstStep.get("body"))
                    .status(EmailStatus.QUEUED.name())
                    .scheduledAt(scheduledAt)
                    .build();

            outreachRepository.save(email);
        }

        log.info("Lead {} enrolled in sequence {}", leadId, sequenceId);
    }

    @Transactional
    public void unenrollFromSequence(Long leadId, Long sequenceId, Long orgId) {
        log.info("Unenrolling lead {} from sequence {}", leadId, sequenceId);

        // Cancel all pending emails
        List<EmailOutreach> pendingEmails = outreachRepository
                .findBySalesLeadIdAndSequenceIdAndStatus(leadId, sequenceId, EmailStatus.QUEUED.name());

        for (EmailOutreach email : pendingEmails) {
            email.setStatus(EmailStatus.CANCELLED.name());
            outreachRepository.save(email);
        }

        log.info("Unenrolled lead {} from sequence {}", leadId, sequenceId);
    }

    // ==================== Email Tracking ====================

    @Transactional
    public void trackOpen(Long emailId) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            if (email.getOpenedAt() == null) {
                email.setOpenedAt(Instant.now());
            }
            email.setOpenCount(email.getOpenCount() != null ? email.getOpenCount() + 1 : 1);
            email.setStatus(EmailStatus.OPENED.name());
            outreachRepository.save(email);

            // Update sequence stats
            if (email.getSequenceId() != null) {
                sequenceRepository.findById(email.getSequenceId()).ifPresent(seq -> {
                    seq.setTotalOpened(seq.getTotalOpened() + 1);
                    sequenceRepository.save(seq);
                });
            }
        });
    }

    @Transactional
    public void trackClick(Long emailId, String link) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            if (email.getClickedAt() == null) {
                email.setClickedAt(Instant.now());
            }
            email.setClickCount(email.getClickCount() != null ? email.getClickCount() + 1 : 1);
            email.setStatus(EmailStatus.CLICKED.name());
            outreachRepository.save(email);

            // Update sequence stats
            if (email.getSequenceId() != null) {
                sequenceRepository.findById(email.getSequenceId()).ifPresent(seq -> {
                    seq.setTotalClicked(seq.getTotalClicked() + 1);
                    sequenceRepository.save(seq);
                });
            }
        });
    }

    @Transactional
    public void trackReply(Long emailId) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            email.setRepliedAt(Instant.now());
            email.setStatus(EmailStatus.REPLIED.name());
            outreachRepository.save(email);

            // Update sequence stats
            if (email.getSequenceId() != null) {
                sequenceRepository.findById(email.getSequenceId()).ifPresent(seq -> {
                    seq.setTotalReplied(seq.getTotalReplied() + 1);
                    sequenceRepository.save(seq);
                });
            }

            // Unenroll from sequence on reply
            if (email.getSequenceId() != null && email.getSalesLead() != null) {
                unenrollFromSequence(email.getSalesLead().getId(), email.getSequenceId(),
                        email.getOrganizationId());
            }
        });
    }

    @Transactional
    public void trackBounce(Long emailId, String bounceType) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            email.setBouncedAt(Instant.now());
            email.setBounceType(bounceType);
            email.setStatus(EmailStatus.BOUNCED.name());
            outreachRepository.save(email);

            // Update lead email validation
            if (email.getSalesLead() != null) {
                email.getSalesLead().setEmailValidation(ValidationStatus.INVALID.name());
                leadRepository.save(email.getSalesLead());
            }
        });
    }

    @Transactional
    public void trackUnsubscribe(Long emailId) {
        outreachRepository.findById(emailId).ifPresent(email -> {
            email.setUnsubscribedAt(Instant.now());
            email.setStatus(EmailStatus.UNSUBSCRIBED.name());
            outreachRepository.save(email);

            // Update sequence stats
            if (email.getSequenceId() != null) {
                sequenceRepository.findById(email.getSequenceId()).ifPresent(seq -> {
                    seq.setTotalUnsubscribed(seq.getTotalUnsubscribed() + 1);
                    sequenceRepository.save(seq);
                });
            }

            // Add to suppression list
            if (email.getSalesLead() != null) {
                SalesCompliance compliance = SalesCompliance.builder()
                        .organizationId(email.getOrganizationId())
                        .salesLead(email.getSalesLead())
                        .contactType("EMAIL")
                        .contactValue(email.getSalesLead().getEmail())
                        .optedOut(true)
                        .optOutAt(Instant.now())
                        .optOutChannel("EMAIL_LINK")
                        .canSpamCompliant(true)
                        .build();
                complianceRepository.save(compliance);
            }

            // Unenroll from all sequences
            if (email.getSalesLead() != null) {
                List<Long> activeSequences = outreachRepository
                        .findActiveSequenceIdsForLead(email.getSalesLead().getId());
                for (Long seqId : activeSequences) {
                    unenrollFromSequence(email.getSalesLead().getId(), seqId, email.getOrganizationId());
                }
            }
        });
    }

    // ==================== Scheduled Tasks ====================

    @Scheduled(fixedRate = 60000) // Every minute
    @Transactional
    public void processScheduledEmails() {
        List<EmailOutreach> readyToSend = outreachRepository.findReadyToSend(Instant.now());

        for (EmailOutreach email : readyToSend) {
            try {
                // Check compliance before sending
                checkEmailCompliance(email.getSalesLead().getEmail(), email.getOrganizationId());
                sendEmailNow(email);
            } catch (Exception e) {
                log.error("Failed to send email: {}", email.getId(), e);
                email.setStatus(EmailStatus.FAILED.name());
                outreachRepository.save(email);
            }
        }
    }

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void processSequenceProgression() {
        // Find emails that triggered next step (opened, clicked, etc.)
        // This would be more sophisticated in production
        log.debug("Processing sequence progressions");
    }

    // ==================== Helper Methods ====================

    private String personalizeContent(String content, SalesLead lead, Map<String, Object> additionalData) {
        if (content == null) return null;

        Map<String, String> variables = new HashMap<>();
        variables.put("firstName", lead.getFirstName() != null ? lead.getFirstName() : "there");
        variables.put("lastName", lead.getLastName() != null ? lead.getLastName() : "");
        variables.put("fullName", lead.getFullName() != null ? lead.getFullName() : "there");
        variables.put("company", lead.getCompany() != null ? lead.getCompany() : "your company");
        variables.put("jobTitle", lead.getJobTitle() != null ? lead.getJobTitle() : "");
        variables.put("email", lead.getEmail() != null ? lead.getEmail() : "");

        if (additionalData != null) {
            additionalData.forEach((k, v) -> variables.put(k, v != null ? v.toString() : ""));
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(content);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String variable = matcher.group(1);
            String replacement = variables.getOrDefault(variable, "{{" + variable + "}}");
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private ConversationProvider findConversationProvider() {
        return conversationProviders.stream()
                .filter(p -> "GROQ".equals(p.getProviderCode()))
                .findFirst()
                .orElse(conversationProviders.get(0));
    }
}
