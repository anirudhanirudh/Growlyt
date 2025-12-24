package com.growlyt.module.onboarding.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for AI persona generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneratePersonasRequest {

    @Min(value = 1, message = "At least 1 persona must be requested")
    @Max(value = 10, message = "Maximum 10 personas can be generated at once")
    @Builder.Default
    private int count = 3;

    @Builder.Default
    private boolean replaceExisting = false;
}
