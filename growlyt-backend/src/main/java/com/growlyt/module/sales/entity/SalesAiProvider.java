package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * AI provider configuration for sales operations.
 * Supports TTS, STT, Conversation, and Telephony providers.
 */
@Entity
@Table(name = "sales_ai_providers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesAiProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Provider Info
    @Column(name = "provider_code", nullable = false)
    private String providerCode;

    @Column(name = "provider_type", nullable = false)
    private String providerType;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Configuration
    @Column
    @Builder.Default
    private String tier = "LOCAL_DEV";

    @Column(name = "api_key_encrypted", columnDefinition = "TEXT")
    private String apiKeyEncrypted;

    @Column(name = "api_url", columnDefinition = "TEXT")
    private String apiUrl;

    @Column(name = "model_id")
    private String modelId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> config = Map.of();

    // Status
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    // Quality & Performance
    @Column(name = "quality_score")
    private Integer qualityScore;

    @Column(name = "latency_ms")
    private Integer latencyMs;

    @Column(name = "cost_per_unit", precision = 10, scale = 6)
    private BigDecimal costPerUnit;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public SalesProviderType getProviderTypeEnum() {
        try {
            return SalesProviderType.valueOf(providerType);
        } catch (Exception e) {
            return null;
        }
    }

    public SalesProviderTier getTierEnum() {
        try {
            return SalesProviderTier.valueOf(tier);
        } catch (Exception e) {
            return SalesProviderTier.LOCAL_DEV;
        }
    }

    public boolean isFree() {
        return getTierEnum().isFree();
    }

    public boolean isLocalProvider() {
        SalesProviderTier t = getTierEnum();
        return t == SalesProviderTier.LOCAL_DEV || t == SalesProviderTier.SELF_HOSTED;
    }

    public boolean isTTSProvider() {
        return getProviderTypeEnum() == SalesProviderType.TTS;
    }

    public boolean isSTTProvider() {
        return getProviderTypeEnum() == SalesProviderType.STT;
    }

    public boolean isConversationProvider() {
        return getProviderTypeEnum() == SalesProviderType.CONVERSATION;
    }

    public boolean isTelephonyProvider() {
        return getProviderTypeEnum() == SalesProviderType.TELEPHONY;
    }

    public boolean isChatterbox() {
        return "CHATTERBOX".equalsIgnoreCase(providerCode);
    }

    public boolean isOrpheus() {
        return "ORPHEUS".equalsIgnoreCase(providerCode);
    }

    public boolean isGroq() {
        return "GROQ".equalsIgnoreCase(providerCode);
    }

    public boolean isWhisperMLX() {
        return "WHISPER_MLX".equalsIgnoreCase(providerCode);
    }
}
