package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CrawlJobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for competitor crawl jobs.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrawlJobResponse {

    private UUID id;
    private UUID competitorId;
    private String competitorName;
    private String competitorDomain;
    private CrawlJobStatus status;

    // Progress metrics
    private int urlsDiscovered;
    private int urlsCrawled;
    private int urlsFailed;
    private int contentItemsCreated;

    // Progress percentage
    private double progressPercentage;

    // Robots.txt info
    private RobotsInfo robotsInfo;

    // Options used
    private Map<String, Object> options;

    // Errors encountered
    private List<String> errors;

    // Timestamps
    private Instant startedAt;
    private Instant completedAt;
    private Instant createdAt;

    // Duration in seconds
    private Long durationSeconds;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RobotsInfo {
        private boolean robotsTxtFound;
        private int sitemapCount;
        private int disallowedPaths;
        private Integer crawlDelayMs;
        private List<String> sitemapUrls;
    }
}
