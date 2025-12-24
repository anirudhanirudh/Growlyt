package com.growlyt.module.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Response DTO for subscription details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private String id;
    private String tier;
    private String status;
    private Instant currentPeriodStart;
    private Instant currentPeriodEnd;
    private boolean cancelAtPeriodEnd;
    private Integer priceMonthly;
    private String currency;
    private PaymentMethodInfo paymentMethod;
    private UsageInfo usage;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentMethodInfo {
        private String type;
        private String last4;
        private String brand;
        private Integer expMonth;
        private Integer expYear;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageInfo {
        private UsageMetric pageViews;
        private UsageMetric articles;
        private UsageMetric leads;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsageMetric {
        private Long used;
        private Long limit;
    }
}
