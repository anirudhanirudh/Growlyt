package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.InsightCategory;
import com.growlyt.module.reporting.entity.InsightType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for AI insight data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "AI insight response")
public class AiInsightResponse {

    @Schema(description = "Insight ID")
    private UUID id;

    @Schema(description = "Insight type")
    private InsightType insightType;

    @Schema(description = "Insight category")
    private InsightCategory insightCategory;

    @Schema(description = "Insight title")
    private String title;

    @Schema(description = "Insight description")
    private String description;

    @Schema(description = "Suggested action text")
    private String actionText;

    @Schema(description = "URL for action")
    private String actionUrl;

    @Schema(description = "Related entity type")
    private String relatedEntityType;

    @Schema(description = "Related entity ID")
    private UUID relatedEntityId;

    @Schema(description = "Priority (1-100)")
    private Integer priority;

    @Schema(description = "Is dismissed")
    private Boolean isDismissed;

    @Schema(description = "Expires at")
    private Instant expiresAt;

    @Schema(description = "Supporting data")
    private Map<String, Object> dataSnapshot;

    @Schema(description = "Created at")
    private Instant createdAt;
}
