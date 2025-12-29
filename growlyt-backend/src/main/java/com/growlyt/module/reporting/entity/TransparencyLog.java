package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Audit log explaining all automated actions with reasoning ("Why We Did This").
 */
@Entity
@Table(name = "transparency_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransparencyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "action_type", nullable = false, length = 100)
    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @Column(name = "action_title", nullable = false)
    private String actionTitle;

    @Column(name = "action_description", nullable = false, columnDefinition = "TEXT")
    private String actionDescription;

    @Column(name = "reasoning", nullable = false, columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "expected_outcome", columnDefinition = "TEXT")
    private String expectedOutcome;

    @Column(name = "actual_outcome", columnDefinition = "TEXT")
    private String actualOutcome;

    @Column(name = "outcome_status", length = 30)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OutcomeStatus outcomeStatus = OutcomeStatus.PENDING;

    @Column(name = "outcome_measured_at")
    private Instant outcomeMeasuredAt;

    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType;

    @Column(name = "related_entity_id")
    private UUID relatedEntityId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "data_points", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> dataPoints = Map.of();

    @Column(name = "performed_at")
    @Builder.Default
    private Instant performedAt = Instant.now();

    @Column(name = "created_by", length = 50)
    @Builder.Default
    private String createdBy = "system";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();
}
