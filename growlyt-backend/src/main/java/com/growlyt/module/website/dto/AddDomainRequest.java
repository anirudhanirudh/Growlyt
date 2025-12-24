package com.growlyt.module.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for adding a custom domain.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddDomainRequest {

    @NotBlank(message = "Domain is required")
    @Pattern(
            regexp = "^([a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$",
            message = "Invalid domain format"
    )
    private String domain;

    /**
     * Whether to set this domain as the primary domain.
     */
    @Builder.Default
    private Boolean setPrimary = false;
}
