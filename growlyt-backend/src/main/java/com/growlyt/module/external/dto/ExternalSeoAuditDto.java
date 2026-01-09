package com.growlyt.module.external.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for External SEO Audit API operations.
 */
public class ExternalSeoAuditDto {

    /**
     * Request to start an SEO audit.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to start SEO audit")
    public static class StartRequest {

        @NotNull(message = "External site ID is required")
        @Schema(description = "External site ID to audit")
        private UUID externalSiteId;

        @Schema(description = "Audit type", example = "FULL")
        @Builder.Default
        private String auditType = "FULL"; // FULL, QUICK, TARGETED

        @Schema(description = "Audit options")
        private AuditOptions options;
    }

    /**
     * Audit options.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Audit configuration options")
    public static class AuditOptions {

        @Min(1)
        @Max(1000)
        @Schema(description = "Maximum pages to crawl", example = "100")
        @Builder.Default
        private Integer maxPages = 100;

        @Schema(description = "Respect robots.txt directives", example = "true")
        @Builder.Default
        private Boolean respectRobotsTxt = true;

        @Min(100)
        @Max(10000)
        @Schema(description = "Crawl delay in milliseconds", example = "1000")
        @Builder.Default
        private Integer crawlDelayMs = 1000;

        @Schema(description = "Check performance metrics", example = "true")
        @Builder.Default
        private Boolean checkPerformance = true;

        @Schema(description = "Check mobile friendliness", example = "true")
        @Builder.Default
        private Boolean checkMobile = true;

        @Schema(description = "Check accessibility", example = "true")
        @Builder.Default
        private Boolean checkAccessibility = true;

        @Schema(description = "Specific URLs to target (for TARGETED audit)")
        private List<String> targetUrls;
    }

    /**
     * Audit response with basic info.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Audit response")
    public static class Response {

        @Schema(description = "Audit ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Site name")
        private String siteName;

        @Schema(description = "Site URL")
        private String siteUrl;

        @Schema(description = "Audit type")
        private String auditType;

        @Schema(description = "Audit status")
        private String status;

        @Schema(description = "Progress information")
        private ProgressInfo progress;

        @Schema(description = "SEO scores")
        private Scores scores;

        @Schema(description = "Crawl statistics")
        private Stats stats;

        @Schema(description = "Site information")
        private SiteInfo siteInfo;

        @Schema(description = "Top issues")
        private List<TopIssue> topIssues;

        @Schema(description = "Processing time in milliseconds")
        private Integer processingTimeMs;

        @Schema(description = "Estimated time remaining in seconds")
        private Integer estimatedTimeRemaining;

        @Schema(description = "Error message if failed")
        private String errorMessage;

        @Schema(description = "Started at")
        private Instant startedAt;

        @Schema(description = "Completed at")
        private Instant completedAt;

        @Schema(description = "Created at")
        private Instant createdAt;
    }

    /**
     * Progress information during audit.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Audit progress")
    public static class ProgressInfo {

        @Schema(description = "Pages discovered")
        private Integer pagesDiscovered;

        @Schema(description = "Pages crawled")
        private Integer pagesCrawled;

        @Schema(description = "Current URL being crawled")
        private String currentUrl;

        @Schema(description = "Progress percentage")
        private Integer percentage;
    }

    /**
     * SEO scores.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "SEO scores")
    public static class Scores {

        @Schema(description = "Overall score (0-100)")
        private Integer overall;

        @Schema(description = "Technical SEO score")
        private Integer technical;

        @Schema(description = "Content score")
        private Integer content;

        @Schema(description = "Performance score")
        private Integer performance;

        @Schema(description = "Mobile score")
        private Integer mobile;

        @Schema(description = "Security score")
        private Integer security;

        @Schema(description = "Accessibility score")
        private Integer accessibility;
    }

    /**
     * Audit statistics.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Audit statistics")
    public static class Stats {

        @Schema(description = "Total pages discovered")
        private Integer pagesDiscovered;

        @Schema(description = "Total pages crawled")
        private Integer pagesCrawled;

        @Schema(description = "Pages with issues")
        private Integer pagesWithIssues;

        @Schema(description = "Total issues found")
        private Integer totalIssues;

        @Schema(description = "Critical issues count")
        private Integer criticalIssues;

        @Schema(description = "High severity issues count")
        private Integer highIssues;

        @Schema(description = "Medium severity issues count")
        private Integer mediumIssues;

        @Schema(description = "Low severity issues count")
        private Integer lowIssues;
    }

    /**
     * Site information from audit.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Site information from audit")
    public static class SiteInfo {

        @Schema(description = "Sitemap found")
        private Boolean sitemapFound;

        @Schema(description = "Robots.txt found")
        private Boolean robotsTxtFound;

        @Schema(description = "SSL valid")
        private Boolean sslValid;

        @Schema(description = "SSL expiration date")
        private Instant sslExpiresAt;

        @Schema(description = "Additional metadata")
        private Map<String, Object> metadata;
    }

    /**
     * Top issue summary.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Top issue summary")
    public static class TopIssue {

        @Schema(description = "Issue type")
        private String type;

        @Schema(description = "Severity")
        private String severity;

        @Schema(description = "Count of occurrences")
        private Integer count;

        @Schema(description = "Recommendation")
        private String recommendation;
    }

    /**
     * Audit list item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Audit list item")
    public static class ListItem {

        @Schema(description = "Audit ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Site name")
        private String siteName;

        @Schema(description = "Audit type")
        private String auditType;

        @Schema(description = "Status")
        private String status;

        @Schema(description = "Overall score")
        private Integer overallScore;

        @Schema(description = "Total issues")
        private Integer totalIssues;

        @Schema(description = "Pages crawled")
        private Integer pagesCrawled;

        @Schema(description = "Created at")
        private Instant createdAt;

        @Schema(description = "Completed at")
        private Instant completedAt;
    }

    /**
     * Audit summary for dashboard.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Audit summary")
    public static class Summary {

        @Schema(description = "Total audits")
        private Integer totalAudits;

        @Schema(description = "Completed audits")
        private Integer completedAudits;

        @Schema(description = "In-progress audits")
        private Integer inProgressAudits;

        @Schema(description = "Failed audits")
        private Integer failedAudits;

        @Schema(description = "Average overall score")
        private Double averageScore;

        @Schema(description = "Recent audits")
        private List<ListItem> recentAudits;
    }
}
