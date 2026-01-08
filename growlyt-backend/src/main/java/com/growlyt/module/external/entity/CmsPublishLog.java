package com.growlyt.module.external.entity;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a CMS publish operation log entry.
 * Tracks content published to external CMS platforms.
 */
@Entity
@Table(name = "cms_publish_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsPublishLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_site_id", nullable = false)
    private ExternalSite externalSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cms_connection_id", nullable = false)
    private CmsConnection cmsConnection;

    // ========== Content Reference ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_article_id")
    private Article sourceArticle;

    @Column(name = "source_type", length = 50)
    private String sourceType; // ARTICLE, PAGE, MEDIA

    // ========== Published Content ==========

    @Column(length = 500)
    private String title;

    @Column(name = "published_url", columnDefinition = "TEXT")
    private String publishedUrl;

    @Column(name = "external_post_id")
    private String externalPostId;

    // ========== Status ==========

    @Column(nullable = false, length = 50)
    private String status; // PENDING, PUBLISHING, PUBLISHED, FAILED, UPDATED, DELETED

    // ========== Response ==========

    @Column(name = "response_code")
    private Integer responseCode;

    @Type(JsonType.class)
    @Column(name = "response_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> responseData = new HashMap<>();

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    // ========== Timing ==========

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    // ========== Metadata ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // ========== Helper Methods ==========

    /**
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the external site ID.
     */
    public UUID getExternalSiteId() {
        return externalSite != null ? externalSite.getId() : null;
    }

    /**
     * Get the source article ID.
     */
    public UUID getSourceArticleId() {
        return sourceArticle != null ? sourceArticle.getId() : null;
    }

    /**
     * Get status as enum.
     */
    public CmsPublishStatus getStatusEnum() {
        try {
            return CmsPublishStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return CmsPublishStatus.PENDING;
        }
    }

    /**
     * Set status from enum.
     */
    public void setStatusEnum(CmsPublishStatus newStatus) {
        this.status = newStatus.name();
    }

    /**
     * Check if publish was successful.
     */
    public boolean isSuccess() {
        return getStatusEnum().isSuccess();
    }

    /**
     * Check if publish failed.
     */
    public boolean isFailed() {
        return getStatusEnum().isError();
    }

    /**
     * Check if publish is in progress.
     */
    public boolean isInProgress() {
        return getStatusEnum().isInProgress();
    }

    /**
     * Mark as publishing.
     */
    public void markPublishing() {
        this.status = CmsPublishStatus.PUBLISHING.name();
    }

    /**
     * Mark as published.
     */
    public void markPublished(String url, String externalId, Map<String, Object> response) {
        this.status = CmsPublishStatus.PUBLISHED.name();
        this.publishedUrl = url;
        this.externalPostId = externalId;
        this.publishedAt = Instant.now();
        this.responseData = response != null ? response : new HashMap<>();
        this.responseCode = 200;
    }

    /**
     * Mark as updated.
     */
    public void markUpdated(String url, Map<String, Object> response) {
        this.status = CmsPublishStatus.UPDATED.name();
        this.publishedUrl = url;
        this.publishedAt = Instant.now();
        this.responseData = response != null ? response : new HashMap<>();
        this.responseCode = 200;
    }

    /**
     * Mark as failed.
     */
    public void markFailed(String error, Integer responseCode) {
        this.status = CmsPublishStatus.FAILED.name();
        this.errorMessage = error;
        this.responseCode = responseCode;
    }

    /**
     * Mark as deleted.
     */
    public void markDeleted() {
        this.status = CmsPublishStatus.DELETED.name();
        this.publishedAt = Instant.now();
    }
}
