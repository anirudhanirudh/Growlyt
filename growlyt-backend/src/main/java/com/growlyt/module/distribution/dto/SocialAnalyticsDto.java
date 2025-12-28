package com.growlyt.module.distribution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for Social Analytics operations.
 */
public class SocialAnalyticsDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Post analytics response")
    public static class PostAnalytics {
        private UUID postId;
        private String platform;
        private String content;
        private int impressions;
        private int reach;
        private int engagements;
        private int likes;
        private int comments;
        private int shares;
        private int clicks;
        private BigDecimal engagementRate;
        private List<DailyMetric> timeline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Daily metric data point")
    public static class DailyMetric {
        private LocalDate date;
        private int impressions;
        private int engagements;
        private int clicks;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Social analytics overview")
    public static class Overview {
        private long totalImpressions;
        private long totalReach;
        private long totalEngagements;
        private long totalClicks;
        private BigDecimal avgEngagementRate;
        private int postsPublished;
        private ChangeMetric impressionsChange;
        private ChangeMetric engagementsChange;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Change metric with trend")
    public static class ChangeMetric {
        private long current;
        private long previous;
        private double changePercent;
        private String trend; // up, down, stable
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Platform breakdown")
    public static class PlatformBreakdown {
        private String platform;
        private String platformIcon;
        private long impressions;
        private long engagements;
        private BigDecimal engagementRate;
        private int postCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Top performing post")
    public static class TopPost {
        private UUID postId;
        private String platform;
        private String content;
        private String platformUrl;
        private int impressions;
        private int engagements;
        private BigDecimal engagementRate;
        private LocalDate publishedDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Analytics dashboard response")
    public static class DashboardResponse {
        private Overview overview;
        private List<PlatformBreakdown> byPlatform;
        private List<DailyMetric> timeline;
        private List<TopPost> topPosts;
        private Map<String, Object> insights;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Engagement timeline response")
    public static class TimelineResponse {
        private List<DailyMetric> data;
        private LocalDate startDate;
        private LocalDate endDate;
        private String granularity; // daily, weekly, monthly
    }
}
