package com.growlyt.module.competitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for comprehensive content analysis results.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentAnalysisResponse {

    private UUID competitorId;
    private String competitorName;
    private boolean success;
    private String error;

    // Clustering results
    private int topicClusters;
    private int pillarTopics;

    // Link analysis results
    private int hubPages;
    private int orphanPages;
    private double avgInternalLinks;

    // Freshness results
    private double postsPerWeek;
    private String velocityTrend;
    private int consistencyScore;

    // Schema usage
    private SchemaUsageInfo schemaUsage;

    // Content distribution
    private Map<String, Integer> formatDistribution;
    private Map<String, Integer> intentDistribution;

    private Instant analyzedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SchemaUsageInfo {
        private int totalPages;
        private int pagesWithSchema;
        private double schemaUsageRate;
        private List<String> topSchemas;
        private boolean hasFaqSchema;
        private boolean hasHowToSchema;
        private boolean hasArticleSchema;
        private boolean hasBreadcrumbSchema;
        private boolean hasProductSchema;
    }
}
