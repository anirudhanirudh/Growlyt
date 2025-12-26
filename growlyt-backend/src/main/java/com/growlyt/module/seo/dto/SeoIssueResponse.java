package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.SeoIssueSeverity;
import com.growlyt.module.seo.entity.SeoIssueStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class SeoIssueResponse {
    private UUID id;
    private UUID websiteId;
    private UUID auditId;
    private UUID pageId;

    private String issueType;
    private String category;
    private SeoIssueSeverity severity;
    private String title;
    private String description;

    private String affectedUrl;
    private String affectedElement;

    private String recommendation;
    private Boolean autoFixable;
    private String fixEffort;
    private String fixImpact;

    private SeoIssueStatus status;
    private Instant fixedAt;
    private String fixedByName;
    private String fixNotes;

    private Instant firstDetectedAt;
    private Instant lastDetectedAt;
    private Integer occurrences;

    private Instant createdAt;
    private Instant updatedAt;
}
