package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class SeoHealthResponse {
    private UUID websiteId;

    // Current Scores
    private Integer overallScore;
    private Integer technicalScore;
    private Integer contentScore;
    private Integer performanceScore;
    private Integer mobileScore;
    private Integer securityScore;

    // Score changes (compared to last audit)
    private Integer overallScoreChange;
    private Integer technicalScoreChange;
    private Integer contentScoreChange;
    private Integer performanceScoreChange;
    private Integer mobileScoreChange;
    private Integer securityScoreChange;

    // Issue Summary
    private IssueSummary issueSummary;

    // Category Breakdown
    private List<CategoryScore> categoryBreakdown;

    // Top Issues
    private List<SeoIssueResponse> topIssues;

    // Core Web Vitals Summary
    private CoreWebVitalsSummary coreWebVitals;

    // Index Status Summary
    private IndexSummary indexStatus;

    // Last Audit Info
    private Instant lastAuditAt;
    private String lastAuditStatus;

    @Data
    @Builder
    public static class IssueSummary {
        private Long total;
        private Long critical;
        private Long high;
        private Long medium;
        private Long low;
        private Long fixed;
        private Long autoFixable;
    }

    @Data
    @Builder
    public static class CategoryScore {
        private String category;
        private Integer score;
        private Long issueCount;
    }

    @Data
    @Builder
    public static class CoreWebVitalsSummary {
        private String overallRating;
        private String lcpRating;
        private String fidRating;
        private String clsRating;
        private String inpRating;
    }

    @Data
    @Builder
    public static class IndexSummary {
        private Long totalPages;
        private Long indexedPages;
        private Long notIndexedPages;
        private Double indexRate;
    }
}
