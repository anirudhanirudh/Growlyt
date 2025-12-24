package com.growlyt.module.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a subscription.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSubscriptionRequest {

    @NotBlank(message = "Tier is required")
    @Pattern(regexp = "^(STARTER|GROWTH|SCALE|ENTERPRISE)$", message = "Invalid subscription tier")
    private String tier;

    @NotBlank(message = "Payment method ID is required")
    private String paymentMethodId;

    @Pattern(regexp = "^(monthly|yearly)$", message = "Billing cycle must be 'monthly' or 'yearly'")
    private String billingCycle = "monthly";
}
