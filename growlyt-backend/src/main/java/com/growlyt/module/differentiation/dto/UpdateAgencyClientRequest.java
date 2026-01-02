package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for updating an agency client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAgencyClientRequest {

    private String planOverride;

    private BigDecimal monthlyRevenue;

    private BigDecimal commissionRateOverride;

    private String status;

    private String churnReason;
}
