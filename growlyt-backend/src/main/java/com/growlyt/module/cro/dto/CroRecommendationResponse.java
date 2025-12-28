package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.ImpactLevel;
import com.growlyt.module.cro.entity.RecommendationStatus;
import com.growlyt.module.cro.entity.RecommendationType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for CRO recommendations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "CRO recommendation details")
public class CroRecommendationResponse {

    @Schema(description = "Recommendation ID")
    private UUID id;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Page URL")
    private String pageUrl;

    @Schema(description = "Recommendation type")
    private RecommendationType recommendationType;

    @Schema(description = "Title")
    private String title;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Supporting evidence")
    private String evidence;

    @Schema(description = "Suggested changes")
    private List<Map<String, Object>> suggestedChanges;

    @Schema(description = "Expected impact")
    private ImpactLevel expectedImpact;

    @Schema(description = "Effort level")
    private ImpactLevel effortLevel;

    @Schema(description = "Priority score 0-100")
    private Integer priority;

    @Schema(description = "Status")
    private RecommendationStatus status;

    @Schema(description = "Related experiment ID")
    private UUID relatedExperimentId;

    @Schema(description = "Generated timestamp")
    private Instant generatedAt;

    @Schema(description = "Actioned timestamp")
    private Instant actionedAt;

    @Schema(description = "Dismissed reason")
    private String dismissedReason;
}
