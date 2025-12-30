package com.growlyt.module.integration.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Entity representing a webhook configuration.
 */
@Entity
@Table(name = "webhooks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Webhook {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 2000)
    private String url;

    @Column(length = 255)
    private String secret;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<String> events = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> headers = new HashMap<>();

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 3;

    @Column(name = "timeout_seconds")
    @Builder.Default
    private Integer timeoutSeconds = 30;

    @Column(name = "consecutive_failures")
    @Builder.Default
    private Integer consecutiveFailures = 0;

    @Column(name = "last_triggered_at")
    private Instant lastTriggeredAt;

    @Column(name = "last_success_at")
    private Instant lastSuccessAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if the webhook is subscribed to a specific event.
     */
    public boolean isSubscribedToEvent(String eventType) {
        if (events == null) {
            return false;
        }
        // Check exact match or wildcard match (e.g., lead.* matches lead.created)
        return events.stream().anyMatch(e ->
            e.equals(eventType) ||
            (e.endsWith(".*") && eventType.startsWith(e.substring(0, e.length() - 1)))
        );
    }

    /**
     * Record a successful delivery.
     */
    public void recordSuccess() {
        this.lastTriggeredAt = Instant.now();
        this.lastSuccessAt = Instant.now();
        this.consecutiveFailures = 0;
    }

    /**
     * Record a failed delivery.
     */
    public void recordFailure() {
        this.lastTriggeredAt = Instant.now();
        this.consecutiveFailures = (consecutiveFailures != null ? consecutiveFailures : 0) + 1;

        // Auto-disable after 10 consecutive failures
        if (consecutiveFailures >= 10) {
            this.isActive = false;
        }
    }

    /**
     * Check if the webhook should be disabled due to failures.
     */
    public boolean shouldBeDisabled() {
        return consecutiveFailures != null && consecutiveFailures >= 10;
    }
}
