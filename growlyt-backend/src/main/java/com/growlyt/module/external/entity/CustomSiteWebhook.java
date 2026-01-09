package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing webhook configuration for custom-built websites.
 * Used to push content to websites that implement their own receiving endpoint.
 */
@Entity
@Table(name = "custom_site_webhooks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomSiteWebhook {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_site_id", nullable = false)
    private ExternalSite externalSite;

    // ========== Webhook Configuration ==========

    @Column(name = "webhook_url", nullable = false, columnDefinition = "TEXT")
    private String webhookUrl;

    @Column(name = "webhook_secret", nullable = false)
    private String webhookSecret;

    // ========== Events to Send ==========

    @Column(columnDefinition = "TEXT[]")
    @Builder.Default
    private String[] events = new String[]{"content.publish", "content.update", "content.delete"};

    // ========== Retry Configuration ==========

    @Column(name = "max_retries")
    @Builder.Default
    private Integer maxRetries = 5;

    @Column(name = "retry_interval_seconds")
    @Builder.Default
    private Integer retryIntervalSeconds = 60;

    // ========== Status ==========

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_triggered_at")
    private Instant lastTriggeredAt;

    @Column(name = "last_success_at")
    private Instant lastSuccessAt;

    @Column(name = "last_failure_at")
    private Instant lastFailureAt;

    @Column(name = "failure_count")
    @Builder.Default
    private Integer failureCount = 0;

    // ========== Metadata ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> headers = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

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
     * Check if webhook is healthy (no recent failures).
     */
    public boolean isHealthy() {
        return Boolean.TRUE.equals(isActive) && (failureCount == null || failureCount < 5);
    }

    /**
     * Record a successful delivery.
     */
    public void recordSuccess() {
        this.lastSuccessAt = Instant.now();
        this.lastTriggeredAt = Instant.now();
        this.failureCount = 0;
    }

    /**
     * Record a failed delivery.
     */
    public void recordFailure() {
        this.lastFailureAt = Instant.now();
        this.lastTriggeredAt = Instant.now();
        this.failureCount = (this.failureCount != null ? this.failureCount : 0) + 1;
    }

    /**
     * Generate a new webhook secret.
     */
    public void regenerateSecret() {
        this.webhookSecret = UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Check if an event type is enabled.
     */
    public boolean isEventEnabled(String eventType) {
        if (events == null) {
            return false;
        }
        for (String event : events) {
            if (event.equals(eventType)) {
                return true;
            }
        }
        return false;
    }
}
