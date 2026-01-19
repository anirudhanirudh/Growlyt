package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.GapCategory;
import com.growlyt.module.competitor.entity.RoadmapStatus;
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
 * Response DTO for SEO roadmaps.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoRoadmapResponse {

    private UUID id;
    private UUID organizationId;

    // Overview
    private String title;
    private String executiveSummary;
    private RoadmapStatus status;

    // Roadmap items by category
    private List<RoadmapItemResponse> quickWins;
    private List<RoadmapItemResponse> midTermItems;
    private List<RoadmapItemResponse> longTermItems;

    // Summary counts
    private int totalGapsIdentified;
    private int quickWinsCount;
    private int midTermCount;
    private int longTermCount;

    // Progress
    private int completedItems;
    private BigDecimal completionPercentage;

    // Impact estimates
    private int totalEstimatedTrafficGain;

    // Statistics by category
    private Map<GapCategory, Long> gapsByCategory;

    // Approval
    private String approvedByName;
    private Instant approvedAt;

    // Timestamps
    private Instant generatedAt;
    private Instant activatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoadmapItemResponse {
        private UUID gapId;
        private GapCategory category;
        private String title;
        private String description;
        private int priorityScore;
        private int effortScore;
        private int estimatedTrafficGain;
        private int estimatedTimeWeeks;
        private List<String> actionItems;
        private String status;
    }
}
