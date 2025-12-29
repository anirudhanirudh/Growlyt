package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Unified dashboard response with all analytics metrics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Unified analytics dashboard response")
public class DashboardResponse {

    @Schema(description = "Overall health score (0-100)")
    private Integer healthScore;

    @Schema(description = "Health score change from previous period")
    private Integer healthScoreChange;

    @Schema(description = "Health score trend direction: up, down, stable")
    private String healthScoreTrend;

    @Schema(description = "Traffic summary metrics")
    private TrafficSummary trafficSummary;

    @Schema(description = "SEO summary metrics")
    private SeoSummary seoSummary;

    @Schema(description = "Content summary metrics")
    private ContentSummary contentSummary;

    @Schema(description = "Lead summary metrics")
    private LeadSummary leadSummary;

    @Schema(description = "Goal summary")
    private GoalSummary goalSummary;

    @Schema(description = "Traffic by source breakdown")
    private List<TrafficSourceData> trafficBySource;

    @Schema(description = "Top performing content")
    private List<TopContentItem> topContent;

    @Schema(description = "AI-generated insights")
    private List<InsightItem> insights;

    @Schema(description = "Metrics over time for sparklines")
    private List<TimeSeriesPoint> timeSeriesData;

    @Schema(description = "Period start date")
    private LocalDate periodStart;

    @Schema(description = "Period end date")
    private LocalDate periodEnd;

    @Schema(description = "Cache information")
    private CacheInfo cacheInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrafficSummary {
        private Long totalVisitors;
        private Long uniqueVisitors;
        private Long pageViews;
        private BigDecimal bounceRate;
        private Integer avgSessionDuration;
        private BigDecimal visitorChange;
        private String visitorTrend;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoSummary {
        private Integer healthScore;
        private Integer totalKeywords;
        private Integer top3Keywords;
        private Integer top10Keywords;
        private BigDecimal avgPosition;
        private Long impressions;
        private Long clicks;
        private BigDecimal ctr;
        private BigDecimal positionChange;
        private String positionTrend;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentSummary {
        private Integer totalArticles;
        private Integer publishedThisPeriod;
        private BigDecimal avgContentScore;
        private Long totalViews;
        private Integer leadsFromContent;
        private BigDecimal revenueFromContent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadSummary {
        private Long totalLeads;
        private Long newLeadsThisPeriod;
        private BigDecimal conversionRate;
        private BigDecimal conversionRateChange;
        private Long hotLeads;
        private Long warmLeads;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GoalSummary {
        private Integer activeGoals;
        private Integer onTrackGoals;
        private Integer atRiskGoals;
        private Integer achievedGoals;
        private BigDecimal overallProgress;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrafficSourceData {
        private String source;
        private Long visitors;
        private BigDecimal percentage;
        private BigDecimal change;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopContentItem {
        private UUID id;
        private String title;
        private String url;
        private Long pageViews;
        private Integer leadsGenerated;
        private BigDecimal revenue;
        private BigDecimal engagementRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InsightItem {
        private UUID id;
        private String type;
        private String category;
        private String title;
        private String description;
        private String actionText;
        private String actionUrl;
        private Integer priority;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesPoint {
        private LocalDate date;
        private Long visitors;
        private Long pageViews;
        private Long leads;
        private Integer healthScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CacheInfo {
        private Boolean fromCache;
        private Instant cachedAt;
        private Instant expiresAt;
    }
}
