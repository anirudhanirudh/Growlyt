package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.GoalStatus;
import com.growlyt.module.reporting.entity.GoalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for goal data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Goal response")
public class GoalResponse {

    @Schema(description = "Goal ID")
    private UUID id;

    @Schema(description = "Goal name")
    private String name;

    @Schema(description = "Goal description")
    private String description;

    @Schema(description = "Goal type")
    private GoalType goalType;

    @Schema(description = "Tracked metric")
    private String metric;

    @Schema(description = "Target value")
    private BigDecimal targetValue;

    @Schema(description = "Current value")
    private BigDecimal currentValue;

    @Schema(description = "Baseline value")
    private BigDecimal baselineValue;

    @Schema(description = "Start date")
    private LocalDate startDate;

    @Schema(description = "End date")
    private LocalDate endDate;

    @Schema(description = "Goal status")
    private GoalStatus status;

    @Schema(description = "Progress percentage (0-100)")
    private BigDecimal progressPercentage;

    @Schema(description = "Is on track to meet deadline")
    private Boolean isOnTrack;

    @Schema(description = "Projected completion date")
    private LocalDate projectedCompletionDate;

    @Schema(description = "Days remaining")
    private Integer daysRemaining;

    @Schema(description = "Value needed per day to achieve goal")
    private BigDecimal requiredDailyProgress;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Last updated timestamp")
    private Instant updatedAt;

    @Schema(description = "Progress history (if requested)")
    private List<GoalProgressPoint> progressHistory;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GoalProgressPoint {
        private LocalDate date;
        private BigDecimal value;
        private BigDecimal progressPercentage;
        private Boolean wasOnTrack;
    }
}
