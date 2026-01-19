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

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadMetrics {
        private long total;
        private long qualified;
        private long converted;
        private BigDecimal conversionRate;
        private long hotLeads;
        private java.util.Map<String, Long> byStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CallMetrics {
        private long total;
        private long connected;
        private long meetingsBooked;
        private BigDecimal connectRate;
        private BigDecimal bookingRate;
        private int totalMinutes;
        private int avgDurationSeconds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailMetrics {
        private long totalSent;
        private long opened;
        private long clicked;
        private long replied;
        private long bounced;
        private BigDecimal openRate;
        private BigDecimal clickRate;
        private BigDecimal replyRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MeetingMetrics {
        private long scheduled;
        private long completed;
        private long noShow;
        private long cancelled;
        private BigDecimal showRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyMetric {
        private java.time.LocalDate date;
        private long leads;
        private long calls;
        private long meetings;
        private BigDecimal conversion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopPerformer {
        private String name;
        private String type;
        private long totalCalls;
        private long meetingsBooked;
        private BigDecimal conversionRate;
        private BigDecimal avgCallDuration;
    }
}
