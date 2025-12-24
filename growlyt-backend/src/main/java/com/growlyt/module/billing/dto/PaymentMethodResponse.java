package com.growlyt.module.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for payment method details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodResponse {

    private String id;
    private String type;
    private boolean isDefault;
    private CardInfo card;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardInfo {
        private String brand;
        private String last4;
        private Integer expMonth;
        private Integer expYear;
        private String funding;
    }
}
