package com.growlyt.module.competitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for topic clusters.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicClusterResponse {

    private UUID id;
    private UUID competitorId;
    private String competitorName;
    private int clusterIndex;
    private String label;

    // Cluster metrics
    private List<String> topKeywords;
    private int contentCount;
    private int totalEstimatedTraffic;
    private int avgWordCount;
    private int avgInternalLinks;

    // Classification
    private boolean isPillarTopic;
    private int depthScore;

    // Related content
    private List<ClusterContentItem> topContent;

    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClusterContentItem {
        private UUID contentId;
        private String title;
        private String url;
        private int wordCount;
        private int internalLinkCount;
    }
}
