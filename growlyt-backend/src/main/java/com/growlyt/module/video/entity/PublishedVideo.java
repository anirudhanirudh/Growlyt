package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Published video record for tracking platform publications.
 */
@Entity
@Table(name = "published_videos", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"project_id", "platform"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublishedVideo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private VideoProject project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_id")
    private VideoPlatformConnection connection;

    @Column(nullable = false)
    private String platform;

    @Column(name = "platform_video_id")
    private String platformVideoId;

    @Column(name = "platform_url", columnDefinition = "TEXT")
    private String platformUrl;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Type(ListArrayType.class)
    @Column(columnDefinition = "text[]")
    private List<String> tags;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "seo_title")
    private String seoTitle;

    @Column(name = "seo_description", columnDefinition = "TEXT")
    private String seoDescription;

    @Column
    private String category;

    @Column(name = "playlist_id")
    private String playlistId;

    @Column
    @Builder.Default
    private String visibility = "PUBLIC";

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "upload_progress")
    @Builder.Default
    private Integer uploadProgress = 0;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    // Analytics
    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "like_count")
    @Builder.Default
    private Integer likeCount = 0;

    @Column(name = "dislike_count")
    @Builder.Default
    private Integer dislikeCount = 0;

    @Column(name = "comment_count")
    @Builder.Default
    private Integer commentCount = 0;

    @Column(name = "share_count")
    @Builder.Default
    private Integer shareCount = 0;

    @Column(name = "watch_time_seconds")
    @Builder.Default
    private Long watchTimeSeconds = 0L;

    @Column(name = "avg_view_duration_seconds")
    private Integer avgViewDurationSeconds;

    @Column(name = "avg_view_percentage", precision = 5, scale = 2)
    private BigDecimal avgViewPercentage;

    @Column(name = "click_through_rate", precision = 5, scale = 4)
    private BigDecimal clickThroughRate;

    @Column
    @Builder.Default
    private Integer impressions = 0;

    @Column(name = "subscribers_gained")
    @Builder.Default
    private Integer subscribersGained = 0;

    @Column(name = "subscribers_lost")
    @Builder.Default
    private Integer subscribersLost = 0;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public VideoPlatform getPlatformEnum() {
        try {
            return VideoPlatform.valueOf(platform);
        } catch (Exception e) {
            return null;
        }
    }

    public PublishStatus getStatusEnum() {
        try {
            return PublishStatus.valueOf(status);
        } catch (Exception e) {
            return PublishStatus.PENDING;
        }
    }

    public void markPublished(String platformVideoId, String platformUrl) {
        this.status = PublishStatus.PUBLISHED.name();
        this.platformVideoId = platformVideoId;
        this.platformUrl = platformUrl;
        this.publishedAt = Instant.now();
        this.uploadProgress = 100;
    }

    public void markFailed(String error) {
        this.status = PublishStatus.FAILED.name();
        this.errorMessage = error;
    }

    public void updateAnalytics(int views, int likes, int comments, int shares, long watchTime) {
        this.viewCount = views;
        this.likeCount = likes;
        this.commentCount = comments;
        this.shareCount = shares;
        this.watchTimeSeconds = watchTime;
        this.lastSyncedAt = Instant.now();
    }

    public double getEngagementRate() {
        if (viewCount == null || viewCount == 0) return 0;
        int engagements = (likeCount != null ? likeCount : 0) +
                (commentCount != null ? commentCount : 0) +
                (shareCount != null ? shareCount : 0);
        return (double) engagements / viewCount * 100;
    }

    public int getNetSubscribers() {
        return (subscribersGained != null ? subscribersGained : 0) -
                (subscribersLost != null ? subscribersLost : 0);
    }

    /**
     * Publishing status states.
     */
    public enum PublishStatus {
        PENDING,
        UPLOADING,
        PROCESSING,
        PUBLISHED,
        FAILED,
        REMOVED
    }
}
