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
 * Response DTO for voice call.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceCallResponse {
    private UUID id;
    private LeadSummary lead;
    private AgentSummary agent;

    private TimingInfo timing;
    private String status;
    private String statusDisplayName;
    private String outcome;
    private String outcomeDisplayName;
    private Map<String, Object> outcomeDetails;

    private RecordingInfo recording;
    private AnalysisInfo analysis;

    private String provider;
    private String providerCallId;
    private BigDecimal providerCost;

    private boolean recordingConsentGiven;
    private boolean dncRequested;

    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadSummary {
        private UUID id;
        private String name;
        private String company;
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentSummary {
        private UUID id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimingInfo {
        private Instant scheduledAt;
        private Instant startedAt;
        private Instant answeredAt;
        private Instant endedAt;
        private Integer durationSeconds;
        private Integer talkTimeSeconds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecordingInfo {
        private String url;
        private Integer durationSeconds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalysisInfo {
        private BigDecimal sentimentOverall;
        private BigDecimal talkRatio;
        private List<String> objectionsRaised;
        private boolean objectionsHandled;
        private List<KeyMoment> keyMoments;
        private Integer qualificationScore;
        private String nextBestAction;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class KeyMoment {
            private Integer time;
            private String type;
            private String text;
        }
    }
}
