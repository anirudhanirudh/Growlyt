package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Nurture sequence step entity.
 */
@Entity
@Table(name = "nurture_steps", uniqueConstraints = {
    @UniqueConstraint(name = "uk_nurture_steps_sequence_number", columnNames = {"sequence_id", "step_number"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NurtureStep {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "sequence_id", nullable = false)
    private UUID sequenceId;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "step_type", nullable = false)
    private StepType stepType;

    private String name;

    @Column(name = "delay_days")
    @Builder.Default
    private Integer delayDays = 0;

    @Column(name = "delay_hours")
    @Builder.Default
    private Integer delayHours = 0;

    // Email fields
    @Column(name = "email_template_id")
    private UUID emailTemplateId;

    @Column(name = "email_subject")
    private String emailSubject;

    @Column(name = "email_preview_text")
    private String emailPreviewText;

    @Column(name = "email_content", columnDefinition = "text")
    private String emailContent;

    // Condition fields
    @Enumerated(EnumType.STRING)
    @Column(name = "condition_type")
    private ConditionType conditionType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "condition_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> conditionConfig = new HashMap<>();

    @Column(name = "true_next_step")
    private Integer trueNextStep;

    @Column(name = "false_next_step")
    private Integer falseNextStep;

    // Action fields
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type")
    private ActionType actionType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "action_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> actionConfig = new HashMap<>();

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Get total delay in hours.
     */
    public int getTotalDelayHours() {
        int days = delayDays != null ? delayDays : 0;
        int hours = delayHours != null ? delayHours : 0;
        return (days * 24) + hours;
    }
}
