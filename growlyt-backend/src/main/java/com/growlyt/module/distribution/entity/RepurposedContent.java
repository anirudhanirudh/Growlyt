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
 * AI-generated content suggestions derived from blog posts.
 */
@Entity
@Table(name = "repurposed_content")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepurposedContent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "source_article_id", nullable = false)
    private UUID sourceArticleId;

    @Column(name = "content_type", nullable = false, length = 30)
    private String contentType; // twitter_thread, linkedin_post, instagram_caption, quote_graphic, video_script, newsletter_section

    @Column(name = "platform", length = 30)
    private String platform; // target platform

    @Column(name = "title")
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "thread_parts", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> threadParts = new ArrayList<>(); // for Twitter threads

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "media_suggestions", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, String>> mediaSuggestions = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hashtag_suggestions", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> hashtagSuggestions = new ArrayList<>();

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "suggested"; // suggested, approved, scheduled, published, dismissed

    @Column(name = "social_post_id")
    private UUID socialPostId;

    @Column(name = "generated_at")
    @Builder.Default
    private Instant generatedAt = Instant.now();

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    @Column(name = "dismissed_reason", columnDefinition = "TEXT")
    private String dismissedReason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    /**
     * Approve this suggestion.
     */
    public void approve() {
        this.status = "approved";
        this.approvedAt = Instant.now();
    }

    /**
     * Dismiss this suggestion.
     */
    public void dismiss(String reason) {
        this.status = "dismissed";
        this.dismissedAt = Instant.now();
        this.dismissedReason = reason;
    }

    /**
     * Mark as scheduled.
     */
    public void markScheduled(UUID postId) {
        this.status = "scheduled";
        this.socialPostId = postId;
    }

    /**
     * Mark as published.
     */
    public void markPublished() {
        this.status = "published";
    }

    /**
     * Check if this is a Twitter thread.
     */
    public boolean isTwitterThread() {
        return "twitter_thread".equals(contentType) && threadParts != null && !threadParts.isEmpty();
    }

    /**
     * Get thread part count.
     */
    public int getThreadPartCount() {
        return threadParts != null ? threadParts.size() : 0;
    }
}
