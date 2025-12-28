package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Review analytics response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Review analytics and trends")
public class ReviewAnalyticsResponse {

    @Schema(description = "Overview metrics")
    private Overview overview;

    @Schema(description = "Rating distribution")
    private Map<Integer, Long> ratingDistribution;

    @Schema(description = "Stats by platform")
    private List<PlatformStats> byPlatform;

    @Schema(description = "Sentiment trend over time")
    private List<SentimentTrend> sentimentTrend;

    @Schema(description = "Top extracted keywords")
    private List<KeywordStats> topKeywords;

    @Schema(description = "Competitor comparison")
    private CompetitorComparison competitorComparison;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Overview {
        private BigDecimal averageRating;
        private Long totalReviews;
        private Long reviewsThisMonth;
        private String ratingTrend;
        private BigDecimal responseRate;
        private String avgResponseTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformStats {
        private String platform;
        private Long count;
        private BigDecimal averageRating;
        private String trend;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SentimentTrend {
        private String month;
        private Long positive;
        private Long neutral;
        private Long negative;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordStats {
        private String keyword;
        private Long count;
        private String sentiment;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompetitorComparison {
        private BigDecimal yourRating;
        private BigDecimal localAverage;
        private BigDecimal industryAverage;
    }
}
