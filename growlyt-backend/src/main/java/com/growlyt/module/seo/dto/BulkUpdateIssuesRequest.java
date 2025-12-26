package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.SeoIssueStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class BulkUpdateIssuesRequest {
    @NotEmpty(message = "Issue IDs are required")
    private List<UUID> issueIds;

    @NotNull(message = "Status is required")
    private SeoIssueStatus status;

    private String notes;
}
