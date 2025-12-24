package com.growlyt.module.onboarding.dto;

import com.growlyt.module.onboarding.entity.OnboardingStepType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for updating onboarding progress.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProgressRequest {

    public enum Action {
        COMPLETE_STEP,
        SKIP_STEP,
        GO_TO_STEP
    }

    @NotNull(message = "Action is required")
    private Action action;

    @NotNull(message = "Step is required")
    private OnboardingStepType step;

    private Map<String, Object> stepData;
}
