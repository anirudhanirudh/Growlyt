package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AI Avatar entity for video generation.
 */
@Entity
@Table(name = "avatars")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Avatar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(name = "avatar_type", nullable = false)
    private String avatarType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "source_photo_url", columnDefinition = "TEXT")
    private String sourcePhotoUrl;

    @Column(name = "source_photo_key", columnDefinition = "TEXT")
    private String sourcePhotoKey;

    @Column(name = "source_photo_quality_score")
    private Integer sourcePhotoQualityScore;

    @Type(JsonType.class)
    @Column(name = "photo_requirements_met", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Boolean> photoRequirementsMet = new HashMap<>(Map.of(
            "frontFacing", false,
            "goodLighting", false,
            "neutralExpression", false,
            "highResolution", false,
            "singleFace", false,
            "noOcclusion", false
    ));

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "preview_video_url", columnDefinition = "TEXT")
    private String previewVideoUrl;

    @Column
    private String gender;

    @Column(name = "age_range")
    private String ageRange;

    @Column
    private String ethnicity;

    @Column
    private String style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id")
    private AiVideoProvider provider;

    @Column(name = "provider_code", nullable = false)
    private String providerCode;

    @Column(name = "provider_avatar_id")
    private String providerAvatarId;

    @Column(name = "provider_model_version")
    private String providerModelVersion;

    @Type(JsonType.class)
    @Column(name = "realism_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> realismConfig = new HashMap<>(Map.of(
            "naturalBlinking", true,
            "breathingAnimation", true,
            "eyeMovement", true,
            "facialMicroExpressions", true,
            "lipSyncAccuracy", "high",
            "headMovement", true,
            "shoulderMovement", true,
            "handGestures", true,
            "emotionalExpressions", true
    ));

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_voice_id")
    private VoiceProfile defaultVoice;

    @Column(name = "gestures_enabled")
    @Builder.Default
    private Boolean gesturesEnabled = true;

    @Column(name = "background_removal")
    @Builder.Default
    private Boolean backgroundRemoval = true;

    @Column(name = "emotion_style")
    @Builder.Default
    private String emotionStyle = "NATURAL";

    @Column(name = "gesture_intensity")
    @Builder.Default
    private String gestureIntensity = "MEDIUM";

    @Column(name = "eye_contact_mode")
    @Builder.Default
    private String eyeContactMode = "CAMERA";

    @Column(name = "is_stock")
    @Builder.Default
    private Boolean isStock = false;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "generation_status")
    @Builder.Default
    private String generationStatus = "READY";

    @Column(name = "training_progress")
    @Builder.Default
    private Integer trainingProgress = 100;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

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
        return "READY".equals(generationStatus) && Boolean.TRUE.equals(isActive);
    }

    public AvatarType getAvatarTypeEnum() {
        try {
            return AvatarType.valueOf(avatarType);
        } catch (Exception e) {
            return AvatarType.STOCK;
        }
    }

    public boolean meetsAllPhotoRequirements() {
        if (photoRequirementsMet == null) return false;
        return photoRequirementsMet.values().stream().allMatch(Boolean.TRUE::equals);
    }

    public int countMetRequirements() {
        if (photoRequirementsMet == null) return 0;
        return (int) photoRequirementsMet.values().stream().filter(Boolean.TRUE::equals).count();
    }
}
