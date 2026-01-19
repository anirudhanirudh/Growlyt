package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AI Video Provider configuration for multi-provider architecture.
 */
@Entity
@Table(name = "ai_video_providers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiVideoProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(name = "provider_type", nullable = false)
    private String providerType;

    @Column(name = "provider_code", nullable = false)
    private String providerCode;

    @Column(nullable = false)
    @Builder.Default
    private String tier = "FREE_CLOUD";

    @Column(name = "cost_per_minute", precision = 10, scale = 4)
    private BigDecimal costPerMinute;

    @Column(name = "cost_per_character", precision = 10, scale = 6)
    private BigDecimal costPerCharacter;

    @Column(name = "free_credits_monthly")
    @Builder.Default
    private Integer freeCreditsMonthly = 0;

    @Column(name = "credits_used_this_month")
    @Builder.Default
    private Integer creditsUsedThisMonth = 0;

    @Column(name = "credits_reset_at")
    private Instant creditsResetAt;

    @Column(name = "api_key_encrypted", columnDefinition = "TEXT")
    private String apiKeyEncrypted;

    @Column(name = "api_endpoint", columnDefinition = "TEXT")
    private String apiEndpoint;

    @Column(name = "webhook_url", columnDefinition = "TEXT")
    private String webhookUrl;

    @Type(JsonType.class)
    @Column(name = "additional_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> additionalConfig = Map.of();

    @Column(name = "is_self_hosted")
    @Builder.Default
    private Boolean isSelfHosted = false;

    @Column(name = "self_hosted_endpoint", columnDefinition = "TEXT")
    private String selfHostedEndpoint;

    @Column(name = "gpu_requirements", columnDefinition = "TEXT")
    private String gpuRequirements;

    @Column(name = "docker_image", columnDefinition = "TEXT")
    private String dockerImage;

    @Column(name = "health_check_endpoint", columnDefinition = "TEXT")
    private String healthCheckEndpoint;

    @Column(name = "max_video_length_seconds")
    @Builder.Default
    private Integer maxVideoLengthSeconds = 600;

    @Type(ListArrayType.class)
    @Column(name = "supported_languages", columnDefinition = "text[]")
    @Builder.Default
    private List<String> supportedLanguages = List.of("en");

    @Column(name = "supports_4k")
    @Builder.Default
    private Boolean supports4k = false;

    @Column(name = "supports_gestures")
    @Builder.Default
    private Boolean supportsGestures = false;

    @Column(name = "supports_emotions")
    @Builder.Default
    private Boolean supportsEmotions = false;

    @Column(name = "supports_instant_photo")
    @Builder.Default
    private Boolean supportsInstantPhoto = false;

    @Column(name = "supports_voice_cloning")
    @Builder.Default
    private Boolean supportsVoiceCloning = false;

    @Column(name = "supports_streaming")
    @Builder.Default
    private Boolean supportsStreaming = false;

    @Column(name = "avg_generation_time_seconds")
    private Integer avgGenerationTimeSeconds;

    @Column(name = "quality_score")
    @Builder.Default
    private Integer qualityScore = 80;

    @Column(name = "latency_ms")
    private Integer latencyMs;

    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 1;

    @Column(name = "is_enabled")
    @Builder.Default
    private Boolean isEnabled = true;

    @Column(name = "is_fallback")
    @Builder.Default
    private Boolean isFallback = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fallback_provider_id")
    private AiVideoProvider fallbackProvider;

    @Column(name = "total_requests")
    @Builder.Default
    private Integer totalRequests = 0;

    @Column(name = "total_videos_generated")
    @Builder.Default
    private Integer totalVideosGenerated = 0;

    @Column(name = "total_audio_generated_seconds", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalAudioGeneratedSeconds = BigDecimal.ZERO;

    @Column(name = "total_cost_usd", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalCostUsd = BigDecimal.ZERO;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "error_count")
    @Builder.Default
    private Integer errorCount = 0;

    @Column(name = "last_health_check_at")
    private Instant lastHealthCheckAt;

    @Column(name = "health_status")
    @Builder.Default
    private String healthStatus = "UNKNOWN";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public boolean isAvailable() {
        return isEnabled && !"UNHEALTHY".equals(healthStatus);
    }

    public boolean hasCreditsRemaining() {
        return freeCreditsMonthly == null ||
                freeCreditsMonthly == 0 ||
                creditsUsedThisMonth < freeCreditsMonthly;
    }

    public void recordUsage(int credits, BigDecimal cost) {
        this.totalRequests++;
        this.creditsUsedThisMonth = (creditsUsedThisMonth != null ? creditsUsedThisMonth : 0) + credits;
        this.totalCostUsd = (totalCostUsd != null ? totalCostUsd : BigDecimal.ZERO).add(cost != null ? cost : BigDecimal.ZERO);
        this.lastUsedAt = Instant.now();
    }

    public void recordError(String error) {
        this.lastError = error;
        this.errorCount = (errorCount != null ? errorCount : 0) + 1;
    }

    public void recordHealthCheck(String status) {
        this.healthStatus = status;
        this.lastHealthCheckAt = Instant.now();
        if ("HEALTHY".equals(status)) {
            this.errorCount = 0;
        }
    }

    public ProviderType getProviderTypeEnum() {
        try {
            return ProviderType.valueOf(providerType);
        } catch (Exception e) {
            return null;
        }
    }

    public ProviderTier getTierEnum() {
        try {
            return ProviderTier.valueOf(tier);
        } catch (Exception e) {
            return ProviderTier.FREE_CLOUD;
        }
    }
}
