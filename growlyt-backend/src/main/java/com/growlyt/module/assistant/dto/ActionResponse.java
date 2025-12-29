package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for an action.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Action details")
public class ActionResponse {

    @Schema(description = "Action ID")
    private UUID id;

    @Schema(description = "Action type")
    private String actionType;

    @Schema(description = "Action name")
    private String actionName;

    @Schema(description = "Action description")
    private String actionDescription;

    @Schema(description = "Action parameters")
    private Map<String, Object> parameters;

    @Schema(description = "Risk level (low, medium, high)")
    private String riskLevel;

    @Schema(description = "Whether confirmation is required")
    private Boolean requiresConfirmation;

    @Schema(description = "Action status")
    private String status;

    @Schema(description = "Action result")
    private Map<String, Object> result;

    @Schema(description = "Error message if failed")
    private String errorMessage;

    @Schema(description = "Confirmed timestamp")
    private Instant confirmedAt;

    @Schema(description = "Executed timestamp")
    private Instant executedAt;

    @Schema(description = "Completed timestamp")
    private Instant completedAt;

    @Schema(description = "Execution time in milliseconds")
    private Integer executionTimeMs;

    @Schema(description = "Created timestamp")
    private Instant createdAt;
}
