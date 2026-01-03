package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for agency partner client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartnerClientResponse {

    private UUID id;
    private UUID agencyPartnerId;
    private UUID organizationId;
    private String organizationName;
    private String organizationSlug;
    private Instant addedAt;
    private UUID addedById;
    private String addedByName;
    private String planOverride;
    private BigDecimal monthlyRevenue;
    private BigDecimal totalRevenue;
    private BigDecimal commissionRateOverride;
    private BigDecimal effectiveCommissionRate;
    private String status;
    private Instant churnedAt;
    private String churnReason;
    private Instant createdAt;
}
