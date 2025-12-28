package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for experiment results.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Experiment result details")
public class ExperimentResultResponse {

    @Schema(description = "Result ID")
    private UUID id;

    @Schema(description = "Experiment ID")
    private UUID experimentId;

    @Schema(description = "Variant ID")
    private UUID variantId;

    @Schema(description = "Variant name")
    private String variantName;

    @Schema(description = "Is control variant")
    private Boolean isControl;

    @Schema(description = "Number of impressions")
    private Integer impressions;

    @Schema(description = "Number of conversions")
    private Integer conversions;

    @Schema(description = "Conversion rate")
    private BigDecimal conversionRate;

    @Schema(description = "Total revenue")
    private BigDecimal revenue;

    @Schema(description = "Average revenue per visitor")
    private BigDecimal avgRevenuePerVisitor;

    @Schema(description = "Statistical confidence")
    private BigDecimal confidence;

    @Schema(description = "Uplift vs control")
    private BigDecimal uplift;

    @Schema(description = "Is result statistically significant")
    private Boolean isSignificant;

    @Schema(description = "Is this the winner")
    private Boolean isWinner;

    @Schema(description = "Calculated timestamp")
    private Instant calculatedAt;
}
