package com.growlyt.module.differentiation.dto;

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
 * Response DTO for agency partner commission.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartnerCommissionResponse {

    private UUID id;
    private UUID agencyPartnerId;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal grossRevenue;
    private BigDecimal commissionRate;
    private BigDecimal commissionAmount;
    private BigDecimal adjustments;
    private BigDecimal netPayout;
    private String status;
    private Instant paidAt;
    private String paymentReference;
    private String paymentMethod;
    private List<Map<String, Object>> clientBreakdown;
    private Instant createdAt;
}
