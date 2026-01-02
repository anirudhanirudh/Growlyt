package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for Content ROI dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentRoiDashboardResponse {

    private SummaryStats summary;
    private List<ContentRoiResponse> topPerformers;
    private List<ContentRoiResponse> bottomPerformers;
    private List<RoiTrendPoint> roiTrend;
    private List<AttributionEventResponse> recentEvents;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryStats {
        private BigDecimal totalInvestment;
        private BigDecimal totalRevenue;
        private BigDecimal overallRoi;
        private BigDecimal avgRoiMultiplier;
        private Integer articlesTracked;
        private Integer leadsGenerated;
        private Integer conversions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoiTrendPoint {
        private String period;
        private BigDecimal investment;
        private BigDecimal revenue;
        private BigDecimal roi;
    }
}
