package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class VideoAnalyticsResponse {
    private OverviewMetrics overview;
    private List<PlatformMetrics> byPlatform;
    private List<DailyMetrics> timeline;
    private List<TopVideo> topPerformers;

    @Data
    @Builder
    public static class OverviewMetrics {
        private Long totalViews;
        private Long totalWatchTimeSeconds;
        private Double totalWatchTimeHours;
        private Long totalLikes;
        private Long totalComments;
        private Long totalShares;
        private Integer totalSubscribersGained;
        private Long totalImpressions;
        private Double avgEngagementRate;
        private Integer totalVideos;

        private Double viewsChange;
        private Double watchTimeChange;
        private Double engagementChange;
    }

    @Data
    @Builder
    public static class PlatformMetrics {
        private String platform;
        private Long views;
        private Long likes;
        private Long comments;
        private Long watchTimeSeconds;
        private Double watchTimeHours;
        private Integer videoCount;
        private Double percentage;
    }

    @Data
    @Builder
    public static class DailyMetrics {
        private LocalDate date;
        private Long views;
        private Long watchTimeSeconds;
        private Integer likes;
        private Integer comments;
    }

    @Data
    @Builder
    public static class TopVideo {
        private String id;
        private String title;
        private String thumbnailUrl;
        private String platform;
        private String platformUrl;
        private Integer viewCount;
        private Double watchTimeHours;
        private Integer engagementCount;
        private BigDecimal avgViewPercentage;
    }
}
