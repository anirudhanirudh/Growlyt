package com.growlyt.module.video.entity;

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
 * Video scene entity for scene-by-scene composition.
 */
@Entity
@Table(name = "video_scenes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"project_id", "scene_number"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoScene {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private VideoProject project;

    @Column(name = "scene_number", nullable = false)
    private Integer sceneNumber;

    @Column(name = "scene_type", nullable = false)
    private String sceneType;

    @Column(name = "script_text", columnDefinition = "TEXT")
    private String scriptText;

    @Column(name = "duration_seconds", precision = 10, scale = 2)
    private BigDecimal durationSeconds;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avatar_id")
    private Avatar avatar;

    @Column(name = "background_type")
    private String backgroundType;

    @Column(name = "background_asset_url", columnDefinition = "TEXT")
    private String backgroundAssetUrl;

    @Type(JsonType.class)
    @Column(name = "background_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> backgroundConfig = Map.of();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voice_id")
    private VoiceProfile voice;

    @Column(name = "audio_url", columnDefinition = "TEXT")
    private String audioUrl;

    @Column(name = "background_music_url", columnDefinition = "TEXT")
    private String backgroundMusicUrl;

    @Column(name = "background_music_volume", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal backgroundMusicVolume = new BigDecimal("0.2");

    @Type(JsonType.class)
    @Column(name = "text_overlays", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> textOverlays = List.of();

    @Type(JsonType.class)
    @Column(name = "media_assets", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> mediaAssets = List.of();

    @Column(name = "transition_in")
    private String transitionIn;

    @Column(name = "transition_out")
    private String transitionOut;

    @Column(name = "transition_duration_ms")
    @Builder.Default
    private Integer transitionDurationMs = 500;

    @Column(name = "is_generated")
    @Builder.Default
    private Boolean isGenerated = false;

    @Column(name = "scene_url", columnDefinition = "TEXT")
    private String sceneUrl;

    @Column(name = "generation_status")
    private String generationStatus;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public SceneType getSceneTypeEnum() {
        try {
            return SceneType.valueOf(sceneType);
        } catch (Exception e) {
            return SceneType.CONTENT;
        }
    }

    public int estimateWordCount() {
        if (scriptText == null || scriptText.isBlank()) {
            return 0;
        }
        return scriptText.trim().split("\\s+").length;
    }

    public BigDecimal estimateDuration() {
        // Assume ~150 words per minute for natural speech
        int words = estimateWordCount();
        return BigDecimal.valueOf(words / 150.0 * 60);
    }

    /**
     * Scene types for video composition.
     */
    public enum SceneType {
        INTRO,
        CONTENT,
        TRANSITION,
        OUTRO,
        B_ROLL,
        CTA
    }
}
