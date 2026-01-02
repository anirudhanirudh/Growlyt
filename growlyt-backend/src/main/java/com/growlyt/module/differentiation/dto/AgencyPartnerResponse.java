package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for agency partner.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyPartnerResponse {

    private UUID id;
    private String companyName;
    private String contactName;
    private String email;
    private String phone;
    private String website;

    // Address
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String postalCode;

    // Tier & Commission
    private String tier;
    private String commissionType;
    private BigDecimal commissionRate;

    // White Label
    private Boolean whiteLabelEnabled;
    private UUID whiteLabelConfigId;

    // Limits
    private Integer maxClients;

    // Stats
    private Integer totalClients;
    private BigDecimal totalRevenueGenerated;
    private BigDecimal totalCommissionEarned;
    private BigDecimal totalCommissionPaid;
    private BigDecimal pendingCommission;

    // Status
    private String status;
    private Instant approvedAt;
    private UUID approvedById;
    private String approvedByName;

    private Instant createdAt;
    private Instant updatedAt;
}
