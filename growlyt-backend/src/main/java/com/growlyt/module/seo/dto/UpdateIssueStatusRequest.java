package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.SeoIssueStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateIssueStatusRequest {
    @NotNull(message = "Status is required")
    private SeoIssueStatus status;

    private String notes;
}
