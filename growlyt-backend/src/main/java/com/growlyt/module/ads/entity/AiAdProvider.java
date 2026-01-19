package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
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
 * Entity representing AI provider configuration for ad generation.
 */
@Entity
@Table(name = "ai_ad_providers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAdProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "provider_type", nullable = false)
    private String providerType;

    @Column(name = "provider_code", nullable = false)
    private String providerCode;

    @Column(nullable = false)
    @Builder.Default
    private String tier = "FREE";

    @Column(name = "cost_per_request", precision = 10, scale = 6)
    private BigDecimal costPerRequest;

    @Column(name = "free_requests_monthly")
    @Builder.Default
    private Integer freeRequestsMonthly = 0;

    @Column(name = "requests_used_this_month")
    @Builder.Default
    private Integer requestsUsedThisMonth = 0;

    @Column(name = "api_key_encrypted", columnDefinition = "TEXT")
    private String apiKeyEncrypted;

    @Column(name = "api_endpoint", columnDefinition = "TEXT")
    private String apiEndpoint;

    @Column(name = "model_name")
    private String modelName;

    @Type(JsonType.class)
    @Column(name = "additional_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> additionalConfig = Map.of();

    @Column(name = "is_self_hosted")
    @Builder.Default
    private Boolean isSelfHosted = false;

    @Column(name = "self_hosted_endpoint", columnDefinition = "TEXT")
    private String selfHostedEndpoint;

    @Column(name = "quality_score")
    @Builder.Default
    private Integer qualityScore = 80;

    @Column(name = "avg_latency_ms")
    private Integer avgLatencyMs;

    @Column(name = "supported_sizes", columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> supportedSizes;

    @Column(name = "supported_styles", columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> supportedStyles;

    @Column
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
    private AiAdProvider fallbackProvider;

    @Column(name = "total_requests")
    @Builder.Default
    private Integer totalRequests = 0;

    @Column(name = "total_cost_usd", precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal totalCostUsd = BigDecimal.ZERO;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "error_count")
    @Builder.Default
    private Integer errorCount = 0;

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

    public AdProviderType getProviderTypeEnum() {
        try {
            return AdProviderType.valueOf(providerType);
        } catch (Exception e) {
            return null;
        }
    }

    public AdProviderCode getProviderCodeEnum() {
        try {
            return AdProviderCode.valueOf(providerCode);
        } catch (Exception e) {
            return null;
        }
    }

    public AdProviderTier getTierEnum() {
        try {
            return AdProviderTier.valueOf(tier);
        } catch (Exception e) {
            return AdProviderTier.FREE;
        }
    }

    public boolean isFree() {
        return AdProviderTier.FREE.name().equals(tier);
    }

    public boolean hasQuotaRemaining() {
        if (isFree() && freeRequestsMonthly != null && freeRequestsMonthly > 0) {
            return requestsUsedThisMonth < freeRequestsMonthly;
        }
        return true;
    }

    public void incrementUsage() {
        this.totalRequests = (this.totalRequests == null ? 0 : this.totalRequests) + 1;
        this.requestsUsedThisMonth = (this.requestsUsedThisMonth == null ? 0 : this.requestsUsedThisMonth) + 1;
        this.lastUsedAt = Instant.now();
    }

    public void recordError(String error) {
        this.lastError = error;
        this.errorCount = (this.errorCount == null ? 0 : this.errorCount) + 1;
        this.healthStatus = this.errorCount > 5 ? "UNHEALTHY" : "DEGRADED";
    }

    public void resetMonthlyUsage() {
        this.requestsUsedThisMonth = 0;
    }

    public boolean isSystemProvider() {
        return organization == null;
    }
}
