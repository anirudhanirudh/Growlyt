package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Voice profile for text-to-speech synthesis.
 */
@Entity
@Table(name = "voice_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String gender;

    @Column(name = "age_range")
    private String ageRange;

    @Column
    private String accent;

    @Column(nullable = false)
    @Builder.Default
    private String language = "en-US";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id")
    private AiVideoProvider provider;

    @Column(name = "provider_code", nullable = false)
    private String providerCode;

    @Column(name = "provider_voice_id")
    private String providerVoiceId;

    @Column(name = "default_speed", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal defaultSpeed = BigDecimal.ONE;

    @Column(name = "default_pitch", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal defaultPitch = BigDecimal.ONE;

    @Column(name = "default_stability", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal defaultStability = new BigDecimal("0.75");

    @Column(name = "default_similarity_boost", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal defaultSimilarityBoost = new BigDecimal("0.75");

    @Column(name = "emotion_exaggeration", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal emotionExaggeration = new BigDecimal("0.5");

    @Column(name = "cfg_weight", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal cfgWeight = new BigDecimal("0.5");

    @Column(name = "is_cloned")
    @Builder.Default
    private Boolean isCloned = false;

    @Column(name = "reference_audio_url", columnDefinition = "TEXT")
    private String referenceAudioUrl;

    @Column(name = "reference_audio_duration_seconds")
    private Integer referenceAudioDurationSeconds;

    @Column(name = "clone_status")
    private String cloneStatus;

    @Column(name = "sample_audio_url", columnDefinition = "TEXT")
    private String sampleAudioUrl;

    @Column(name = "sample_text", columnDefinition = "TEXT")
    private String sampleText;

    @Column(name = "is_stock")
    @Builder.Default
    private Boolean isStock = false;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "use_count")
    @Builder.Default
    private Integer useCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void incrementUseCount() {
        this.useCount = (useCount != null ? useCount : 0) + 1;
    }

    public boolean isReadyForUse() {
        if (Boolean.TRUE.equals(isCloned)) {
            return "READY".equals(cloneStatus);
        }
        return Boolean.TRUE.equals(isActive);
    }
}
