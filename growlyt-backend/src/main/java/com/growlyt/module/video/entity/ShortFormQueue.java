package com.growlyt.module.video.entity;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Queue for short-form video generation.
 */
@Entity
@Table(name = "short_form_queue")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShortFormQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private VideoProject project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_article_id")
    private Article sourceArticle;

    @Column(name = "hook_text", nullable = false, columnDefinition = "TEXT")
    private String hookText;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String script;

    @Type(ListArrayType.class)
    @Column(name = "target_platforms", nullable = false, columnDefinition = "text[]")
    private List<String> targetPlatforms;

    @Column(name = "video_format")
    @Builder.Default
    private String videoFormat = "PORTRAIT";

    @Column(name = "target_duration_seconds")
    @Builder.Default
    private Integer targetDurationSeconds = 60;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avatar_id")
    private Avatar avatar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voice_id")
    private VoiceProfile voice;

    @Column(name = "caption_style")
    @Builder.Default
    private String captionStyle = "ANIMATED";

    @Column(name = "music_style")
    private String musicStyle;

    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "hook_score")
    private Integer hookScore;

    @Column(name = "engagement_prediction")
    private Integer engagementPrediction;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public VideoStatus getStatusEnum() {
        try {
            return VideoStatus.valueOf(status);
        } catch (Exception e) {
            return VideoStatus.DRAFT;
        }
    }

    public void markGenerating() {
        this.status = VideoStatus.GENERATING.name();
        this.progress = 0;
    }

    public void markReady(String videoUrl, String thumbnailUrl) {
        this.status = VideoStatus.READY.name();
        this.videoUrl = videoUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.progress = 100;
    }

    public void markFailed(String error) {
        this.status = VideoStatus.FAILED.name();
        this.errorMessage = error;
    }
}
