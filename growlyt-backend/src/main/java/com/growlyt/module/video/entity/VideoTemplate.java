package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Video template for styling video projects.
 */
@Entity
@Table(name = "video_templates")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoTemplate {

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

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "preview_url", columnDefinition = "TEXT")
    private String previewUrl;

    @Column(name = "video_type", nullable = false)
    private String videoType;

    @Column(name = "video_format", nullable = false)
    private String videoFormat;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Type(JsonType.class)
    @Column(name = "style_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> styleConfig = Map.of();

    @Type(JsonType.class)
    @Column(name = "scene_config", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> sceneConfig = List.of();

    @Column(name = "has_avatar")
    @Builder.Default
    private Boolean hasAvatar = true;

    @Column(name = "has_background_music")
    @Builder.Default
    private Boolean hasBackgroundMusic = true;

    @Column(name = "has_captions")
    @Builder.Default
    private Boolean hasCaptions = true;

    @Column(name = "has_logo")
    @Builder.Default
    private Boolean hasLogo = true;

    @Column(name = "has_cta")
    @Builder.Default
    private Boolean hasCta = true;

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

    public VideoType getVideoTypeEnum() {
        try {
            return VideoType.valueOf(videoType);
        } catch (Exception e) {
            return VideoType.FULL_VIDEO;
        }
    }

    public VideoFormat getVideoFormatEnum() {
        try {
            return VideoFormat.valueOf(videoFormat);
        } catch (Exception e) {
            return VideoFormat.LANDSCAPE;
        }
    }
}
