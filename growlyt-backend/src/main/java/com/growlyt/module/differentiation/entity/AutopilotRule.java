package com.growlyt.module.differentiation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Conditional rules for autopilot execution.
 */
@Entity
@Table(name = "autopilot_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutopilotRule {

    public enum ConditionType {
        KEYWORD_GAP, COMPETITOR_CONTENT, TRENDING, SEASONAL
    }

    public enum ActionType {
        GENERATE_ARTICLE, GENERATE_BRIEF, ALERT, SKIP
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autopilot_config_id", nullable = false)
    private AutopilotConfig autopilotConfig;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "condition_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ConditionType conditionType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "condition_config", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> conditionConfig;

    @Column(name = "action_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "action_config", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> actionConfig;

    @Column
    @Builder.Default
    private Integer priority = 100;

    @Column(name = "is_enabled")
    @Builder.Default
    private Boolean isEnabled = true;

    @Column(name = "times_triggered")
    @Builder.Default
    private Integer timesTriggered = 0;

    @Column(name = "last_triggered_at")
    private Instant lastTriggeredAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    public void markTriggered() {
        this.timesTriggered++;
        this.lastTriggeredAt = Instant.now();
    }
}
