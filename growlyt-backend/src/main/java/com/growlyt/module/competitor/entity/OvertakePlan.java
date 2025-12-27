package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Entity representing a plan to overtake a competitor.
 */
@Entity
@Table(name = "overtake_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OvertakePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Type(JsonType.class)
    @Column(name = "current_comparison", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> currentComparison;

    @Type(JsonType.class)
    @Column(name = "target_metrics", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> targetMetrics;

    @Column(name = "estimated_timeline_weeks")
    private Integer estimatedTimelineWeeks;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Type(JsonType.class)
    @Column(name = "milestones", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> milestones = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "action_plan", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> actionPlan = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "overtake_plan_status")
    @Builder.Default
    private OvertakePlanStatus status = OvertakePlanStatus.DRAFT;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @Column(name = "current_milestone_index")
    @Builder.Default
    private Integer currentMilestoneIndex = 0;

    @Column(name = "generated_at")
    @Builder.Default
    private Instant generatedAt = Instant.now();

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "paused_at")
    private Instant pausedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "abandoned_at")
    private Instant abandonedAt;

    @Column(name = "last_progress_update")
    private Instant lastProgressUpdate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activated_by")
    private User activatedBy;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    /**
     * Activate the plan.
     */
    public void activate(User user) {
        this.status = OvertakePlanStatus.ACTIVE;
        this.startedAt = Instant.now();
        this.activatedBy = user;

        // Calculate target date if not set
        if (targetDate == null && estimatedTimelineWeeks != null) {
            this.targetDate = LocalDate.now().plusWeeks(estimatedTimelineWeeks);
        }
    }

    /**
     * Pause the plan.
     */
    public void pause() {
        this.status = OvertakePlanStatus.PAUSED;
        this.pausedAt = Instant.now();
    }

    /**
     * Resume the plan.
     */
    public void resume() {
        this.status = OvertakePlanStatus.ACTIVE;
    }

    /**
     * Complete the plan.
     */
    public void complete() {
        this.status = OvertakePlanStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.progressPercentage = 100;
    }

    /**
     * Abandon the plan.
     */
    public void abandon() {
        this.status = OvertakePlanStatus.ABANDONED;
        this.abandonedAt = Instant.now();
    }

    /**
     * Update progress.
     */
    public void updateProgress(int percentage) {
        this.progressPercentage = Math.min(100, Math.max(0, percentage));
        this.lastProgressUpdate = Instant.now();

        if (this.progressPercentage >= 100) {
            complete();
        }
    }

    /**
     * Complete current milestone and move to next.
     */
    public void completeMilestone() {
        if (milestones != null && currentMilestoneIndex < milestones.size()) {
            Map<String, Object> milestone = milestones.get(currentMilestoneIndex);
            milestone.put("completed", true);
            milestone.put("completedAt", Instant.now().toString());

            currentMilestoneIndex++;
            lastProgressUpdate = Instant.now();

            // Update progress percentage based on milestones
            int completedCount = (int) milestones.stream()
                .filter(m -> Boolean.TRUE.equals(m.get("completed")))
                .count();
            updateProgress((completedCount * 100) / milestones.size());
        }
    }

    /**
     * Get current milestone.
     */
    public Map<String, Object> getCurrentMilestone() {
        if (milestones == null || currentMilestoneIndex >= milestones.size()) {
            return null;
        }
        return milestones.get(currentMilestoneIndex);
    }

    /**
     * Check if plan is on track based on progress vs time.
     */
    public String getProgressStatus() {
        if (status != OvertakePlanStatus.ACTIVE || startedAt == null || estimatedTimelineWeeks == null) {
            return "unknown";
        }

        long daysElapsed = java.time.Duration.between(startedAt, Instant.now()).toDays();
        long totalDays = estimatedTimelineWeeks * 7L;
        int expectedProgress = (int) ((daysElapsed * 100) / totalDays);

        if (progressPercentage >= expectedProgress + 10) {
            return "ahead";
        } else if (progressPercentage >= expectedProgress - 10) {
            return "on_track";
        } else {
            return "behind";
        }
    }

    /**
     * Add a milestone.
     */
    public void addMilestone(int week, String goal, Map<String, Object> metrics) {
        Map<String, Object> milestone = new HashMap<>();
        milestone.put("week", week);
        milestone.put("goal", goal);
        milestone.put("metrics", metrics);
        milestone.put("completed", false);
        this.milestones.add(milestone);
    }

    /**
     * Add an action phase.
     */
    public void addActionPhase(int phase, String title, String duration, List<String> actions) {
        Map<String, Object> actionPhase = new HashMap<>();
        actionPhase.put("phase", phase);
        actionPhase.put("title", title);
        actionPhase.put("duration", duration);
        actionPhase.put("actions", actions);
        this.actionPlan.add(actionPhase);
    }
}
