package com.growlyt.module.billing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for adding a payment method.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddPaymentMethodRequest {

    @NotBlank(message = "Payment method ID is required")
    private String paymentMethodId;

    private boolean setAsDefault = true;
}
