package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for sales funnel analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunnelAnalyticsResponse {
    private List<FunnelStage> funnel;
    private List<DropOffAnalysis> dropOffAnalysis;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FunnelStage {
        private String stage;
        private Integer count;
        private BigDecimal percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DropOffAnalysis {
        private String from;
        private String to;
        private BigDecimal dropOff;
        private String suggestion;
    }
}
