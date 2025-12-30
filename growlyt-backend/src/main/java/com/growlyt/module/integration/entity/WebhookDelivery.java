package com.growlyt.module.integration.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a webhook delivery attempt.
 */
@Entity
@Table(name = "webhook_deliveries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "webhook_id", nullable = false)
    private Webhook webhook;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "event_id", length = 100)
    private String eventId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> payload;

    @Column(name = "attempt_number")
    @Builder.Default
    private Integer attemptNumber = 1;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(name = "response_status_code")
    private Integer responseStatusCode;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Mark delivery as successful.
     */
    public void markSuccess(int statusCode, String responseBody, int responseTimeMs) {
        this.status = "success";
        this.responseStatusCode = statusCode;
        this.responseBody = truncateResponseBody(responseBody);
        this.responseTimeMs = responseTimeMs;
        this.deliveredAt = Instant.now();
        this.nextRetryAt = null;
    }

    /**
     * Mark delivery as failed.
     */
    public void markFailed(String errorMessage, Integer statusCode, int responseTimeMs) {
        this.status = "failed";
        this.errorMessage = errorMessage;
        this.responseStatusCode = statusCode;
        this.responseTimeMs = responseTimeMs;
    }

    /**
     * Schedule a retry.
     */
    public void scheduleRetry(Instant nextRetry) {
        this.status = "retrying";
        this.nextRetryAt = nextRetry;
        this.attemptNumber = (attemptNumber != null ? attemptNumber : 0) + 1;
    }

    /**
     * Check if should retry based on max attempts.
     */
    public boolean shouldRetry(int maxAttempts) {
        return attemptNumber != null && attemptNumber < maxAttempts;
    }

    /**
     * Check if delivery was successful.
     */
    public boolean isSuccessful() {
        return "success".equals(status);
    }

    /**
     * Truncate response body to prevent storing huge responses.
     */
    private String truncateResponseBody(String body) {
        if (body == null) {
            return null;
        }
        if (body.length() > 10000) {
            return body.substring(0, 10000) + "... [truncated]";
        }
        return body;
    }
}
