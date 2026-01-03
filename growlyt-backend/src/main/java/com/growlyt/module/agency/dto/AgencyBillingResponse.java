package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for agency billing.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyBillingResponse {

    private UUID id;
    private LocalDate billingMonth;
    private BigDecimal wholesaleAmount;
    private BigDecimal retailAmount;
    private BigDecimal marginAmount;
    private BigDecimal marginPercent;
    private String status;
    private LocalDate dueDate;
    private Instant paidAt;
    private String stripeInvoiceId;
    private List<ClientBilling> clientBreakdown;
    private String notes;
    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientBilling {
        private UUID clientId;
        private String clientName;
        private String plan;
        private BigDecimal wholesalePrice;
        private BigDecimal retailPrice;
        private BigDecimal margin;
    }
}
