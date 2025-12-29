package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.ActionType;
import com.growlyt.module.reporting.entity.OutcomeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for transparency log entries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Transparency log entry response")
public class TransparencyLogResponse {

    @Schema(description = "Log entry ID")
    private UUID id;

    @Schema(description = "Action type")
    private ActionType actionType;

    @Schema(description = "Action title")
    private String actionTitle;

    @Schema(description = "Action description")
    private String actionDescription;

    @Schema(description = "Reasoning behind the action")
    private String reasoning;

    @Schema(description = "Expected outcome")
    private String expectedOutcome;

    @Schema(description = "Actual outcome")
    private String actualOutcome;

    @Schema(description = "Outcome status")
    private OutcomeStatus outcomeStatus;

    @Schema(description = "Outcome measured at")
    private Instant outcomeMeasuredAt;

    @Schema(description = "Related entity type")
    private String relatedEntityType;

    @Schema(description = "Related entity ID")
    private UUID relatedEntityId;

    @Schema(description = "Related entity name/title")
    private String relatedEntityName;

    @Schema(description = "Supporting data points")
    private Map<String, Object> dataPoints;

    @Schema(description = "Action performed at")
    private Instant performedAt;

    @Schema(description = "Created by (system or user)")
    private String createdBy;
}
