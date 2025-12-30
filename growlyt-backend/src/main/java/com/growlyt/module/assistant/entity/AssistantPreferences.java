package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing user preferences for AI assistant behavior.
 */
@Entity
@Table(name = "assistant_preferences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "response_style", length = 30)
    @Builder.Default
    private String responseStyle = "balanced"; // concise, balanced, detailed

    @Column(name = "tone", length = 30)
    @Builder.Default
    private String tone = "professional"; // casual, professional, formal

    @Column(name = "auto_confirm_low_risk")
    @Builder.Default
    private Boolean autoConfirmLowRisk = false;

    @Column(name = "show_reasoning")
    @Builder.Default
    private Boolean showReasoning = true;

    @Column(name = "show_token_usage")
    @Builder.Default
    private Boolean showTokenUsage = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_metrics", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> preferredMetrics = List.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "notification_triggers", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> notificationTriggers = List.of();

    @Column(name = "default_date_range", length = 30)
    @Builder.Default
    private String defaultDateRange = "last_30_days";

    @Column(name = "language", length = 10)
    @Builder.Default
    private String language = "en";

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Create default preferences for a user.
     */
    public static AssistantPreferences createDefault(UUID userId, UUID organizationId) {
        return AssistantPreferences.builder()
                .userId(userId)
                .organizationId(organizationId)
                .responseStyle("balanced")
                .tone("professional")
                .autoConfirmLowRisk(false)
                .showReasoning(true)
                .showTokenUsage(false)
                .preferredMetrics(List.of("organic_traffic", "keyword_rankings", "leads"))
                .notificationTriggers(List.of("ranking_change", "goal_progress"))
                .defaultDateRange("last_30_days")
                .language("en")
                .build();
    }
}
