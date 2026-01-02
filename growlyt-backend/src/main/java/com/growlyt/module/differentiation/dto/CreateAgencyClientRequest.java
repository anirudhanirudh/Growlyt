package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating an agency client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAgencyClientRequest {

    @NotBlank(message = "Organization name is required")
    private String organizationName;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Admin email must be valid")
    private String adminEmail;

    private String adminName;

    private String planOverride;

    private BigDecimal monthlyRevenue;

    private BigDecimal commissionRateOverride;

    private Boolean sendWelcomeEmail;
}
