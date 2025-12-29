package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for revenue overview and analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Revenue overview response")
public class RevenueOverviewResponse {

    @Schema(description = "Total revenue in period")
    private BigDecimal totalRevenue;

    @Schema(description = "Revenue change from previous period")
    private BigDecimal revenueChange;

    @Schema(description = "Change percentage")
    private BigDecimal changePercentage;

    @Schema(description = "Number of deals closed")
    private Long dealsCount;

    @Schema(description = "Average deal value")
    private BigDecimal avgDealValue;

    @Schema(description = "Revenue by content (top performers)")
    private List<ContentRevenueItem> topContentByRevenue;

    @Schema(description = "Revenue by content type breakdown")
    private List<ContentTypeRevenue> revenueByContentType;

    @Schema(description = "Revenue timeline")
    private List<RevenueTimePoint> revenueTimeline;

    @Schema(description = "Common conversion journeys")
    private List<ConversionJourney> commonJourneys;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentRevenueItem {
        private UUID articleId;
        private String title;
        private String url;
        private String contentType;
        private BigDecimal revenue;
        private Integer conversions;
        private BigDecimal roi;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentTypeRevenue {
        private String contentType;
        private BigDecimal revenue;
        private BigDecimal percentage;
        private Integer conversions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenueTimePoint {
        private LocalDate date;
        private BigDecimal revenue;
        private Integer deals;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConversionJourney {
        private List<String> touchpointSequence;
        private Integer occurrences;
        private BigDecimal avgDealValue;
        private Integer avgDaysToClose;
    }
}
