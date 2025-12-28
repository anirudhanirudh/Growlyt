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
 * Email newsletters with block-based content.
 */
@Entity
@Table(name = "newsletters")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Newsletter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "email_integration_id")
    private UUID emailIntegrationId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "subject", nullable = false)
    private String subject;

    @Column(name = "preview_text")
    private String previewText;

    @Column(name = "from_name", length = 100)
    private String fromName;

    @Column(name = "from_email")
    private String fromEmail;

    @Column(name = "reply_to")
    private String replyTo;

    @Column(name = "template_id")
    private String templateId; // platform template ID

    @Column(name = "content_html", columnDefinition = "TEXT")
    private String contentHtml;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content_json", columnDefinition = "jsonb")
    private List<Map<String, Object>> contentJson; // structured content blocks

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "included_articles", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> includedArticles = new ArrayList<>(); // article IDs included

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "draft"; // draft, scheduled, sending, sent, failed

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "recipient_list_id")
    private String recipientListId;

    @Column(name = "recipient_segment_id")
    private String recipientSegmentId;

    @Column(name = "recipient_count")
    private Integer recipientCount;

    @Column(name = "test_sent_at")
    private Instant testSentAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "test_recipients", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> testRecipients = new ArrayList<>();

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
     * Check if newsletter is due for sending.
     */
    public boolean isDueForSending() {
        if (!"scheduled".equals(status) || scheduledAt == null) {
            return false;
        }
        return Instant.now().isAfter(scheduledAt) || Instant.now().equals(scheduledAt);
    }

    /**
     * Mark as sending.
     */
    public void markSending() {
        this.status = "sending";
    }

    /**
     * Mark as sent.
     */
    public void markSent(int recipients) {
        this.status = "sent";
        this.sentAt = Instant.now();
        this.recipientCount = recipients;
    }

    /**
     * Mark as failed.
     */
    public void markFailed() {
        this.status = "failed";
    }

    /**
     * Check if newsletter has content.
     */
    public boolean hasContent() {
        return (contentHtml != null && !contentHtml.isBlank()) ||
               (contentJson != null && !contentJson.isEmpty());
    }

    /**
     * Get block count.
     */
    public int getBlockCount() {
        return contentJson != null ? contentJson.size() : 0;
    }
}
