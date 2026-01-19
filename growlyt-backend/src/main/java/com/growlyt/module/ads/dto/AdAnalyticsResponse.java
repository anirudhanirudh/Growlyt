package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AdAnalyticsResponse {
    // Overview
    private BigDecimal totalSpend;
    private Long totalImpressions;
    private Long totalClicks;
    private BigDecimal totalConversions;
    private BigDecimal totalRevenue;
    private BigDecimal avgCtr;
    private BigDecimal avgCpc;
    private BigDecimal avgCpa;
    private BigDecimal avgRoas;

    // Changes
    private BigDecimal spendChange;
    private BigDecimal impressionsChange;
    private BigDecimal clicksChange;
    private BigDecimal conversionsChange;
    private BigDecimal revenueChange;

    // Platform breakdown
    private List<PlatformMetrics> byPlatform;

    // Timeline
    private List<DailyMetrics> timeline;

    // Top performers
    private List<TopPerformer> topCampaigns;
    private List<TopPerformer> topAds;

    // AI Insights
    private List<AiInsight> insights;

    @Data
    @Builder
    public static class PlatformMetrics {
        private String platform;
        private String platformDisplayName;
        private BigDecimal spend;
        private Long impressions;
        private Long clicks;
        private BigDecimal conversions;
        private BigDecimal revenue;
        private BigDecimal ctr;
        private BigDecimal cpc;
        private BigDecimal roas;
        private Integer campaignCount;
        private Double shareOfSpend;
    }

    @Data
    @Builder
    public static class DailyMetrics {
        private LocalDate date;
        private BigDecimal spend;
        private Long impressions;
        private Long clicks;
        private BigDecimal conversions;
        private BigDecimal revenue;
        private BigDecimal ctr;
        private BigDecimal cpc;
    }

    @Data
    @Builder
    public static class TopPerformer {
        private String id;
        private String name;
        private String platform;
        private BigDecimal spend;
        private Long clicks;
        private BigDecimal conversions;
        private BigDecimal roas;
        private String thumbnailUrl;
    }

    @Data
    @Builder
    public static class AiInsight {
        private String type;
        private String severity;
        private String title;
        private String description;
        private String recommendation;
        private Map<String, Object> data;
    }
}
