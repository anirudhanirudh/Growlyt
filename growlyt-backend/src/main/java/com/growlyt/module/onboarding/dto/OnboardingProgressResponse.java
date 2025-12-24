package com.growlyt.module.onboarding.dto;

import com.growlyt.module.onboarding.entity.OnboardingStepType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for Onboarding Progress.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnboardingProgressResponse {

    private UUID id;
    private UUID organizationId;

    // Steps
    private OnboardingStepType currentStep;
    private int currentStepNumber;
    private int totalSteps;
    private int completionPercentage;

    private List<StepStatusDto> steps;
    private List<OnboardingStepType> completedSteps;
    private List<OnboardingStepType> skippedSteps;
    private List<OnboardingStepType> remainingSteps;

    // Data
    private Map<String, Object> stepData;

    // Status
    private boolean completed;
    private Instant completedAt;
    private Instant lastActiveAt;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepStatusDto {
        private OnboardingStepType step;
        private int stepNumber;
        private String name;
        private String description;
        private String status; // completed, current, skipped, pending
        private boolean optional;
        private boolean canNavigate;
    }
}
