package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class CompetitorAdIntelligenceResponse {
    private Integer totalAdsTracked;
    private Integer activeAds;
    private Integer competitorsTracked;

    // Competitor breakdown
    private List<CompetitorSummary> competitors;

    // Active ads
    private List<CompetitorAdResponse> activeCompetitorAds;

    // Trends
    private List<TrendingTheme> trendingThemes;

    // Insights
    private List<String> insights;

    @Data
    @Builder
    public static class CompetitorSummary {
        private String competitorId;
        private String competitorName;
        private String competitorDomain;
        private Integer activeAdCount;
        private BigDecimal estimatedDailySpend;
        private List<String> activePlatforms;
        private String topTheme;
    }

    @Data
    @Builder
    public static class TrendingTheme {
        private String theme;
        private Integer usageCount;
        private Double percentage;
    }
}
