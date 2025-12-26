package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.CrawlStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class SeoAuditResponse {
    private UUID id;
    private UUID websiteId;
    private String auditType;
    private String triggerType;

    // Scores
    private Integer overallScore;
    private Integer technicalScore;
    private Integer contentScore;
    private Integer performanceScore;
    private Integer mobileScore;
    private Integer securityScore;

    // Stats
    private Integer pagesCrawled;
    private Integer pagesWithIssues;
    private Integer totalIssues;
    private Integer criticalIssues;
    private Integer highIssues;
    private Integer mediumIssues;
    private Integer lowIssues;

    // Results
    private Map<String, Object> summary;

    // Status
    private CrawlStatus status;
    private Instant startedAt;
    private Instant completedAt;
    private String errorMessage;
    private Integer processingTimeMs;

    private Instant createdAt;
}
