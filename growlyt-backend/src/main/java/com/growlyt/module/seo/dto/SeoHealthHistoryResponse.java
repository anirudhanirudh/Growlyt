package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class SeoHealthHistoryResponse {
    private UUID id;
    private UUID websiteId;
    private LocalDate recordedDate;

    // Scores
    private Integer overallScore;
    private Integer technicalScore;
    private Integer contentScore;
    private Integer performanceScore;
    private Integer mobileScore;
    private Integer securityScore;

    // Issue Counts
    private Integer criticalIssues;
    private Integer highIssues;
    private Integer mediumIssues;
    private Integer lowIssues;

    // Pages
    private Integer totalPages;
    private Integer indexedPages;
}
