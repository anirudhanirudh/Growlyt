package com.growlyt.module.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for AI profile generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateProfileRequest {

    public enum InputType {
        DESCRIPTION,
        URL,
        DOCUMENT
    }

    @NotNull(message = "Input type is required")
    private InputType inputType;

    @NotBlank(message = "Input is required")
    private String input;

    @Builder.Default
    private boolean generatePersonas = true;

    @Builder.Default
    private int personaCount = 5;

    @Builder.Default
    private boolean generateCompetitors = true;

    @Builder.Default
    private int competitorCount = 5;

    @Builder.Default
    private boolean generateBrandVoice = true;
}
