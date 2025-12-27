package com.growlyt.module.competitor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating overtake plan progress.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Overtake plan progress update request")
public class OvertakePlanProgressRequest {

    @Min(value = 0, message = "Progress must be at least 0")
    @Max(value = 100, message = "Progress must be at most 100")
    @Schema(description = "Progress percentage (0-100)", example = "25")
    private Integer progressPercentage;

    @Schema(description = "Complete current milestone", example = "false")
    @Builder.Default
    private Boolean completeMilestone = false;

    @Schema(description = "Notes about the progress update")
    private String notes;
}
