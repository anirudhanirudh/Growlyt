package com.growlyt.module.onboarding.dto;

import com.growlyt.module.onboarding.entity.AuditType;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for running a marketing audit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunAuditRequest {

    @NotBlank(message = "URL is required")
    private String url;

    @Builder.Default
    private AuditType auditType = AuditType.FULL;

    @Builder.Default
    private boolean useCache = true;
}
