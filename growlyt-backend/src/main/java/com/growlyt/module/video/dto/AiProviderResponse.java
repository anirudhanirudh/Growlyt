package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AiProviderResponse {
    private UUID id;
    private String name;
    private String providerType;
    private String providerCode;

    private String tier;
    private BigDecimal costPerMinute;
    private BigDecimal costPerCharacter;
    private Integer freeCreditsMonthly;
    private Integer creditsUsedThisMonth;
    private Integer creditsRemaining;

    private Boolean hasApiKey;
    private String apiEndpoint;

    private Boolean isSelfHosted;
    private String selfHostedEndpoint;
    private String gpuRequirements;
    private String dockerImage;

    private Integer maxVideoLengthSeconds;
    private List<String> supportedLanguages;
    private Boolean supports4k;
    private Boolean supportsGestures;
    private Boolean supportsEmotions;
    private Boolean supportsInstantPhoto;
    private Boolean supportsVoiceCloning;
    private Boolean supportsStreaming;
    private Integer avgGenerationTimeSeconds;
    private Integer qualityScore;
    private Integer latencyMs;

    private Integer priority;
    private Boolean isEnabled;
    private Boolean isFallback;
    private UUID fallbackProviderId;

    private Integer totalRequests;
    private Integer totalVideosGenerated;
    private BigDecimal totalAudioGeneratedSeconds;
    private BigDecimal totalCostUsd;
    private Instant lastUsedAt;

    private String healthStatus;
    private Instant lastHealthCheckAt;
    private Integer errorCount;
    private String lastError;

    private Map<String, Object> additionalConfig;

    private Instant createdAt;
    private Instant updatedAt;
}
