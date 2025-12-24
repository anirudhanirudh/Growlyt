package com.growlyt.module.onboarding.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for ROI Projection.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoiProjectionResponse {

    private UUID id;
    private UUID organizationId;
    private UUID businessProfileId;

    // Current State
    private CurrentStateDto currentState;

    // Industry Benchmarks
    private BenchmarkDto industryBenchmarks;

    // Projections
    private ProjectionDto month3;
    private ProjectionDto month6;
    private ProjectionDto month12;

    // Cost Comparison
    private CostComparisonDto costComparison;

    // ROI Metrics
    private RoiMetricsDto roiMetrics;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentStateDto {
        private BigDecimal currentMonthlySpend;
        private Integer currentMonthlyTraffic;
        private Integer currentMonthlyLeads;
        private BigDecimal currentConversionRate;
        private BigDecimal averageCustomerValue;
        private BigDecimal customerLifetimeValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BenchmarkDto {
        private String industryName;
        private Integer avgMonthlyTraffic;
        private BigDecimal avgConversionRate;
        private Integer avgMonthlyLeads;
        private BigDecimal avgCustomerValue;
        private BigDecimal avgTrafficGrowth;
        private BigDecimal avgLeadGrowth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectionDto {
        private Integer projectedTraffic;
        private Integer projectedLeads;
        private Integer projectedCustomers;
        private BigDecimal projectedRevenue;
        private BigDecimal trafficGrowthPercent;
        private BigDecimal leadGrowthPercent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CostComparisonDto {
        private AgencyCostDto webAgency;
        private AgencyCostDto seoAgency;
        private AgencyCostDto contentWriters;
        private AgencyCostDto coordinator;
        private BigDecimal totalAgencyCostLow;
        private BigDecimal totalAgencyCostHigh;
        private BigDecimal growlytMonthlyCost;
        private BigDecimal monthlySavingsLow;
        private BigDecimal monthlySavingsHigh;
        private BigDecimal annualSavingsLow;
        private BigDecimal annualSavingsHigh;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgencyCostDto {
        private BigDecimal low;
        private BigDecimal high;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoiMetricsDto {
        private BigDecimal estimatedRoiPercent;
        private String formattedRoi;
        private Integer paybackPeriodMonths;
        private Integer breakEvenMonth;
        private BigDecimal year1Value;
        private BigDecimal year1Cost;
        private BigDecimal netGain;
        private boolean positiveRoi;
    }
}
