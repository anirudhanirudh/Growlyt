package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Email outreach entity for tracking individual emails.
 */
@Entity
@Table(name = "email_outreach")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailOutreach {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_lead_id", nullable = false)
    private SalesLead salesLead;

    // Email Info
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sequence_id")
    private EmailSequence sequence;

    @Column(name = "step_number")
    private Integer stepNumber;

    // Content
    @Column(name = "from_email", nullable = false)
    private String fromEmail;

    @Column(name = "from_name")
    private String fromName;

    @Column(name = "to_email", nullable = false)
    private String toEmail;

    @Column(nullable = false, length = 500)
    private String subject;

    @Column(name = "body_html", columnDefinition = "TEXT", nullable = false)
    private String bodyHtml;

    @Column(name = "body_text", columnDefinition = "TEXT")
    private String bodyText;

    // Personalization
    @Type(JsonType.class)
    @Column(name = "personalization_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> personalizationData = Map.of();

    // Timing
    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    // Status
    @Column
    @Builder.Default
    private String status = "QUEUED";

    // Tracking
    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "opened_at")
    private Instant openedAt;

    @Column(name = "open_count")
    @Builder.Default
    private Integer openCount = 0;

    @Column(name = "clicked_at")
    private Instant clickedAt;

    @Column(name = "click_count")
    @Builder.Default
    private Integer clickCount = 0;

    @Type(JsonType.class)
    @Column(name = "clicked_links", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> clickedLinks = new ArrayList<>();

    @Column(name = "replied_at")
    private Instant repliedAt;

    @Column(name = "reply_sentiment")
    private String replySentiment;

    // Provider
    @Column
    private String provider;

    @Column(name = "provider_message_id")
    private String providerMessageId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public EmailStatus getStatusEnum() {
        try {
            return EmailStatus.valueOf(status);
        } catch (Exception e) {
            return EmailStatus.QUEUED;
        }
    }

    public void markSent() {
        this.status = EmailStatus.SENT.name();
        this.sentAt = Instant.now();
    }

    public void markDelivered() {
        this.status = EmailStatus.DELIVERED.name();
        this.deliveredAt = Instant.now();
    }

    public void markOpened() {
        if (this.openedAt == null) {
            this.openedAt = Instant.now();
            this.status = EmailStatus.OPENED.name();
        }
        this.openCount = (this.openCount != null ? this.openCount : 0) + 1;
    }

    public void markClicked(String link) {
        if (this.clickedAt == null) {
            this.clickedAt = Instant.now();
            this.status = EmailStatus.CLICKED.name();
        }
        this.clickCount = (this.clickCount != null ? this.clickCount : 0) + 1;
        if (link != null && !clickedLinks.contains(link)) {
            this.clickedLinks.add(link);
        }
    }

    public void markReplied(String sentiment) {
        this.status = EmailStatus.REPLIED.name();
        this.repliedAt = Instant.now();
        this.replySentiment = sentiment;
    }

    public void markBounced() {
        this.status = EmailStatus.BOUNCED.name();
    }

    public boolean isEngaged() {
        return getStatusEnum().isEngaged();
    }

    public boolean shouldStopSequence() {
        return getStatusEnum().shouldStopSequence();
    }
}
