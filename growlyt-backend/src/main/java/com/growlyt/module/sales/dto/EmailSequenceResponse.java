package com.growlyt.module.sales.dto;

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
 * Response DTO for email sequence.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailSequenceResponse {
    private UUID id;
    private String name;
    private String description;
    private String sequenceType;

    private List<SequenceStep> steps;
    private SequenceSettings settings;
    private PerformanceMetrics performance;

    private boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SequenceStep {
        private Integer stepNumber;
        private Integer delayDays;
        private String subject;
        private String body;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SequenceSettings {
        private Map<String, Object> sendWindow;
        private String timezone;
        private boolean stopOnReply;
        private boolean stopOnMeetingBooked;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceMetrics {
        private Integer enrollmentsCount;
        private Integer emailsSent;
        private BigDecimal openRate;
        private BigDecimal replyRate;
    }
}
