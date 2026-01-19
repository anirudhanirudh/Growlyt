package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for sales analytics overview.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesAnalyticsResponse {
    private PeriodInfo period;
    private OverviewMetrics overview;
    private ConversionRates conversionRates;
    private CallMetrics callMetrics;
    private EmailMetrics emailMetrics;
    private TopPerformers topPerformers;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PeriodInfo {
        private LocalDate start;
        private LocalDate end;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverviewMetrics {
        private Integer leadsImported;
        private Integer leadsValidated;
        private Integer leadsContacted;
        private Integer conversations;
        private Integer meetingsBooked;
        private Integer meetingsHeld;
        private Integer opportunitiesCreated;
        private Integer dealsWon;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConversionRates {
        private BigDecimal leadToConversation;
        private BigDecimal conversationToMeeting;
        private BigDecimal meetingToOpportunity;
        private BigDecimal opportunityToWon;
        private BigDecimal leadToWon;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CallMetrics {
        private Integer totalCalls;
        private Integer answered;
        private BigDecimal answerRate;
        private Integer avgDuration;
        private Integer voicemailsLeft;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailMetrics {
        private Integer sent;
        private Integer opened;
        private BigDecimal openRate;
        private Integer clicked;
        private BigDecimal clickRate;
        private Integer replied;
        private BigDecimal replyRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopPerformers {
        private List<AgentPerformance> agents;
        private List<ScriptPerformance> scripts;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AgentPerformance {
            private String name;
            private Integer meetings;
            private BigDecimal conversionRate;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ScriptPerformance {
            private String name;
            private Integer meetings;
            private BigDecimal conversionRate;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryMetrics {
        private long totalLeads;
        private long totalCalls;
        private long totalMeetings;
        private BigDecimal revenue;
        private BigDecimal conversionRate;
        private BigDecimal avgDealSize;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataPoint {
        private LocalDate date;
        private long value;
        private BigDecimal rate;
        private String label;
    }
}
