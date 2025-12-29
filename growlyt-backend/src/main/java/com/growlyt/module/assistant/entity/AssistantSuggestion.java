package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a proactive AI suggestion.
 */
@Entity
@Table(name = "assistant_suggestions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "suggestion_type", length = 50, nullable = false)
    private String suggestionType; // insight, recommendation, alert, reminder

    @Column(name = "category", length = 50, nullable = false)
    private String category; // seo, content, leads, traffic, competitor

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 50;

    @Column(name = "trigger_type", length = 100)
    private String triggerType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "trigger_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> triggerData = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "suggested_actions", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> suggestedActions = List.of();

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "pending"; // pending, shown, acted, dismissed

    @Column(name = "shown_at")
    private Instant shownAt;

    @Column(name = "acted_at")
    private Instant actedAt;

    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    @Column(name = "dismissed_by")
    private UUID dismissedBy;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType;

    @Column(name = "related_entity_id")
    private UUID relatedEntityId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if this suggestion is pending.
     */
    public boolean isPending() {
        return "pending".equals(status);
    }

    /**
     * Check if this suggestion has expired.
     */
    public boolean isExpired() {
        if (expiresAt == null) return false;
        return Instant.now().isAfter(expiresAt);
    }

    /**
     * Check if this is a high priority suggestion.
     */
    public boolean isHighPriority() {
        return priority != null && priority >= 75;
    }

    /**
     * Check if this is an alert.
     */
    public boolean isAlert() {
        return "alert".equals(suggestionType);
    }

    /**
     * Mark this suggestion as shown.
     */
    public void markShown() {
        this.status = "shown";
        this.shownAt = Instant.now();
    }

    /**
     * Mark this suggestion as acted upon.
     */
    public void markActed() {
        this.status = "acted";
        this.actedAt = Instant.now();
    }

    /**
     * Dismiss this suggestion.
     */
    public void dismiss(UUID userId) {
        this.status = "dismissed";
        this.dismissedAt = Instant.now();
        this.dismissedBy = userId;
    }
}
