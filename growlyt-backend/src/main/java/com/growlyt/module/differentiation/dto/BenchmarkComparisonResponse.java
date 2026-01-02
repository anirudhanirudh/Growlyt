package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for benchmark comparison.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BenchmarkComparisonResponse {

    private UUID organizationId;
    private String organizationName;
    private UUID industryId;
    private String industryName;

    private List<MetricComparison> metrics;
    private List<Recommendation> recommendations;
    private List<ContentTypePerformance> contentTypePerformance;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricComparison {
        private String metricName;
        private String metricLabel;
        private BigDecimal yourValue;
        private BigDecimal industryAverage;
        private BigDecimal percentile;
        private String trend;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recommendation {
        private String type;
        private String title;
        private String description;
        private Integer priority;
        private String expectedImpact;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentTypePerformance {
        private String contentType;
        private BigDecimal yourPerformance;
        private BigDecimal industryAverage;
        private Integer articleCount;
    }
}
