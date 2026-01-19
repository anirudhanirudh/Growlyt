package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.GapCategory;
import com.growlyt.module.competitor.entity.GapStatus;
import com.growlyt.module.competitor.entity.RoadmapCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for comparison gaps.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonGapResponse {

    private UUID id;
    private UUID organizationId;

    // Classification
    private GapCategory category;
    private String gapType;
    private RoadmapCategory roadmapCategory;
    private GapStatus status;

    // Description
    private String title;
    private String description;

    // Scoring
    private int opportunityScore;
    private int effortScore;
    private int priorityScore;

    // Estimates
    private int estimatedTrafficGain;
    private int estimatedTimeWeeks;

    // Related competitors
    private List<UUID> competitorIds;
    private List<String> competitorNames;

    // Proxy metrics used for scoring
    private Map<String, Object> proxyMetrics;

    // Associated recommendation
    private RecommendationSummary recommendation;

    private Instant identifiedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendationSummary {
        private UUID id;
        private String title;
        private List<String> actionItems;
    }
}
