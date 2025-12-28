package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.ExperimentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating experiments.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create experiment request")
public class CreateExperimentRequest {

    @NotNull(message = "Website ID is required")
    @Schema(description = "Website ID")
    private UUID websiteId;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be less than 255 characters")
    @Schema(description = "Experiment name")
    private String name;

    @Size(max = 2000, message = "Description must be less than 2000 characters")
    @Schema(description = "Description")
    private String description;

    @Size(max = 2000, message = "Hypothesis must be less than 2000 characters")
    @Schema(description = "Hypothesis being tested")
    private String hypothesis;

    @Schema(description = "Experiment type", defaultValue = "AB")
    private ExperimentType experimentType = ExperimentType.AB;

    @Schema(description = "Target pages for the experiment")
    private List<String> targetPages;

    @Size(max = 500, message = "Target element must be less than 500 characters")
    @Schema(description = "Target element CSS selector")
    private String targetElement;

    @Min(value = 1, message = "Traffic allocation must be at least 1%")
    @Max(value = 100, message = "Traffic allocation cannot exceed 100%")
    @Schema(description = "Percentage of traffic to include", defaultValue = "100")
    private Integer trafficAllocation = 100;

    @Schema(description = "Experiment start date")
    private Instant startDate;

    @Schema(description = "Experiment end date")
    private Instant endDate;

    @Min(value = 100, message = "Minimum sample size must be at least 100")
    @Schema(description = "Minimum sample size", defaultValue = "1000")
    private Integer minSampleSize = 1000;

    @DecimalMin(value = "0.8", message = "Confidence level must be at least 0.8")
    @DecimalMax(value = "0.99", message = "Confidence level cannot exceed 0.99")
    @Schema(description = "Required confidence level", defaultValue = "0.95")
    private BigDecimal confidenceLevel = new BigDecimal("0.95");

    @NotBlank(message = "Primary metric is required")
    @Schema(description = "Primary metric to track", defaultValue = "conversions")
    private String primaryMetric = "conversions";

    @Schema(description = "Secondary metrics to track")
    private List<String> secondaryMetrics;

    @Schema(description = "Auto-declare winner when significant", defaultValue = "false")
    private Boolean autoWinner = false;

    @NotNull(message = "At least 2 variants are required")
    @Size(min = 2, message = "At least 2 variants are required")
    @Valid
    @Schema(description = "Variants for this experiment")
    private List<CreateVariantRequest> variants;
}
