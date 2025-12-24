package com.growlyt.module.billing.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a subscription.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSubscriptionRequest {

    @Pattern(regexp = "^(STARTER|GROWTH|SCALE|ENTERPRISE)$", message = "Invalid subscription tier")
    private String tier;

    @Pattern(regexp = "^(monthly|yearly)$", message = "Billing cycle must be 'monthly' or 'yearly'")
    private String billingCycle;
}
