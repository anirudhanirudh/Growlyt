package com.growlyt.module.distribution.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Content syndication submissions tracking.
 */
@Entity
@Table(name = "syndication_submissions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyndicationSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "channel_id", nullable = false)
    private UUID channelId;

    @Column(name = "article_id", nullable = false)
    private UUID articleId;

    @Column(name = "submission_type", length = 30)
    private String submissionType; // republish, pitch, response

    @Column(name = "title")
    private String title;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "pitch_text", columnDefinition = "TEXT")
    private String pitchText;

    @Column(name = "canonical_url", length = 500)
    private String canonicalUrl;

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "draft"; // draft, submitted, pending, accepted, rejected, published

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "response_received_at")
    private Instant responseReceivedAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "published_url", length = 500)
    private String publishedUrl;

    @Column(name = "platform_content_id")
    private String platformContentId;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "traffic_generated")
    @Builder.Default
    private Integer trafficGenerated = 0;

    @Column(name = "backlinks_gained")
    @Builder.Default
    private Integer backlinksGained = 0;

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
     * Submit to channel.
     */
    public void submit() {
        this.status = "submitted";
        this.submittedAt = Instant.now();
    }

    /**
     * Mark as pending (awaiting response).
     */
    public void markPending() {
        this.status = "pending";
    }

    /**
     * Mark as accepted.
     */
    public void accept() {
        this.status = "accepted";
        this.responseReceivedAt = Instant.now();
    }

    /**
     * Mark as rejected.
     */
    public void reject(String reason) {
        this.status = "rejected";
        this.responseReceivedAt = Instant.now();
        this.rejectionReason = reason;
    }

    /**
     * Mark as published.
     */
    public void publish(String url, String contentId) {
        this.status = "published";
        this.publishedAt = Instant.now();
        this.publishedUrl = url;
        this.platformContentId = contentId;
    }

    /**
     * Check if submission is pending.
     */
    public boolean isPending() {
        return "submitted".equals(status) || "pending".equals(status);
    }

    /**
     * Check if submission was successful.
     */
    public boolean isSuccessful() {
        return "accepted".equals(status) || "published".equals(status);
    }
}
