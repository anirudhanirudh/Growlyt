package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Email send tracking entity.
 */
@Entity
@Table(name = "email_sends")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailSend {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "lead_id", nullable = false)
    private UUID leadId;

    @Column(name = "template_id")
    private UUID templateId;

    @Column(name = "sequence_id")
    private UUID sequenceId;

    @Column(name = "step_id")
    private UUID stepId;

    @Column(name = "to_email", nullable = false)
    private String toEmail;

    @Column(nullable = false)
    private String subject;

    @Column(name = "from_email")
    private String fromEmail;

    @Column(name = "from_name")
    private String fromName;

    @Column(name = "reply_to")
    private String replyTo;

    @Column(name = "html_content", columnDefinition = "text")
    private String htmlContent;

    @Column(name = "text_content", columnDefinition = "text")
    private String textContent;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EmailSendStatus status = EmailSendStatus.PENDING;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "opened_at")
    private Instant openedAt;

    @Column(name = "clicked_at")
    private Instant clickedAt;

    @Column(name = "bounced_at")
    private Instant bouncedAt;

    @Column(name = "failed_at")
    private Instant failedAt;

    @Column(name = "open_count")
    @Builder.Default
    private Integer openCount = 0;

    @Column(name = "click_count")
    @Builder.Default
    private Integer clickCount = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "clicked_links", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> clickedLinks = new ArrayList<>();

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    private String provider;

    @Column(name = "provider_id")
    private String providerId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "provider_response", columnDefinition = "jsonb")
    private Map<String, Object> providerResponse;

    @Column(name = "tracking_id")
    @Builder.Default
    private UUID trackingId = UUID.randomUUID();

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        if (trackingId == null) {
            trackingId = UUID.randomUUID();
        }
    }

    /**
     * Record email sent.
     */
    public void markSent() {
        this.status = EmailSendStatus.SENT;
        this.sentAt = Instant.now();
    }

    /**
     * Record email delivered.
     */
    public void markDelivered() {
        this.status = EmailSendStatus.DELIVERED;
        this.deliveredAt = Instant.now();
    }

    /**
     * Record email opened.
     */
    public void recordOpen() {
        if (this.openedAt == null) {
            this.openedAt = Instant.now();
        }
        this.status = EmailSendStatus.OPENED;
        this.openCount = (this.openCount != null ? this.openCount : 0) + 1;
    }

    /**
     * Record link click.
     */
    public void recordClick(String url) {
        if (this.clickedAt == null) {
            this.clickedAt = Instant.now();
        }
        this.status = EmailSendStatus.CLICKED;
        this.clickCount = (this.clickCount != null ? this.clickCount : 0) + 1;

        if (this.clickedLinks == null) {
            this.clickedLinks = new ArrayList<>();
        }
        Map<String, Object> click = new HashMap<>();
        click.put("url", url);
        click.put("timestamp", Instant.now().toString());
        this.clickedLinks.add(click);
    }

    /**
     * Record bounce.
     */
    public void markBounced(String reason) {
        this.status = EmailSendStatus.BOUNCED;
        this.bouncedAt = Instant.now();
        this.errorMessage = reason;
    }

    /**
     * Record failure.
     */
    public void markFailed(String reason) {
        this.status = EmailSendStatus.FAILED;
        this.failedAt = Instant.now();
        this.errorMessage = reason;
    }
}
