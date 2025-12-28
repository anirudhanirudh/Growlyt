package com.growlyt.module.cro.dto;

import com.growlyt.module.cro.entity.ExperimentStatus;
import com.growlyt.module.cro.entity.ExperimentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for experiments.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Experiment details")
public class ExperimentResponse {

    @Schema(description = "Experiment ID")
    private UUID id;

    @Schema(description = "Organization ID")
    private UUID organizationId;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Experiment name")
    private String name;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Hypothesis being tested")
    private String hypothesis;

    @Schema(description = "Experiment type")
    private ExperimentType experimentType;

    @Schema(description = "Target pages for the experiment")
    private List<String> targetPages;

    @Schema(description = "Target element CSS selector")
    private String targetElement;

    @Schema(description = "Percentage of traffic to include")
    private Integer trafficAllocation;

    @Schema(description = "Current status")
    private ExperimentStatus status;

    @Schema(description = "Experiment start date")
    private Instant startDate;

    @Schema(description = "Experiment end date")
    private Instant endDate;

    @Schema(description = "Minimum sample size")
    private Integer minSampleSize;

    @Schema(description = "Required confidence level")
    private BigDecimal confidenceLevel;

    @Schema(description = "Primary metric to track")
    private String primaryMetric;

    @Schema(description = "Secondary metrics to track")
    private List<String> secondaryMetrics;

    @Schema(description = "Winning variant ID")
    private UUID winnerVariantId;

    @Schema(description = "Auto-declare winner")
    private Boolean autoWinner;

    @Schema(description = "Variants in this experiment")
    private List<ExperimentVariantResponse> variants;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Schema(description = "Created by user ID")
    private UUID createdBy;
}
