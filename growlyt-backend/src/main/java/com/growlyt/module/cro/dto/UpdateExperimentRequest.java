package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Request DTO for updating experiments.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update experiment request")
public class UpdateExperimentRequest {

    @Size(max = 255, message = "Name must be less than 255 characters")
    @Schema(description = "Experiment name")
    private String name;

    @Size(max = 2000, message = "Description must be less than 2000 characters")
    @Schema(description = "Description")
    private String description;

    @Size(max = 2000, message = "Hypothesis must be less than 2000 characters")
    @Schema(description = "Hypothesis being tested")
    private String hypothesis;

    @Schema(description = "Target pages for the experiment")
    private List<String> targetPages;

    @Size(max = 500, message = "Target element must be less than 500 characters")
    @Schema(description = "Target element CSS selector")
    private String targetElement;

    @Min(value = 1, message = "Traffic allocation must be at least 1%")
    @Max(value = 100, message = "Traffic allocation cannot exceed 100%")
    @Schema(description = "Percentage of traffic to include")
    private Integer trafficAllocation;

    @Schema(description = "Experiment end date")
    private Instant endDate;

    @Min(value = 100, message = "Minimum sample size must be at least 100")
    @Schema(description = "Minimum sample size")
    private Integer minSampleSize;

    @DecimalMin(value = "0.8", message = "Confidence level must be at least 0.8")
    @DecimalMax(value = "0.99", message = "Confidence level cannot exceed 0.99")
    @Schema(description = "Required confidence level")
    private BigDecimal confidenceLevel;

    @Schema(description = "Secondary metrics to track")
    private List<String> secondaryMetrics;

    @Schema(description = "Auto-declare winner when significant")
    private Boolean autoWinner;
}
