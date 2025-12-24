package com.growlyt.module.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for DNS verification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyDnsRequest {

    /**
     * If true, force re-verification even if already verified.
     */
    @Builder.Default
    private Boolean force = false;
}
