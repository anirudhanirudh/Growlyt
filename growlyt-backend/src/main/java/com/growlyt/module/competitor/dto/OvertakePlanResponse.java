package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.OvertakePlan;
import com.growlyt.module.competitor.entity.OvertakePlanStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for overtake plan.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Overtake plan response")
public class OvertakePlanResponse {

    @Schema(description = "Plan ID")
    private UUID id;

    @Schema(description = "Plan title")
    private String title;

    @Schema(description = "Plan description")
    private String description;

    @Schema(description = "Target competitor ID")
    private UUID competitorId;

    @Schema(description = "Target competitor name")
    private String competitorName;

    @Schema(description = "Current metrics comparison when plan was created")
    private Map<String, Object> currentComparison;

    @Schema(description = "Target metrics to achieve")
    private Map<String, Object> targetMetrics;

    @Schema(description = "Estimated timeline in weeks")
    private Integer estimatedTimelineWeeks;

    @Schema(description = "Target completion date")
    private LocalDate targetDate;

    @Schema(description = "Plan milestones")
    private List<Map<String, Object>> milestones;

    @Schema(description = "Action phases")
    private List<Map<String, Object>> actionPlan;

    @Schema(description = "Current status")
    private OvertakePlanStatus status;

    @Schema(description = "Progress percentage (0-100)")
    private Integer progressPercentage;

    @Schema(description = "Current milestone index")
    private Integer currentMilestoneIndex;

    @Schema(description = "Progress status (ahead, on_track, behind)")
    private String progressStatus;

    @Schema(description = "Current milestone")
    private Map<String, Object> currentMilestone;

    @Schema(description = "When plan was generated")
    private Instant generatedAt;

    @Schema(description = "When plan was started")
    private Instant startedAt;

    @Schema(description = "Last progress update")
    private Instant lastProgressUpdate;

    @Schema(description = "When plan was completed")
    private Instant completedAt;

    /**
     * Create from entity.
     */
    public static OvertakePlanResponse fromEntity(OvertakePlan plan) {
        OvertakePlanResponseBuilder builder = OvertakePlanResponse.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .description(plan.getDescription())
                .currentComparison(plan.getCurrentComparison())
                .targetMetrics(plan.getTargetMetrics())
                .estimatedTimelineWeeks(plan.getEstimatedTimelineWeeks())
                .targetDate(plan.getTargetDate())
                .milestones(plan.getMilestones())
                .actionPlan(plan.getActionPlan())
                .status(plan.getStatus())
                .progressPercentage(plan.getProgressPercentage())
                .currentMilestoneIndex(plan.getCurrentMilestoneIndex())
                .progressStatus(plan.getProgressStatus())
                .currentMilestone(plan.getCurrentMilestone())
                .generatedAt(plan.getGeneratedAt())
                .startedAt(plan.getStartedAt())
                .lastProgressUpdate(plan.getLastProgressUpdate())
                .completedAt(plan.getCompletedAt());

        if (plan.getCompetitor() != null) {
            builder.competitorId(plan.getCompetitor().getId())
                   .competitorName(plan.getCompetitor().getName());
        }

        return builder.build();
    }
}
