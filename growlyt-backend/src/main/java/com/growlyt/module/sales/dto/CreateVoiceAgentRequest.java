package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a voice agent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVoiceAgentRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;
    private String persona;

    @NotNull(message = "Voice settings are required")
    private VoiceSettings voiceSettings;

    private SpeechSettings speechSettings;
    private BehaviorSettings behavior;

    private UUID defaultScriptId;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoiceSettings {
        @NotBlank(message = "Voice provider is required")
        private String provider;

        @NotBlank(message = "Voice ID is required")
        private String voiceId;

        private String language;
        private String accent;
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
        private Boolean fillerWordsEnabled;
        private Boolean backchannelEnabled;
        private Boolean naturalFillersEnabled;
        private Boolean emotionControlEnabled;
    }
}
