package com.growlyt.module.reporting.dto;

import com.growlyt.module.reporting.entity.GoalType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for creating or updating a goal.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Goal creation/update request")
public class GoalRequest {

    @NotBlank(message = "Goal name is required")
    @Schema(description = "Goal name", example = "Increase Monthly Traffic")
    private String name;

    @Schema(description = "Goal description", example = "Increase monthly unique visitors by 50%")
    private String description;

    @NotNull(message = "Goal type is required")
    @Schema(description = "Goal type", example = "TRAFFIC")
    private GoalType goalType;

    @NotBlank(message = "Metric is required")
    @Schema(description = "Specific metric to track", example = "unique_visitors")
    private String metric;

    @NotNull(message = "Target value is required")
    @Positive(message = "Target value must be positive")
    @Schema(description = "Target value to achieve", example = "10000")
    private BigDecimal targetValue;

    @Schema(description = "Starting baseline value", example = "6500")
    private BigDecimal baselineValue;

    @NotNull(message = "Start date is required")
    @Schema(description = "Goal start date", example = "2024-01-01")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Schema(description = "Goal end date", example = "2024-03-31")
    private LocalDate endDate;
}
