package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class AdsDashboardResponse {
    // Overview metrics
    private BigDecimal totalSpend;
    private BigDecimal totalSpendChange;
    private Long totalImpressions;
    private Long totalImpressionsChange;
    private Long totalClicks;
    private Long totalClicksChange;
    private BigDecimal totalConversions;
    private BigDecimal totalConversionsChange;
    private BigDecimal totalRevenue;
    private BigDecimal totalRevenueChange;
    private BigDecimal roas;
    private BigDecimal roasChange;

    // Campaign stats
    private Integer activeCampaigns;
    private Integer pausedCampaigns;
    private Integer draftCampaigns;
    private Integer totalCampaigns;

    // Platform breakdown
    private List<PlatformSummary> platformBreakdown;

    // Spend timeline
    private List<SpendDataPoint> spendTimeline;

    // Top campaigns
    private List<CampaignSummary> topCampaigns;

    // Recent activity
    private List<ActivityItem> recentActivity;

    // AI Recommendations
    private List<AiRecommendation> recommendations;

    @Data
    @Builder
    public static class PlatformSummary {
        private String platform;
        private String platformDisplayName;
        private BigDecimal spend;
        private Long impressions;
        private Long clicks;
        private BigDecimal conversions;
        private BigDecimal roas;
        private Integer campaignCount;
        private Boolean isConnected;
    }

    @Data
    @Builder
    public static class SpendDataPoint {
        private LocalDate date;
        private BigDecimal spend;
        private BigDecimal conversions;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    public static class CampaignSummary {
        private String id;
        private String name;
        private String platform;
        private String status;
        private BigDecimal spend;
        private BigDecimal conversions;
        private BigDecimal roas;
    }

    @Data
    @Builder
    public static class ActivityItem {
        private String type;
        private String title;
        private String description;
        private String timestamp;
        private String icon;
    }

    @Data
    @Builder
    public static class AiRecommendation {
        private String type;
        private String severity;
        private String title;
        private String description;
        private String action;
        private String actionUrl;
    }
}
