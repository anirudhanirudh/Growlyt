package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for sales dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesDashboardResponse {
    private OverviewMetrics overview;
    private TodayMetrics today;
    private ActiveNow activeNow;
    private List<FunnelStage> funnel;
    private List<HotLead> hotLeads;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverviewMetrics {
        private MetricWithChange leads;
        private MetricWithChange calls;
        private MetricWithChange meetings;
        private MetricWithChange pipeline;
        private MetricWithChange revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetricWithChange {
        private String value;
        private String displayValue;
        private BigDecimal changePercent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TodayMetrics {
        private Integer calls;
        private Integer meetings;
        private BigDecimal answerRate;
        private BigDecimal conversion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveNow {
        private Integer callsLive;
        private Integer emailsSending;
        private Integer meetingsToday;
    }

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
    public static class HotLead {
        private UUID id;
        private String name;
        private String company;
        private Integer score;
        private String bestTime;
        private boolean callNow;
    }
}
