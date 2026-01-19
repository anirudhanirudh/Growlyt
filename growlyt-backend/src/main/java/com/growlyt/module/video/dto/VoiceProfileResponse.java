package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class VoiceProfileResponse {
    private UUID id;
    private String name;
    private String description;

    private String gender;
    private String ageRange;
    private String accent;
    private String language;

    private String providerCode;
    private String providerVoiceId;

    private BigDecimal defaultSpeed;
    private BigDecimal defaultPitch;
    private BigDecimal defaultStability;
    private BigDecimal defaultSimilarityBoost;
    private BigDecimal emotionExaggeration;

    private Boolean isCloned;
    private String referenceAudioUrl;
    private Integer referenceAudioDurationSeconds;
    private String cloneStatus;

    private String sampleAudioUrl;
    private String sampleText;

    private Boolean isStock;
    private Boolean isActive;
    private Integer useCount;

    private Instant createdAt;
    private Instant updatedAt;
}
