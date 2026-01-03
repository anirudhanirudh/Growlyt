package com.growlyt.module.agency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for verifying domain.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyDomainRequest {

    @NotBlank(message = "Domain type is required")
    @Pattern(regexp = "^(custom_domain|email_domain)$", message = "Domain type must be custom_domain or email_domain")
    private String domainType;

    @NotBlank(message = "Domain is required")
    @Pattern(regexp = "^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*$",
             message = "Domain must be a valid domain name")
    private String domain;
}
