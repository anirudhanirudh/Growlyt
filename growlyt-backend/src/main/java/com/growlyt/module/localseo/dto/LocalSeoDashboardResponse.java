package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Local SEO Dashboard overview response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Local SEO dashboard overview")
public class LocalSeoDashboardResponse {

    @Schema(description = "Overview metrics")
    private Overview overview;

    @Schema(description = "GBP profile summary")
    private GbpProfileSummary gbpProfile;

    @Schema(description = "Reviews summary")
    private ReviewsSummary reviewsSummary;

    @Schema(description = "Citations summary")
    private CitationsSummary citationsSummary;

    @Schema(description = "Local content summary")
    private LocalContentSummary localContent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Overview {
        private Integer gbpOptimizationScore;
        private BigDecimal averageRating;
        private Long totalReviews;
        private Long reviewsThisMonth;
        private Integer citationScore;
        private LocalRankings localRankings;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocalRankings {
        private Integer top3;
        private Integer top10;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GbpProfileSummary {
        private UUID id;
        private String businessName;
        private String verificationStatus;
        private Instant lastSynced;
        private Integer optimizationScore;
        private List<String> issues;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewsSummary {
        private BigDecimal averageRating;
        private Long totalReviews;
        private Map<String, PlatformStats> byPlatform;
        private List<RecentReview> recentReviews;
        private Long pendingResponses;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformStats {
        private Long count;
        private BigDecimal avgRating;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentReview {
        private UUID id;
        private String platform;
        private Integer rating;
        private String excerpt;
        private Instant date;
        private String reviewerName;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CitationsSummary {
        private Integer napScore;
        private Long totalCitations;
        private Long consistentCitations;
        private Long issuesCitations;
        private Long recentSubmissions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocalContentSummary {
        private Long locationPages;
        private Long publishedPages;
        private Long avgLocalTraffic;
    }
}
