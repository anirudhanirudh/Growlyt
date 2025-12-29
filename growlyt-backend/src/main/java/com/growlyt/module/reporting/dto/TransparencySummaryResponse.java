package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for transparency log summary statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Transparency log summary")
public class TransparencySummaryResponse {

    @Schema(description = "Total actions in period")
    private Long totalActions;

    @Schema(description = "Count of successful outcomes")
    private Long successfulOutcomes;

    @Schema(description = "Count of partial outcomes")
    private Long partialOutcomes;

    @Schema(description = "Count of failed outcomes")
    private Long failedOutcomes;

    @Schema(description = "Count of pending outcomes")
    private Long pendingOutcomes;

    @Schema(description = "Success rate percentage")
    private Double successRate;

    @Schema(description = "Actions by type")
    private Map<String, Long> actionsByType;

    @Schema(description = "Actions by outcome status")
    private Map<String, Long> actionsByStatus;

    @Schema(description = "Recent highlights")
    private List<TransparencyLogResponse> recentHighlights;
}
