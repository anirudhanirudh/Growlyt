package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Business goals with progress tracking.
 */
@Entity
@Table(name = "goals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "goal_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private GoalType goalType;

    @Column(name = "metric", nullable = false, length = 100)
    private String metric;

    @Column(name = "target_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal targetValue;

    @Column(name = "current_value", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal currentValue = BigDecimal.ZERO;

    @Column(name = "baseline_value", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal baselineValue = BigDecimal.ZERO;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "status", length = 30)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private GoalStatus status = GoalStatus.ACTIVE;

    @Column(name = "progress_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal progressPercentage = BigDecimal.ZERO;

    @Column(name = "is_on_track")
    @Builder.Default
    private Boolean isOnTrack = true;

    @Column(name = "projected_completion_date")
    private LocalDate projectedCompletionDate;

    @Column(name = "achieved_at")
    private Instant achievedAt;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Column(name = "created_by")
    private UUID createdBy;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Calculate progress percentage based on current vs target value.
     */
    public void calculateProgress() {
        if (targetValue != null && targetValue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal progress = currentValue.subtract(baselineValue)
                    .divide(targetValue.subtract(baselineValue), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            this.progressPercentage = progress.min(BigDecimal.valueOf(100)).max(BigDecimal.ZERO);
        }
    }

    /**
     * Check if goal has been achieved.
     */
    public boolean isAchieved() {
        return currentValue != null && targetValue != null &&
               currentValue.compareTo(targetValue) >= 0;
    }
}
