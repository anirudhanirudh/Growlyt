package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an action requested or executed by the AI assistant.
 */
@Entity
@Table(name = "assistant_actions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantAction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "message_id")
    private UUID messageId;

    @Column(name = "action_type", length = 100, nullable = false)
    private String actionType;

    @Column(name = "action_name", nullable = false)
    private String actionName;

    @Column(name = "action_description", columnDefinition = "TEXT", nullable = false)
    private String actionDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parameters", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private Map<String, Object> parameters = Map.of();

    @Column(name = "risk_level", length = 20)
    @Builder.Default
    private String riskLevel = "low"; // low, medium, high

    @Column(name = "requires_confirmation")
    @Builder.Default
    private Boolean requiresConfirmation = false;

    @Column(name = "status", length = 30)
    @Builder.Default
    private String status = "pending"; // pending, confirmed, executing, completed, failed, cancelled

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "result", columnDefinition = "jsonb")
    private Map<String, Object> result;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "confirmed_by")
    private UUID confirmedBy;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "executed_at")
    private Instant executedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "execution_time_ms")
    private Integer executionTimeMs;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if this action is pending.
     */
    public boolean isPending() {
        return "pending".equals(status);
    }

    /**
     * Check if this action has completed.
     */
    public boolean isCompleted() {
        return "completed".equals(status);
    }

    /**
     * Check if this action has failed.
     */
    public boolean isFailed() {
        return "failed".equals(status);
    }

    /**
     * Check if this is a low risk action.
     */
    public boolean isLowRisk() {
        return "low".equals(riskLevel);
    }

    /**
     * Check if this is a high risk action.
     */
    public boolean isHighRisk() {
        return "high".equals(riskLevel);
    }
}
