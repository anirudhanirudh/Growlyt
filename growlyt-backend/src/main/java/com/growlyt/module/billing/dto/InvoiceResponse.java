package com.growlyt.module.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for invoice details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {

    private UUID id;
    private String stripeInvoiceId;
    private String number;
    private String status;
    private Integer amountDue;
    private Integer amountPaid;
    private String currency;
    private String description;
    private String hostedInvoiceUrl;
    private String pdfUrl;
    private Instant periodStart;
    private Instant periodEnd;
    private Instant createdAt;
    private Instant paidAt;
    private List<LineItem> lineItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LineItem {
        private String description;
        private Integer amount;
        private Integer quantity;
    }
}
