package com.growlyt.module.onboarding.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.onboarding.dto.OnboardingProgressResponse;
import com.growlyt.module.onboarding.dto.UpdateProgressRequest;
import com.growlyt.module.onboarding.entity.OnboardingProgress;
import com.growlyt.module.onboarding.entity.OnboardingStepType;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.onboarding.repository.OnboardingProgressRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for onboarding progress tracking.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OnboardingProgressService {

    private final OnboardingProgressRepository progressRepository;
    private final OrganizationRepository organizationRepository;
    private final BusinessProfileRepository profileRepository;

    private static final Map<OnboardingStepType, StepInfo> STEP_INFO = new LinkedHashMap<>();

    static {
        STEP_INFO.put(OnboardingStepType.WELCOME, new StepInfo("Welcome", "Get started with Growlyt", false));
        STEP_INFO.put(OnboardingStepType.BUSINESS_INFO, new StepInfo("Business Information", "Enter your website or describe your business", false));
        STEP_INFO.put(OnboardingStepType.BUSINESS_PROFILE, new StepInfo("Business Profile", "Review and customize your AI-generated profile", false));
        STEP_INFO.put(OnboardingStepType.PERSONAS, new StepInfo("Target Personas", "Define your ideal customers", false));
        STEP_INFO.put(OnboardingStepType.AUDIT, new StepInfo("Marketing Audit", "Analyze your current marketing performance", true));
        STEP_INFO.put(OnboardingStepType.ROI, new StepInfo("ROI Calculator", "See your potential return on investment", false));
        STEP_INFO.put(OnboardingStepType.GOALS, new StepInfo("Goals", "Set your marketing goals", false));
        STEP_INFO.put(OnboardingStepType.COMPLETE, new StepInfo("Complete", "You're all set!", false));
    }

    /**
     * Get or create onboarding progress for an organization.
     */
    @Transactional
    public OnboardingProgressResponse getProgress(UUID organizationId) {
        OnboardingProgress progress = progressRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createProgress(organizationId));

        return toResponse(progress);
    }

    /**
     * Update onboarding progress.
     */
    @Transactional
    public OnboardingProgressResponse updateProgress(UpdateProgressRequest request, UUID organizationId) {
        OnboardingProgress progress = progressRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createProgress(organizationId));

        switch (request.getAction()) {
            case COMPLETE_STEP -> completeStep(progress, request.getStep(), request.getStepData());
            case SKIP_STEP -> skipStep(progress, request.getStep());
            case GO_TO_STEP -> goToStep(progress, request.getStep());
        }

        progress = progressRepository.save(progress);
        log.info("Updated onboarding progress for organization {}: step {} action {}",
                organizationId, request.getStep(), request.getAction());

        return toResponse(progress);
    }

    /**
     * Complete a specific step.
     */
    @Transactional
    public OnboardingProgressResponse completeStep(OnboardingStepType step, UUID organizationId, Map<String, Object> stepData) {
        OnboardingProgress progress = progressRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createProgress(organizationId));

        completeStep(progress, step, stepData);
        progress = progressRepository.save(progress);

        return toResponse(progress);
    }

    /**
     * Skip a step (only optional steps).
     */
    @Transactional
    public OnboardingProgressResponse skipStep(OnboardingStepType step, UUID organizationId) {
        OnboardingProgress progress = progressRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createProgress(organizationId));

        skipStep(progress, step);
        progress = progressRepository.save(progress);

        return toResponse(progress);
    }

    /**
     * Go back to a previous step.
     */
    @Transactional
    public OnboardingProgressResponse goToStep(OnboardingStepType step, UUID organizationId) {
        OnboardingProgress progress = progressRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createProgress(organizationId));

        goToStep(progress, step);
        progress = progressRepository.save(progress);

        return toResponse(progress);
    }

    /**
     * Complete onboarding.
     */
    @Transactional
    public OnboardingProgressResponse completeOnboarding(UUID organizationId) {
        OnboardingProgress progress = progressRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> createProgress(organizationId));

        progress.completeOnboarding();
        progress = progressRepository.save(progress);

        // Update business profile
        profileRepository.findActiveByOrganizationId(organizationId)
                .ifPresent(profile -> {
                    profile.setOnboardingCompleted(true);
                    profileRepository.save(profile);
                });

        log.info("Completed onboarding for organization {}", organizationId);

        return toResponse(progress);
    }

    /**
     * Reset onboarding progress.
     */
    @Transactional
    public void resetProgress(UUID organizationId) {
        progressRepository.deleteByOrganization_Id(organizationId);
        log.info("Reset onboarding progress for organization {}", organizationId);
    }

    /**
     * Check if onboarding is complete.
     */
    @Transactional(readOnly = true)
    public boolean isOnboardingComplete(UUID organizationId) {
        return progressRepository.isCompletedByOrganizationId(organizationId);
    }

    private OnboardingProgress createProgress(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        OnboardingProgress progress = OnboardingProgress.builder()
                .organization(organization)
                .currentStep(OnboardingStepType.WELCOME)
                .stepsCompleted(new OnboardingStepType[0])
                .skippedSteps(new OnboardingStepType[0])
                .stepData(new HashMap<>())
                .build();

        return progressRepository.save(progress);
    }

    private void completeStep(OnboardingProgress progress, OnboardingStepType step, Map<String, Object> stepData) {
        if (progress.isCompleted()) {
            throw new ValidationException("Onboarding is already complete");
        }

        // Save step data if provided
        if (stepData != null && !stepData.isEmpty()) {
            progress.setStepDataValue(step.name(), stepData);
        }

        // Complete the step
        progress.completeStep(step);

        // Check if this completes onboarding
        if (step == OnboardingStepType.COMPLETE || step == OnboardingStepType.GOALS) {
            progress.completeOnboarding();
        }
    }

    private void skipStep(OnboardingProgress progress, OnboardingStepType step) {
        if (progress.isCompleted()) {
            throw new ValidationException("Onboarding is already complete");
        }

        if (!step.isOptional()) {
            throw new ValidationException("This step cannot be skipped");
        }

        progress.skipStep(step);
    }

    private void goToStep(OnboardingProgress progress, OnboardingStepType step) {
        if (progress.isCompleted() && step != OnboardingStepType.COMPLETE) {
            throw new ValidationException("Cannot go back after onboarding is complete");
        }

        progress.goToStep(step);
    }

    private OnboardingProgressResponse toResponse(OnboardingProgress progress) {
        List<OnboardingProgressResponse.StepStatusDto> steps = new ArrayList<>();
        OnboardingStepType currentStep = progress.getCurrentStep();
        Set<OnboardingStepType> completed = new HashSet<>(progress.getCompletedStepsList());
        Set<OnboardingStepType> skipped = progress.getSkippedSteps() != null ?
                new HashSet<>(Arrays.asList(progress.getSkippedSteps())) : new HashSet<>();

        for (OnboardingStepType step : OnboardingStepType.values()) {
            StepInfo info = STEP_INFO.get(step);
            String status;
            boolean canNavigate;

            if (completed.contains(step)) {
                status = "completed";
                canNavigate = true;
            } else if (skipped.contains(step)) {
                status = "skipped";
                canNavigate = true;
            } else if (step == currentStep) {
                status = "current";
                canNavigate = true;
            } else if (step.ordinal() < currentStep.ordinal()) {
                status = "pending";
                canNavigate = true;
            } else {
                status = "pending";
                canNavigate = false;
            }

            steps.add(OnboardingProgressResponse.StepStatusDto.builder()
                    .step(step)
                    .stepNumber(step.getStepNumber())
                    .name(info.name)
                    .description(info.description)
                    .status(status)
                    .optional(info.optional)
                    .canNavigate(canNavigate)
                    .build());
        }

        return OnboardingProgressResponse.builder()
                .id(progress.getId())
                .organizationId(progress.getOrganizationId())
                .currentStep(currentStep)
                .currentStepNumber(currentStep.getStepNumber())
                .totalSteps(OnboardingStepType.getTotalSteps())
                .completionPercentage(progress.getCompletionPercentage())
                .steps(steps)
                .completedSteps(progress.getCompletedStepsList())
                .skippedSteps(progress.getSkippedSteps() != null ?
                        Arrays.asList(progress.getSkippedSteps()) : List.of())
                .remainingSteps(progress.getRemainingSteps())
                .stepData(progress.getStepData())
                .completed(progress.isCompleted())
                .completedAt(progress.getCompletedAt())
                .lastActiveAt(progress.getLastActiveAt())
                .createdAt(progress.getCreatedAt())
                .updatedAt(progress.getUpdatedAt())
                .build();
    }

    private record StepInfo(String name, String description, boolean optional) {}
}
