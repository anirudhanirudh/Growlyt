package com.growlyt.module.website.entity;

import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Publish history entity tracking website publishing events.
 */
@Entity
@Table(name = "publish_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublishHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // ========== Publish Info ==========

    @Column(nullable = false)
    private Integer version;

    @Column(name = "publish_type", nullable = false, length = 50)
    private String publishType; // FULL, INCREMENTAL, PAGE_ONLY

    @Column(name = "pages_published")
    @Builder.Default
    private Integer pagesPublished = 0;

    // ========== Status ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "publish_status")
    @Builder.Default
    private PublishStatus status = PublishStatus.PENDING;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    // ========== Details ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> changes = new ArrayList<>();

    @Column(name = "deployment_url", columnDefinition = "TEXT")
    private String deploymentUrl;

    @Column(name = "snapshot_url", columnDefinition = "TEXT")
    private String snapshotUrl;

    // ========== Actor ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by")
    private User publishedBy;

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ========== Helper Methods ==========

    /**
     * Get the website ID.
     */
    public UUID getWebsiteId() {
        return website != null ? website.getId() : null;
    }

    /**
     * Get the publisher user ID.
     */
    public UUID getPublishedById() {
        return publishedBy != null ? publishedBy.getId() : null;
    }

    /**
     * Check if the publish completed successfully.
     */
    public boolean isCompleted() {
        return status == PublishStatus.COMPLETED;
    }

    /**
     * Check if the publish failed.
     */
    public boolean isFailed() {
        return status == PublishStatus.FAILED;
    }

    /**
     * Check if the publish is still in progress.
     */
    public boolean isInProgress() {
        return status == PublishStatus.IN_PROGRESS || status == PublishStatus.PENDING;
    }

    /**
     * Get duration of the publish in seconds.
     */
    public Long getDurationSeconds() {
        if (startedAt == null || completedAt == null) return null;
        return completedAt.getEpochSecond() - startedAt.getEpochSecond();
    }

    /**
     * Mark as started.
     */
    public void start() {
        this.status = PublishStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
    }

    /**
     * Mark as completed.
     */
    public void complete(String deploymentUrl, int pagesPublished) {
        this.status = PublishStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.deploymentUrl = deploymentUrl;
        this.pagesPublished = pagesPublished;
    }

    /**
     * Mark as failed.
     */
    public void fail(String errorMessage) {
        this.status = PublishStatus.FAILED;
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;
    }

    /**
     * Add a change record.
     */
    public void addChange(UUID pageId, String pageName, String action, String details) {
        Map<String, Object> change = new HashMap<>();
        change.put("pageId", pageId.toString());
        change.put("page", pageName);
        change.put("action", action);
        change.put("details", details);
        this.changes.add(change);
    }

    /**
     * Check if this is a full publish.
     */
    public boolean isFullPublish() {
        return "FULL".equals(publishType);
    }

    /**
     * Check if this is an incremental publish.
     */
    public boolean isIncrementalPublish() {
        return "INCREMENTAL".equals(publishType);
    }
}
