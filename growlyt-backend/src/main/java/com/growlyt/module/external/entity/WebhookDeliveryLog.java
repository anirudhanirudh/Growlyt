package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a webhook delivery attempt log.
 * Tracks each attempt to deliver a webhook payload.
 */
@Entity
@Table(name = "webhook_delivery_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookDeliveryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "webhook_id", nullable = false)
    private CustomSiteWebhook webhook;

    // ========== Event Info ==========

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Type(JsonType.class)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    // ========== Delivery Status ==========

    @Column(length = 30)
    @Builder.Default
    private String status = "PENDING"; // PENDING, DELIVERED, FAILED, RETRYING

    @Column(name = "attempt_count")
    @Builder.Default
    private Integer attemptCount = 0;

    // ========== Response ==========

    @Column(name = "response_status_code")
    private Integer responseStatusCode;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    // ========== Error Info ==========

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    // ========== Timing ==========

    @Column(name = "scheduled_at")
    @Builder.Default
    private Instant scheduledAt = Instant.now();

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    // ========== Helper Methods ==========

    /**
     * Mark as delivered.
     */
    public void markDelivered(int statusCode, String body, int responseTimeMs) {
        this.status = "DELIVERED";
        this.responseStatusCode = statusCode;
        this.responseBody = body;
        this.responseTimeMs = responseTimeMs;
        this.deliveredAt = Instant.now();
        this.attemptCount = (this.attemptCount != null ? this.attemptCount : 0) + 1;
    }

    /**
     * Mark as failed.
     */
    public void markFailed(String error) {
        this.status = "FAILED";
        this.errorMessage = error;
        this.attemptCount = (this.attemptCount != null ? this.attemptCount : 0) + 1;
    }

    /**
     * Mark as retrying.
     */
    public void markRetrying(Instant nextRetry) {
        this.status = "RETRYING";
        this.nextRetryAt = nextRetry;
        this.attemptCount = (this.attemptCount != null ? this.attemptCount : 0) + 1;
    }

    /**
     * Check if should retry.
     */
    public boolean shouldRetry(int maxRetries) {
        return (attemptCount == null || attemptCount < maxRetries) &&
                !"DELIVERED".equals(status);
    }
}
