package com.growlyt.module.lead.service;

import com.growlyt.module.lead.entity.*;
import com.growlyt.module.lead.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for executing nurture sequence steps.
 * Runs on a schedule to process leads that are due for the next step.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NurtureExecutionService {

    private final NurtureEnrollmentRepository enrollmentRepository;
    private final NurtureSequenceRepository sequenceRepository;
    private final NurtureStepRepository stepRepository;
    private final LeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final EmailSendRepository emailSendRepository;
    private final EmailTemplateRepository templateRepository;

    /**
     * Process nurture steps every 5 minutes.
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    @Transactional
    public void processNurtureSteps() {
        log.debug("Starting nurture step processing");

        Instant now = Instant.now();
        List<NurtureEnrollment> enrollments = enrollmentRepository.findReadyForProcessing(now);

        log.info("Found {} enrollments ready for processing", enrollments.size());

        for (NurtureEnrollment enrollment : enrollments) {
            try {
                processEnrollment(enrollment);
            } catch (Exception e) {
                log.error("Error processing enrollment {}: {}", enrollment.getId(), e.getMessage(), e);
            }
        }

        log.debug("Completed nurture step processing");
    }

    /**
     * Process a single enrollment.
     */
    @Transactional
    public void processEnrollment(NurtureEnrollment enrollment) {
        UUID sequenceId = enrollment.getSequenceId();
        UUID leadId = enrollment.getLeadId();
        int currentStepNumber = enrollment.getCurrentStep();

        log.debug("Processing enrollment {} - lead {} - step {}", enrollment.getId(), leadId, currentStepNumber);

        // Get sequence
        NurtureSequence sequence = sequenceRepository.findById(sequenceId).orElse(null);
        if (sequence == null || !sequence.getIsActive()) {
            log.info("Sequence {} not found or inactive, exiting enrollment", sequenceId);
            enrollment.exit("Sequence inactive");
            enrollmentRepository.save(enrollment);
            return;
        }

        // Get lead
        Lead lead = leadRepository.findById(leadId).orElse(null);
        if (lead == null) {
            log.info("Lead {} not found, exiting enrollment", leadId);
            enrollment.exit("Lead deleted");
            enrollmentRepository.save(enrollment);
            return;
        }

        // Check exit conditions
        if (checkExitConditions(sequence, lead)) {
            log.info("Lead {} meets exit conditions, exiting enrollment", leadId);
            enrollment.exit("Exit conditions met");
            enrollmentRepository.save(enrollment);
            updateLeadNurtureStatus(lead, NurtureStatus.EXITED);
            return;
        }

        // Check send window
        if (!isWithinSendWindow(sequence)) {
            log.debug("Outside send window, skipping processing for enrollment {}", enrollment.getId());
            return;
        }

        // Get current step
        Optional<NurtureStep> stepOpt = stepRepository.findBySequenceIdAndStepNumber(sequenceId, currentStepNumber);
        if (stepOpt.isEmpty()) {
            log.info("Step {} not found, completing enrollment", currentStepNumber);
            completeEnrollment(enrollment, sequence);
            return;
        }

        NurtureStep step = stepOpt.get();

        // Execute step based on type
        int nextStepNumber = executeStep(step, lead, enrollment, sequence);

        // Advance to next step or complete
        if (nextStepNumber <= 0 || nextStepNumber > sequence.getStepCount()) {
            completeEnrollment(enrollment, sequence);
        } else {
            advanceToNextStep(enrollment, sequence, nextStepNumber);
        }
    }

    /**
     * Execute a step and return the next step number.
     */
    private int executeStep(NurtureStep step, Lead lead, NurtureEnrollment enrollment, NurtureSequence sequence) {
        log.debug("Executing step {} (type: {}) for lead {}", step.getStepNumber(), step.getStepType(), lead.getId());

        return switch (step.getStepType()) {
            case EMAIL -> executeEmailStep(step, lead, enrollment, sequence);
            case WAIT -> executeWaitStep(step);
            case CONDITION -> executeConditionStep(step, lead, enrollment);
            case ACTION -> executeActionStep(step, lead, enrollment);
        };
    }

    /**
     * Execute an email step.
     */
    private int executeEmailStep(NurtureStep step, Lead lead, NurtureEnrollment enrollment, NurtureSequence sequence) {
        // Check if email already sent for this step
        if (emailSendRepository.existsByLeadIdAndStepIdAndStatusNot(lead.getId(), step.getId(), EmailSendStatus.FAILED)) {
            log.debug("Email already sent for step {}, advancing", step.getStepNumber());
            return step.getStepNumber() + 1;
        }

        // Get email template
        EmailTemplate template = null;
        if (step.getEmailTemplateId() != null) {
            template = templateRepository.findById(step.getEmailTemplateId()).orElse(null);
        }

        String subject = step.getEmailSubject();
        String content = step.getEmailContent();

        if (template != null) {
            if (subject == null || subject.isBlank()) {
                subject = template.getSubject();
            }
            if (content == null || content.isBlank()) {
                content = template.getHtmlContent();
            }
        }

        if (subject == null || content == null) {
            log.warn("Email step {} has no subject or content, skipping", step.getId());
            return step.getStepNumber() + 1;
        }

        // Render variables
        Map<String, String> variables = buildVariables(lead);
        subject = renderTemplate(subject, variables);
        content = renderTemplate(content, variables);

        // Create email send record
        EmailSend emailSend = EmailSend.builder()
                .organizationId(lead.getOrganizationId())
                .leadId(lead.getId())
                .templateId(step.getEmailTemplateId())
                .sequenceId(sequence.getId())
                .stepId(step.getId())
                .toEmail(lead.getEmail())
                .subject(subject)
                .fromEmail(sequence.getFromEmail())
                .fromName(sequence.getFromName())
                .replyTo(sequence.getReplyToEmail())
                .htmlContent(content)
                .status(EmailSendStatus.PENDING)
                .build();

        emailSend = emailSendRepository.save(emailSend);

        // TODO: Actually send the email via email provider
        // For now, just mark as sent
        emailSend.markSent();
        emailSendRepository.save(emailSend);

        // Update stats
        enrollment.incrementEmailsSent();
        enrollmentRepository.save(enrollment);

        if (step.getEmailTemplateId() != null) {
            templateRepository.incrementSendCount(step.getEmailTemplateId());
        }

        // Record activity
        recordActivity(lead, LeadActivity.TYPE_EMAIL_OPEN, Map.of(
                "sequenceId", sequence.getId().toString(),
                "stepNumber", String.valueOf(step.getStepNumber()),
                "emailSubject", subject
        ));

        log.info("Sent nurture email to lead {} for step {}", lead.getId(), step.getStepNumber());
        return step.getStepNumber() + 1;
    }

    /**
     * Execute a wait step.
     */
    private int executeWaitStep(NurtureStep step) {
        // Wait steps are handled by the delay calculation, just advance
        return step.getStepNumber() + 1;
    }

    /**
     * Execute a condition step.
     */
    private int executeConditionStep(NurtureStep step, Lead lead, NurtureEnrollment enrollment) {
        boolean conditionMet = evaluateCondition(step, lead, enrollment);

        if (conditionMet) {
            return step.getTrueNextStep() != null ? step.getTrueNextStep() : step.getStepNumber() + 1;
        } else {
            return step.getFalseNextStep() != null ? step.getFalseNextStep() : step.getStepNumber() + 1;
        }
    }

    /**
     * Execute an action step.
     */
    private int executeActionStep(NurtureStep step, Lead lead, NurtureEnrollment enrollment) {
        ActionType actionType = step.getActionType();
        Map<String, Object> config = step.getActionConfig();

        if (actionType == null) {
            return step.getStepNumber() + 1;
        }

        switch (actionType) {
            case ADD_TAG -> {
                String tag = (String) config.get("tag");
                if (tag != null) {
                    lead.addTag(tag);
                    leadRepository.save(lead);
                }
            }
            case REMOVE_TAG -> {
                String tag = (String) config.get("tag");
                if (tag != null) {
                    lead.removeTag(tag);
                    leadRepository.save(lead);
                }
            }
            case UPDATE_SCORE -> {
                Integer delta = (Integer) config.get("score_delta");
                if (delta != null) {
                    lead.updateScore(delta);
                    leadRepository.save(lead);
                }
            }
            case UPDATE_STATUS -> {
                String status = (String) config.get("status");
                if (status != null) {
                    try {
                        lead.setStatus(LeadStatus.valueOf(status));
                        lead.setStatusChangedAt(Instant.now());
                        leadRepository.save(lead);
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid status in action config: {}", status);
                    }
                }
            }
            case ASSIGN_TO -> {
                String userId = (String) config.get("user_id");
                if (userId != null) {
                    lead.setAssignedTo(UUID.fromString(userId));
                    lead.setAssignedAt(Instant.now());
                    leadRepository.save(lead);
                }
            }
            case NOTIFY_USER, WEBHOOK -> {
                // TODO: Implement notification/webhook
                log.info("Would execute {} action", actionType);
            }
        }

        return step.getStepNumber() + 1;
    }

    /**
     * Evaluate a condition.
     */
    private boolean evaluateCondition(NurtureStep step, Lead lead, NurtureEnrollment enrollment) {
        ConditionType conditionType = step.getConditionType();
        Map<String, Object> config = step.getConditionConfig();

        if (conditionType == null) {
            return true;
        }

        return switch (conditionType) {
            case EMAIL_OPENED -> enrollment.getEmailsOpened() > 0;
            case EMAIL_CLICKED -> enrollment.getEmailsClicked() > 0;
            case SCORE_ABOVE -> {
                Integer threshold = (Integer) config.get("threshold");
                yield threshold != null && lead.getScore() > threshold;
            }
            case SCORE_BELOW -> {
                Integer threshold = (Integer) config.get("threshold");
                yield threshold != null && lead.getScore() < threshold;
            }
            case TAG_EXISTS -> {
                String tag = (String) config.get("tag");
                yield tag != null && lead.getTags() != null && lead.getTags().contains(tag);
            }
            case STATUS_EQUALS -> {
                String status = (String) config.get("status");
                yield status != null && lead.getStatus().name().equals(status);
            }
            case CUSTOM -> true; // Custom conditions need specific implementation
        };
    }

    /**
     * Check exit conditions.
     */
    @SuppressWarnings("unchecked")
    private boolean checkExitConditions(NurtureSequence sequence, Lead lead) {
        List<Map<String, Object>> conditions = sequence.getExitConditions();
        if (conditions == null || conditions.isEmpty()) {
            return false;
        }

        for (Map<String, Object> condition : conditions) {
            String type = (String) condition.get("type");
            if (type == null) continue;

            boolean met = switch (type) {
                case "UNSUBSCRIBE" -> lead.getNurtureStatus() == NurtureStatus.UNSUBSCRIBED;
                case "STATUS_CHANGE" -> {
                    String value = (String) condition.get("value");
                    yield value != null && lead.getStatus().name().equals(value);
                }
                case "SCORE_ABOVE" -> {
                    Integer threshold = (Integer) condition.get("value");
                    yield threshold != null && lead.getScore() >= threshold;
                }
                case "CONVERTED" -> lead.getStatus() == LeadStatus.WON;
                default -> false;
            };

            if (met) {
                log.debug("Exit condition {} met for lead {}", type, lead.getId());
                return true;
            }
        }

        return false;
    }

    /**
     * Check if current time is within send window.
     */
    @SuppressWarnings("unchecked")
    private boolean isWithinSendWindow(NurtureSequence sequence) {
        Map<String, Object> sendWindow = sequence.getSendWindow();
        if (sendWindow == null || sendWindow.isEmpty()) {
            return true; // No window defined, always send
        }

        String timezone = sequence.getTimezone() != null ? sequence.getTimezone() : "UTC";
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(timezone));

        // Check day of week
        List<String> days = (List<String>) sendWindow.get("days");
        if (days != null && !days.isEmpty()) {
            String currentDay = now.getDayOfWeek().name().toLowerCase();
            if (!days.contains(currentDay)) {
                return false;
            }
        }

        // Check hours
        Map<String, Integer> hours = (Map<String, Integer>) sendWindow.get("hours");
        if (hours != null) {
            Integer start = hours.get("start");
            Integer end = hours.get("end");

            if (start != null && end != null) {
                int currentHour = now.getHour();
                if (currentHour < start || currentHour >= end) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Complete the enrollment.
     */
    private void completeEnrollment(NurtureEnrollment enrollment, NurtureSequence sequence) {
        enrollment.markCompleted();
        enrollmentRepository.save(enrollment);

        sequenceRepository.incrementCompletedCount(sequence.getId());

        // Update lead
        Lead lead = leadRepository.findById(enrollment.getLeadId()).orElse(null);
        if (lead != null) {
            updateLeadNurtureStatus(lead, NurtureStatus.COMPLETED);
        }

        log.info("Completed enrollment {} for sequence {}", enrollment.getId(), sequence.getId());
    }

    /**
     * Advance to the next step.
     */
    private void advanceToNextStep(NurtureEnrollment enrollment, NurtureSequence sequence, int nextStepNumber) {
        Optional<NurtureStep> nextStepOpt = stepRepository.findBySequenceIdAndStepNumber(sequence.getId(), nextStepNumber);

        if (nextStepOpt.isEmpty()) {
            completeEnrollment(enrollment, sequence);
            return;
        }

        NurtureStep nextStep = nextStepOpt.get();
        Instant nextStepTime = Instant.now().plus(nextStep.getTotalDelayHours(), ChronoUnit.HOURS);

        enrollment.advanceToStep(nextStepNumber, nextStepTime);
        enrollmentRepository.save(enrollment);

        // Update lead
        Lead lead = leadRepository.findById(enrollment.getLeadId()).orElse(null);
        if (lead != null) {
            lead.setNurtureStep(nextStepNumber);
            lead.setNurtureNextStepAt(nextStepTime);
            leadRepository.save(lead);
        }

        log.debug("Advanced enrollment {} to step {} scheduled for {}", enrollment.getId(), nextStepNumber, nextStepTime);
    }

    /**
     * Update lead nurture status.
     */
    private void updateLeadNurtureStatus(Lead lead, NurtureStatus status) {
        lead.setNurtureStatus(status);
        lead.setNurtureNextStepAt(null);
        leadRepository.save(lead);
    }

    /**
     * Build template variables from lead data.
     */
    private Map<String, String> buildVariables(Lead lead) {
        Map<String, String> variables = new HashMap<>();
        variables.put("first_name", lead.getFirstName() != null ? lead.getFirstName() : "");
        variables.put("last_name", lead.getLastName() != null ? lead.getLastName() : "");
        variables.put("email", lead.getEmail());
        variables.put("company", lead.getCompany() != null ? lead.getCompany() : "");
        variables.put("job_title", lead.getJobTitle() != null ? lead.getJobTitle() : "");
        variables.put("unsubscribe_link", buildUnsubscribeLink(lead.getId()));
        variables.put("view_in_browser_link", "#");
        variables.put("current_year", String.valueOf(java.time.Year.now().getValue()));
        variables.put("organization_name", "Growlyt");
        return variables;
    }

    /**
     * Render template with variable substitution.
     */
    private String renderTemplate(String template, Map<String, String> variables) {
        if (template == null) return null;

        for (Map.Entry<String, String> entry : variables.entrySet()) {
            template = template.replace("{{" + entry.getKey() + "}}", entry.getValue());
            template = template.replace("{{ " + entry.getKey() + " }}", entry.getValue());
        }

        return template;
    }

    /**
     * Build unsubscribe link.
     */
    private String buildUnsubscribeLink(UUID leadId) {
        return "/api/v1/leads/unsubscribe?lead=" + leadId;
    }

    /**
     * Record lead activity.
     */
    private void recordActivity(Lead lead, String activityType, Map<String, Object> data) {
        LeadActivity activity = LeadActivity.builder()
                .leadId(lead.getId())
                .organizationId(lead.getOrganizationId())
                .activityType(activityType)
                .activityData(data)
                .build();
        activityRepository.save(activity);
    }
}
