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
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for nurture sequence operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NurtureService {

    private final NurtureSequenceRepository sequenceRepository;
    private final NurtureStepRepository stepRepository;
    private final NurtureEnrollmentRepository enrollmentRepository;
    private final LeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;

    /**
     * List sequences for organization.
     */
    @Transactional(readOnly = true)
    public Page<NurtureSequenceResponse> listSequences(UUID organizationId, Pageable pageable) {
        Page<NurtureSequence> sequences = sequenceRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
        return sequences.map(this::toResponseWithAnalytics);
    }

    /**
     * Get active sequences.
     */
    @Transactional(readOnly = true)
    public List<NurtureSequenceResponse> getActiveSequences(UUID organizationId) {
        List<NurtureSequence> sequences = sequenceRepository.findByOrganizationIdAndIsActiveTrueOrderByName(organizationId);
        return sequences.stream().map(this::toResponseWithAnalytics).toList();
    }

    /**
     * Get sequence by ID.
     */
    @Transactional(readOnly = true)
    public NurtureSequenceResponse getSequence(UUID sequenceId, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);
        NurtureSequenceResponse response = toResponseWithAnalytics(sequence);

        // Load steps
        List<NurtureStep> steps = stepRepository.findBySequenceIdOrderByStepNumberAsc(sequenceId);
        response.setSteps(steps.stream().map(NurtureStepResponse::from).toList());

        return response;
    }

    /**
     * Create sequence.
     */
    @Transactional
    public NurtureSequenceResponse createSequence(CreateNurtureSequenceRequest request, UUID organizationId) {
        NurtureSequence sequence = NurtureSequence.builder()
                .organizationId(organizationId)
                .name(request.getName())
                .description(request.getDescription())
                .goal(request.getGoal())
                .triggerType(request.getTriggerType() != null ? request.getTriggerType() : TriggerType.MANUAL)
                .triggerConditions(request.getTriggerConditions() != null ? request.getTriggerConditions() : new HashMap<>())
                .sendWindow(request.getSendWindow() != null ? request.getSendWindow() : getDefaultSendWindow())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .exitConditions(request.getExitConditions() != null ? request.getExitConditions() : new ArrayList<>())
                .fromName(request.getFromName())
                .fromEmail(request.getFromEmail())
                .replyToEmail(request.getReplyToEmail())
                .isActive(false)
                .stepCount(0)
                .enrolledCount(0)
                .completedCount(0)
                .build();

        sequence = sequenceRepository.save(sequence);
        log.info("Created nurture sequence {} for org {}", sequence.getId(), organizationId);
        return NurtureSequenceResponse.from(sequence);
    }

    /**
     * Update sequence.
     */
    @Transactional
    public NurtureSequenceResponse updateSequence(UUID sequenceId, CreateNurtureSequenceRequest request, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);

        sequence.setName(request.getName());
        sequence.setDescription(request.getDescription());
        sequence.setGoal(request.getGoal());
        if (request.getTriggerType() != null) sequence.setTriggerType(request.getTriggerType());
        if (request.getTriggerConditions() != null) sequence.setTriggerConditions(request.getTriggerConditions());
        if (request.getSendWindow() != null) sequence.setSendWindow(request.getSendWindow());
        if (request.getTimezone() != null) sequence.setTimezone(request.getTimezone());
        if (request.getExitConditions() != null) sequence.setExitConditions(request.getExitConditions());
        sequence.setFromName(request.getFromName());
        sequence.setFromEmail(request.getFromEmail());
        sequence.setReplyToEmail(request.getReplyToEmail());

        sequence = sequenceRepository.save(sequence);
        log.info("Updated nurture sequence {}", sequenceId);
        return toResponseWithAnalytics(sequence);
    }

    /**
     * Delete sequence.
     */
    @Transactional
    public void deleteSequence(UUID sequenceId, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);

        // Check for active enrollments
        long activeEnrollments = enrollmentRepository.countBySequenceIdAndStatus(sequenceId, NurtureStatus.ACTIVE);
        if (activeEnrollments > 0) {
            throw new IllegalStateException("Cannot delete sequence with " + activeEnrollments + " active enrollments");
        }

        sequenceRepository.delete(sequence);
        log.info("Deleted nurture sequence {}", sequenceId);
    }

    /**
     * Activate sequence.
     */
    @Transactional
    public NurtureSequenceResponse activateSequence(UUID sequenceId, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);

        // Validate sequence has steps
        long stepCount = stepRepository.countBySequenceId(sequenceId);
        if (stepCount == 0) {
            throw new IllegalStateException("Cannot activate sequence with no steps");
        }

        sequence.setIsActive(true);
        sequence = sequenceRepository.save(sequence);
        log.info("Activated nurture sequence {}", sequenceId);
        return NurtureSequenceResponse.from(sequence);
    }

    /**
     * Deactivate sequence.
     */
    @Transactional
    public NurtureSequenceResponse deactivateSequence(UUID sequenceId, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);
        sequence.setIsActive(false);
        sequence = sequenceRepository.save(sequence);
        log.info("Deactivated nurture sequence {}", sequenceId);
        return NurtureSequenceResponse.from(sequence);
    }

    /**
     * Create step.
     */
    @Transactional
    public NurtureStepResponse createStep(UUID sequenceId, CreateNurtureStepRequest request, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);

        int stepNumber;
        if (request.getPosition() != null) {
            stepNumber = request.getPosition();
            // Shift existing steps
            List<NurtureStep> existingSteps = stepRepository.findBySequenceIdOrderByStepNumberAsc(sequenceId);
            for (NurtureStep step : existingSteps) {
                if (step.getStepNumber() >= stepNumber) {
                    step.setStepNumber(step.getStepNumber() + 1);
                    stepRepository.save(step);
                }
            }
        } else {
            stepNumber = stepRepository.getMaxStepNumber(sequenceId) + 1;
        }

        NurtureStep step = NurtureStep.builder()
                .sequenceId(sequenceId)
                .stepNumber(stepNumber)
                .stepType(request.getStepType())
                .name(request.getName())
                .delayDays(request.getDelayDays() != null ? request.getDelayDays() : 0)
                .delayHours(request.getDelayHours() != null ? request.getDelayHours() : 0)
                .emailTemplateId(request.getEmailTemplateId())
                .emailSubject(request.getEmailSubject())
                .emailPreviewText(request.getEmailPreviewText())
                .emailContent(request.getEmailContent())
                .conditionType(request.getConditionType())
                .conditionConfig(request.getConditionConfig() != null ? request.getConditionConfig() : new HashMap<>())
                .trueNextStep(request.getTrueNextStep())
                .falseNextStep(request.getFalseNextStep())
                .actionType(request.getActionType())
                .actionConfig(request.getActionConfig() != null ? request.getActionConfig() : new HashMap<>())
                .isActive(true)
                .build();

        step = stepRepository.save(step);

        // Update step count
        sequenceRepository.updateStepCount(sequenceId, (int) stepRepository.countBySequenceId(sequenceId));

        log.info("Created step {} in sequence {}", step.getId(), sequenceId);
        return NurtureStepResponse.from(step);
    }

    /**
     * Update step.
     */
    @Transactional
    public NurtureStepResponse updateStep(UUID sequenceId, UUID stepId, CreateNurtureStepRequest request, UUID organizationId) {
        findSequenceByIdAndOrg(sequenceId, organizationId);

        NurtureStep step = stepRepository.findById(stepId)
                .filter(s -> s.getSequenceId().equals(sequenceId))
                .orElseThrow(() -> new ResourceNotFoundException("Step not found: " + stepId));

        step.setStepType(request.getStepType());
        step.setName(request.getName());
        if (request.getDelayDays() != null) step.setDelayDays(request.getDelayDays());
        if (request.getDelayHours() != null) step.setDelayHours(request.getDelayHours());
        step.setEmailTemplateId(request.getEmailTemplateId());
        step.setEmailSubject(request.getEmailSubject());
        step.setEmailPreviewText(request.getEmailPreviewText());
        step.setEmailContent(request.getEmailContent());
        step.setConditionType(request.getConditionType());
        if (request.getConditionConfig() != null) step.setConditionConfig(request.getConditionConfig());
        step.setTrueNextStep(request.getTrueNextStep());
        step.setFalseNextStep(request.getFalseNextStep());
        step.setActionType(request.getActionType());
        if (request.getActionConfig() != null) step.setActionConfig(request.getActionConfig());

        step = stepRepository.save(step);
        log.info("Updated step {} in sequence {}", stepId, sequenceId);
        return NurtureStepResponse.from(step);
    }

    /**
     * Delete step.
     */
    @Transactional
    public void deleteStep(UUID sequenceId, UUID stepId, UUID organizationId) {
        findSequenceByIdAndOrg(sequenceId, organizationId);

        NurtureStep step = stepRepository.findById(stepId)
                .filter(s -> s.getSequenceId().equals(sequenceId))
                .orElseThrow(() -> new ResourceNotFoundException("Step not found: " + stepId));

        int deletedStepNumber = step.getStepNumber();
        stepRepository.delete(step);

        // Reorder remaining steps
        stepRepository.reorderAfterDeletion(sequenceId, deletedStepNumber);

        // Update step count
        sequenceRepository.updateStepCount(sequenceId, (int) stepRepository.countBySequenceId(sequenceId));

        log.info("Deleted step {} from sequence {}", stepId, sequenceId);
    }

    /**
     * Enroll lead in sequence.
     */
    @Transactional
    public void enrollLead(UUID leadId, UUID sequenceId, UUID organizationId) {
        NurtureSequence sequence = findSequenceByIdAndOrg(sequenceId, organizationId);

        if (!sequence.getIsActive()) {
            throw new IllegalStateException("Cannot enroll in inactive sequence");
        }

        // Check if already enrolled
        if (enrollmentRepository.existsByLeadIdAndSequenceIdAndStatusIn(leadId, sequenceId,
                List.of(NurtureStatus.ACTIVE, NurtureStatus.PAUSED))) {
            log.info("Lead {} already enrolled in sequence {}", leadId, sequenceId);
            return;
        }

        // Get first step
        NurtureStep firstStep = stepRepository.findBySequenceIdAndStepNumber(sequenceId, 1)
                .orElseThrow(() -> new IllegalStateException("Sequence has no steps"));

        Instant nextStepAt = calculateNextStepTime(firstStep, sequence);

        NurtureEnrollment enrollment = NurtureEnrollment.builder()
                .leadId(leadId)
                .sequenceId(sequenceId)
                .organizationId(organizationId)
                .currentStep(1)
                .status(NurtureStatus.ACTIVE)
                .nextStepAt(nextStepAt)
                .emailsSent(0)
                .emailsOpened(0)
                .emailsClicked(0)
                .build();

        enrollmentRepository.save(enrollment);
        sequenceRepository.incrementEnrolledCount(sequenceId);

        // Update lead
        Lead lead = leadRepository.findById(leadId).orElse(null);
        if (lead != null) {
            lead.setNurtureSequenceId(sequenceId);
            lead.setNurtureStep(1);
            lead.setNurtureStatus(NurtureStatus.ACTIVE);
            lead.setNurtureEnrolledAt(Instant.now());
            lead.setNurtureNextStepAt(nextStepAt);
            leadRepository.save(lead);
        }

        // Record activity
        LeadActivity activity = LeadActivity.builder()
                .leadId(leadId)
                .organizationId(organizationId)
                .activityType(LeadActivity.TYPE_NURTURE_ENROLLED)
                .activityData(Map.of("sequenceId", sequenceId.toString(), "sequenceName", sequence.getName()))
                .build();
        activityRepository.save(activity);

        log.info("Enrolled lead {} in sequence {}", leadId, sequenceId);
    }

    /**
     * Remove lead from sequence.
     */
    @Transactional
    public void unenrollLead(UUID leadId, UUID sequenceId, UUID organizationId, String reason) {
        Optional<NurtureEnrollment> enrollmentOpt = enrollmentRepository.findByLeadIdAndSequenceId(leadId, sequenceId);

        if (enrollmentOpt.isPresent()) {
            NurtureEnrollment enrollment = enrollmentOpt.get();
            enrollment.exit(reason);
            enrollmentRepository.save(enrollment);
        }

        // Update lead
        Lead lead = leadRepository.findById(leadId).orElse(null);
        if (lead != null && sequenceId.equals(lead.getNurtureSequenceId())) {
            lead.setNurtureStatus(NurtureStatus.EXITED);
            lead.setNurtureNextStepAt(null);
            leadRepository.save(lead);
        }

        // Record activity
        LeadActivity activity = LeadActivity.builder()
                .leadId(leadId)
                .organizationId(organizationId)
                .activityType(LeadActivity.TYPE_NURTURE_EXITED)
                .activityData(Map.of("sequenceId", sequenceId.toString(), "reason", reason))
                .build();
        activityRepository.save(activity);

        log.info("Unenrolled lead {} from sequence {} - reason: {}", leadId, sequenceId, reason);
    }

    /**
     * Get enrollments for sequence.
     */
    @Transactional(readOnly = true)
    public List<NurtureEnrollment> getSequenceEnrollments(UUID sequenceId, UUID organizationId) {
        findSequenceByIdAndOrg(sequenceId, organizationId);
        return enrollmentRepository.findBySequenceId(sequenceId);
    }

    // Private helper methods

    private NurtureSequence findSequenceByIdAndOrg(UUID sequenceId, UUID organizationId) {
        return sequenceRepository.findByIdAndOrganizationId(sequenceId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Sequence not found: " + sequenceId));
    }

    private NurtureSequenceResponse toResponseWithAnalytics(NurtureSequence sequence) {
        NurtureSequenceResponse response = NurtureSequenceResponse.from(sequence);

        // Add analytics
        long active = enrollmentRepository.countBySequenceIdAndStatus(sequence.getId(), NurtureStatus.ACTIVE);
        long paused = enrollmentRepository.countBySequenceIdAndStatus(sequence.getId(), NurtureStatus.PAUSED);
        long completed = enrollmentRepository.countBySequenceIdAndStatus(sequence.getId(), NurtureStatus.COMPLETED);

        response.setAnalytics(NurtureSequenceResponse.SequenceAnalytics.builder()
                .activeEnrollments((int) active)
                .pausedEnrollments((int) paused)
                .completedEnrollments((int) completed)
                .emailsSent(0) // TODO: Calculate from email sends
                .openRate(0.0)
                .clickRate(0.0)
                .completionRate(sequence.getEnrolledCount() > 0
                        ? (double) sequence.getCompletedCount() / sequence.getEnrolledCount()
                        : 0.0)
                .build());

        return response;
    }

    private Map<String, Object> getDefaultSendWindow() {
        Map<String, Object> sendWindow = new HashMap<>();
        sendWindow.put("days", Arrays.asList("monday", "tuesday", "wednesday", "thursday", "friday"));
        Map<String, Integer> hours = new HashMap<>();
        hours.put("start", 9);
        hours.put("end", 17);
        sendWindow.put("hours", hours);
        return sendWindow;
    }

    private Instant calculateNextStepTime(NurtureStep step, NurtureSequence sequence) {
        int delayHours = step.getTotalDelayHours();
        Instant nextTime = Instant.now().plus(delayHours, ChronoUnit.HOURS);

        // TODO: Adjust for send window
        return nextTime;
    }
}
