package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for voice agent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceAgentResponse {
    private UUID id;
    private String name;
    private String description;
    private String persona;

    private VoiceSettings voice;
    private SpeechSettings speechSettings;
    private BehaviorSettings behavior;
    private PerformanceMetrics performance;

    private UUID defaultScriptId;
    private boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoiceSettings {
        private String provider;
        private String voiceId;
        private String name;
        private String gender;
        private String language;
        private String accent;
        private String sampleUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SpeechSettings {
        private BigDecimal rate;
        private BigDecimal pitch;
        private String emotion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BehaviorSettings {
        private BigDecimal interruptionSensitivity;
        private Integer responseDelayMs;
        private boolean fillerWordsEnabled;
        private boolean backchannelEnabled;
        private boolean naturalFillersEnabled;
        private boolean emotionControlEnabled;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceMetrics {
        private Integer callsMade;
        private Integer meetingsBooked;
        private BigDecimal conversionRate;
        private Integer avgCallDuration;
    }
}
