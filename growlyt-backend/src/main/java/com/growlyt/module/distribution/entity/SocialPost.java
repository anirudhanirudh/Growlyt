package com.growlyt.module.distribution.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Social media posts - scheduled and published.
 */
@Entity
@Table(name = "social_posts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialPost {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "social_account_id", nullable = false)
    private UUID socialAccountId;

    @Column(name = "source_article_id")
    private UUID sourceArticleId;

    @Column(name = "platform", nullable = false, length = 30)
    private String platform;

    @Column(name = "post_type", length = 30)
    @Builder.Default
    private String postType = "text"; // text, image, video, carousel, link

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "media_urls", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> mediaUrls = new ArrayList<>();

    @Column(name = "link_url", length = 2000)
    private String linkUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "link_preview", columnDefinition = "jsonb")
    private Map<String, String> linkPreview; // {title, description, image}

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hashtags", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> hashtags = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "mentions", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> mentions = new ArrayList<>();

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "draft"; // draft, scheduled, publishing, published, failed

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "platform_post_id")
    private String platformPostId;

    @Column(name = "platform_url", length = 500)
    private String platformUrl;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "is_ai_generated")
    @Builder.Default
    private Boolean isAiGenerated = false;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Column(name = "created_by")
    private UUID createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if post is due for publishing.
     */
    public boolean isDueForPublishing() {
        if (!"scheduled".equals(status) || scheduledAt == null) {
            return false;
        }
        return Instant.now().isAfter(scheduledAt) || Instant.now().equals(scheduledAt);
    }

    /**
     * Check if post can be retried.
     */
    public boolean canRetry() {
        return "failed".equals(status) && retryCount < 3;
    }

    /**
     * Get character count for content.
     */
    public int getContentLength() {
        return content != null ? content.length() : 0;
    }

    /**
     * Check if content exceeds platform limit.
     */
    public boolean exceedsPlatformLimit() {
        int limit = switch (platform.toLowerCase()) {
            case "twitter" -> 280;
            case "linkedin" -> 3000;
            case "facebook" -> 63206;
            case "instagram" -> 2200;
            default -> Integer.MAX_VALUE;
        };
        return getContentLength() > limit;
    }
}
