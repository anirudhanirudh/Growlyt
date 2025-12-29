package com.growlyt.module.reporting.dto;

import com.growlyt.module.reporting.entity.ActionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for creating a transparency log entry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Transparency log entry creation request")
public class TransparencyLogRequest {

    @NotNull(message = "Action type is required")
    @Schema(description = "Type of action taken")
    private ActionType actionType;

    @NotBlank(message = "Action title is required")
    @Schema(description = "Brief title of the action")
    private String actionTitle;

    @NotBlank(message = "Action description is required")
    @Schema(description = "Detailed description of what was done")
    private String actionDescription;

    @NotBlank(message = "Reasoning is required")
    @Schema(description = "Data-driven explanation of why the action was taken")
    private String reasoning;

    @Schema(description = "Expected outcome from this action")
    private String expectedOutcome;

    @Schema(description = "Type of related entity (article, keyword, page, etc.)")
    private String relatedEntityType;

    @Schema(description = "ID of the related entity")
    private UUID relatedEntityId;

    @Schema(description = "Supporting data points")
    private Map<String, Object> dataPoints;
}
