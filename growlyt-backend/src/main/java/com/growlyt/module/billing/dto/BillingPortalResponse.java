package com.growlyt.module.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Stripe billing portal URL.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingPortalResponse {

    private String url;
}
