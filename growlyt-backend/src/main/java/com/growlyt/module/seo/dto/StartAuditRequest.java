package com.growlyt.module.seo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class StartAuditRequest {
    @NotNull(message = "Website ID is required")
    private UUID websiteId;

    private String auditType = "FULL"; // FULL, QUICK

    private Integer maxPages = 100;

    private Boolean includeScreenshots = false;

    private Boolean checkExternalLinks = true;
}
