package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.ContentGap;
import com.growlyt.module.competitor.entity.ContentGapStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for content gap.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Content gap response")
public class ContentGapResponse {

    @Schema(description = "Gap ID")
    private UUID id;

    @Schema(description = "Keyword")
    private String keyword;

    @Schema(description = "Monthly search volume")
    private Integer searchVolume;

    @Schema(description = "Keyword difficulty (0-100)")
    private Integer keywordDifficulty;

    @Schema(description = "Search intent")
    private String searchIntent;

    @Schema(description = "Number of competitors ranking")
    private Integer competitorCount;

    @Schema(description = "Competitors ranking for this keyword")
    private List<Map<String, Object>> competitorsRanking;

    @Schema(description = "Top competitor ID")
    private UUID topCompetitorId;

    @Schema(description = "Top competitor name")
    private String topCompetitorName;

    @Schema(description = "Top competitor position")
    private Integer topCompetitorPosition;

    @Schema(description = "Our current position (null if not ranking)")
    private Integer ourPosition;

    @Schema(description = "Our ranking URL")
    private String ourUrl;

    @Schema(description = "Opportunity score (0-100)")
    private Integer opportunityScore;

    @Schema(description = "Explanation of opportunity")
    private String opportunityReason;

    @Schema(description = "Recommended action")
    private String recommendedAction;

    @Schema(description = "Estimated monthly traffic potential")
    private Integer estimatedTrafficPotential;

    @Schema(description = "Content age factor (multiplier)")
    private BigDecimal contentAgeFactor;

    @Schema(description = "Current status")
    private ContentGapStatus status;

    @Schema(description = "When gap was discovered")
    private Instant discoveredAt;

    @Schema(description = "Last status change")
    private Instant statusChangedAt;

    /**
     * Create from entity.
     */
    public static ContentGapResponse fromEntity(ContentGap gap) {
        ContentGapResponseBuilder builder = ContentGapResponse.builder()
                .id(gap.getId())
                .keyword(gap.getKeyword())
                .searchVolume(gap.getSearchVolume())
                .keywordDifficulty(gap.getKeywordDifficulty())
                .searchIntent(gap.getSearchIntent())
                .competitorCount(gap.getCompetitorCount())
                .competitorsRanking(gap.getCompetitorsRanking())
                .topCompetitorPosition(gap.getTopCompetitorPosition())
                .ourPosition(gap.getOurPosition())
                .ourUrl(gap.getOurUrl())
                .opportunityScore(gap.getOpportunityScore())
                .opportunityReason(gap.getOpportunityReason())
                .recommendedAction(gap.getRecommendedAction())
                .estimatedTrafficPotential(gap.getEstimatedTrafficPotential())
                .contentAgeFactor(gap.getContentAgeFactor())
                .status(gap.getStatus())
                .discoveredAt(gap.getDiscoveredAt())
                .statusChangedAt(gap.getStatusChangedAt());

        if (gap.getTopCompetitor() != null) {
            builder.topCompetitorId(gap.getTopCompetitor().getId())
                   .topCompetitorName(gap.getTopCompetitor().getName());
        }

        return builder.build();
    }
}
