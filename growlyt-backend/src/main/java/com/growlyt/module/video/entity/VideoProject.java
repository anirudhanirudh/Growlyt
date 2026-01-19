package com.growlyt.module.video.entity;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Video project entity containing all video generation details.
 */
@Entity
@Table(name = "video_projects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoProject {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "source_type")
    private String sourceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_article_id")
    private Article sourceArticle;

    @Column(name = "source_content", columnDefinition = "TEXT")
    private String sourceContent;

    @Column(name = "video_type", nullable = false)
    private String videoType;

    @Column(name = "video_format", nullable = false)
    private String videoFormat;

    @Column(name = "target_duration_seconds")
    private Integer targetDurationSeconds;

    @Column
    @Builder.Default
    private String language = "en-US";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avatar_id")
    private Avatar avatar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voice_id")
    private VoiceProfile voice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private VideoTemplate template;

    @Type(JsonType.class)
    @Column(name = "style_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> styleConfig = Map.of();

    @Type(JsonType.class)
    @Column(name = "brand_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> brandConfig = Map.of();

    @Column(columnDefinition = "TEXT")
    private String script;

    @Type(JsonType.class)
    @Column(name = "script_sections", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> scriptSections = new ArrayList<>();

    @Column
    @Builder.Default
    private String quality = "HIGH";

    @Column(name = "generate_captions")
    @Builder.Default
    private Boolean generateCaptions = true;

    @Column(name = "caption_style")
    @Builder.Default
    private String captionStyle = "BURNED_IN";

    @Column(name = "include_background_music")
    @Builder.Default
    private Boolean includeBackgroundMusic = true;

    @Column(name = "background_music_volume", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal backgroundMusicVolume = new BigDecimal("0.2");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id")
    private AiVideoProvider provider;

    @Column(name = "provider_code")
    private String providerCode;

    @Column
    @Builder.Default
    private String status = "DRAFT";

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "current_step")
    private String currentStep;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "output_url", columnDefinition = "TEXT")
    private String outputUrl;

    @Column(name = "output_url_webm", columnDefinition = "TEXT")
    private String outputUrlWebm;

    @Column(name = "output_thumbnail_url", columnDefinition = "TEXT")
    private String outputThumbnailUrl;

    @Type(JsonType.class)
    @Column(name = "output_thumbnails", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> outputThumbnails = new ArrayList<>();

    @Column(name = "output_captions_srt_url", columnDefinition = "TEXT")
    private String outputCaptionsSrtUrl;

    @Column(name = "output_duration_seconds")
    private Integer outputDurationSeconds;

    @Column(name = "output_file_size_bytes")
    private Long outputFileSizeBytes;

    @Column(name = "output_resolution")
    private String outputResolution;

    @Column(name = "lip_sync_score")
    private Integer lipSyncScore;

    @Column(name = "realism_score")
    private Integer realismScore;

    @Column(name = "overall_quality_score")
    private Integer overallQualityScore;

    @Column(name = "generation_cost_usd", precision = 10, scale = 4)
    private BigDecimal generationCostUsd;

    @Column(name = "credits_used")
    private Integer creditsUsed;

    @Column(name = "generation_started_at")
    private Instant generationStartedAt;

    @Column(name = "generation_completed_at")
    private Instant generationCompletedAt;

    @Column(name = "processing_time_seconds")
    private Integer processingTimeSeconds;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<VideoScene> scenes = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public VideoStatus getStatusEnum() {
        try {
            return VideoStatus.valueOf(status);
        } catch (Exception e) {
            return VideoStatus.DRAFT;
        }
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

    public VideoQuality getQualityEnum() {
        try {
            return VideoQuality.valueOf(quality);
        } catch (Exception e) {
            return VideoQuality.HIGH;
        }
    }

    public void startGeneration() {
        this.status = VideoStatus.GENERATING.name();
        this.generationStartedAt = Instant.now();
        this.progress = 0;
        this.errorMessage = null;
    }

    public void completeGeneration(String outputUrl, Integer durationSeconds) {
        this.status = VideoStatus.READY.name();
        this.outputUrl = outputUrl;
        this.outputDurationSeconds = durationSeconds;
        this.generationCompletedAt = Instant.now();
        this.progress = 100;
        if (generationStartedAt != null) {
            this.processingTimeSeconds = (int) java.time.Duration.between(generationStartedAt, generationCompletedAt).getSeconds();
        }
    }

    public void failGeneration(String error) {
        this.status = VideoStatus.FAILED.name();
        this.errorMessage = error;
        this.generationCompletedAt = Instant.now();
    }

    public boolean canEdit() {
        return getStatusEnum().isEditable();
    }

    public boolean canGenerate() {
        return getStatusEnum().canGenerate();
    }

    public void addScene(VideoScene scene) {
        scenes.add(scene);
        scene.setProject(this);
    }

    public void removeScene(VideoScene scene) {
        scenes.remove(scene);
        scene.setProject(null);
    }
}
