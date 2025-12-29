package com.growlyt.module.reporting.dto;

import com.growlyt.module.reporting.entity.OutcomeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating transparency log outcome.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update transparency log outcome request")
public class UpdateOutcomeRequest {

    @NotNull(message = "Outcome status is required")
    @Schema(description = "Outcome status")
    private OutcomeStatus outcomeStatus;

    @Schema(description = "Actual outcome description")
    private String actualOutcome;
}
