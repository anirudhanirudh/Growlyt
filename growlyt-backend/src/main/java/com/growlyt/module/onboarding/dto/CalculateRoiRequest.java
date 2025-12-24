package com.growlyt.module.onboarding.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for calculating ROI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculateRoiRequest {

    // Current State
    @DecimalMin(value = "0", message = "Monthly spend must be positive")
    private BigDecimal currentMonthlySpend;

    @Min(value = 0, message = "Monthly traffic must be positive")
    private Integer currentMonthlyTraffic;

    @Min(value = 0, message = "Monthly leads must be positive")
    private Integer currentMonthlyLeads;

    @DecimalMin(value = "0", message = "Conversion rate must be positive")
    private BigDecimal currentConversionRate;

    @DecimalMin(value = "0", message = "Average customer value must be positive")
    private BigDecimal averageCustomerValue;

    @DecimalMin(value = "0", message = "Customer lifetime value must be positive")
    private BigDecimal customerLifetimeValue;

    // Industry for benchmarks
    private UUID industryId;

    // Growlyt pricing tier
    @Builder.Default
    private String pricingTier = "GROWTH";
}
