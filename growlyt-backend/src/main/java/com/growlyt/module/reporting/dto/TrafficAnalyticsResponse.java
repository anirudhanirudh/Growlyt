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

/**
 * Response DTO for traffic analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Traffic analytics response")
public class TrafficAnalyticsResponse {

    // Overview metrics
    @Schema(description = "Total visitors")
    private Long totalVisitors;

    @Schema(description = "Unique visitors")
    private Long uniqueVisitors;

    @Schema(description = "Page views")
    private Long pageViews;

    @Schema(description = "Average session duration (seconds)")
    private Integer avgSessionDuration;

    @Schema(description = "Bounce rate")
    private BigDecimal bounceRate;

    @Schema(description = "Pages per session")
    private BigDecimal pagesPerSession;

    // Changes
    @Schema(description = "Visitor change from previous period")
    private BigDecimal visitorChange;

    @Schema(description = "Visitor change percentage")
    private BigDecimal visitorChangePercent;

    @Schema(description = "Page view change from previous period")
    private BigDecimal pageViewChange;

    // Breakdowns
    @Schema(description = "Traffic by source")
    private List<SourceBreakdown> bySource;

    @Schema(description = "Traffic by geography")
    private List<GeoBreakdown> byGeography;

    @Schema(description = "Traffic by device")
    private List<DeviceBreakdown> byDevice;

    @Schema(description = "Top pages")
    private List<TopPage> topPages;

    @Schema(description = "Traffic timeline")
    private List<TrafficTimePoint> timeline;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SourceBreakdown {
        private String source;
        private Long visitors;
        private BigDecimal percentage;
        private BigDecimal bounceRate;
        private Integer avgDuration;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeoBreakdown {
        private String country;
        private String countryCode;
        private Long visitors;
        private BigDecimal percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceBreakdown {
        private String device;
        private Long visitors;
        private BigDecimal percentage;
        private BigDecimal bounceRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopPage {
        private String url;
        private String title;
        private Long pageViews;
        private Long uniqueVisitors;
        private BigDecimal bounceRate;
        private Integer avgTimeOnPage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrafficTimePoint {
        private LocalDate date;
        private Long visitors;
        private Long pageViews;
        private BigDecimal bounceRate;
    }
}
