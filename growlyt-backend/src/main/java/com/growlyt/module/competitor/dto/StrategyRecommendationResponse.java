package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.*;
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
 * Response DTO for strategy recommendation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Strategy recommendation response")
public class StrategyRecommendationResponse {

    @Schema(description = "Recommendation ID")
    private UUID id;

    @Schema(description = "Recommendation type")
    private RecommendationType recommendationType;

    @Schema(description = "Title")
    private String title;

    @Schema(description = "Detailed description")
    private String description;

    @Schema(description = "Reasoning behind the recommendation")
    private String reasoning;

    @Schema(description = "Expected impact level")
    private ImpactLevel expectedImpact;

    @Schema(description = "Effort level required")
    private ImpactLevel effortLevel;

    @Schema(description = "Priority score (0-100)")
    private Integer priority;

    @Schema(description = "Estimated traffic gain")
    private Integer estimatedTrafficGain;

    @Schema(description = "Estimated time in weeks")
    private Integer estimatedTimeWeeks;

    @Schema(description = "Action items to implement")
    private List<String> actionItems;

    @Schema(description = "Related keywords")
    private List<String> relatedKeywords;

    @Schema(description = "Related content gap IDs")
    private List<UUID> relatedContentGapIds;

    @Schema(description = "Current status")
    private RecommendationStatus status;

    @Schema(description = "Related competitor ID")
    private UUID competitorId;

    @Schema(description = "Related competitor name")
    private String competitorName;

    @Schema(description = "Impact/effort ratio label")
    private String impactEffortRatio;

    @Schema(description = "When recommendation was generated")
    private Instant generatedAt;

    @Schema(description = "When recommendation expires")
    private Instant expiresAt;

    @Schema(description = "When action was taken")
    private Instant actionedAt;

    @Schema(description = "When dismissed")
    private Instant dismissedAt;

    @Schema(description = "Dismiss reason")
    private String dismissedReason;

    /**
     * Create from entity.
     */
    public static StrategyRecommendationResponse fromEntity(StrategyRecommendation rec) {
        StrategyRecommendationResponseBuilder builder = StrategyRecommendationResponse.builder()
                .id(rec.getId())
                .recommendationType(rec.getRecommendationType())
                .title(rec.getTitle())
                .description(rec.getDescription())
                .reasoning(rec.getReasoning())
                .expectedImpact(rec.getExpectedImpact())
                .effortLevel(rec.getEffortLevel())
                .priority(rec.getPriority())
                .estimatedTrafficGain(rec.getEstimatedTrafficGain())
                .estimatedTimeWeeks(rec.getEstimatedTimeWeeks())
                .actionItems(rec.getActionItems())
                .relatedKeywords(rec.getRelatedKeywords())
                .relatedContentGapIds(rec.getRelatedContentGapIds())
                .status(rec.getStatus())
                .impactEffortRatio(rec.getImpactEffortRatio())
                .generatedAt(rec.getGeneratedAt())
                .expiresAt(rec.getExpiresAt())
                .actionedAt(rec.getActionedAt())
                .dismissedAt(rec.getDismissedAt())
                .dismissedReason(rec.getDismissedReason());

        if (rec.getCompetitor() != null) {
            builder.competitorId(rec.getCompetitor().getId())
                   .competitorName(rec.getCompetitor().getName());
        }

        return builder.build();
    }
}
