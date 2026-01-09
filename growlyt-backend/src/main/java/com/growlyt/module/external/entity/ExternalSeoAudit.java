package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an SEO audit of an external website.
 * Tracks crawl progress, scores, and issue statistics.
 */
@Entity
@Table(name = "external_seo_audits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalSeoAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_site_id", nullable = false)
    private ExternalSite externalSite;

    // ========== Audit Configuration ==========

    @Column(name = "audit_type", length = 50)
    @Builder.Default
    private String auditType = "FULL"; // FULL, QUICK, SCHEDULED, TARGETED

    @Column(name = "max_pages")
    @Builder.Default
    private Integer maxPages = 100;

    @Column(name = "respect_robots_txt")
    @Builder.Default
    private Boolean respectRobotsTxt = true;

    @Column(name = "crawl_delay_ms")
    @Builder.Default
    private Integer crawlDelayMs = 1000;

    // ========== Scores (0-100) ==========

    @Column(name = "overall_score")
    private Integer overallScore;

    @Column(name = "technical_score")
    private Integer technicalScore;

    @Column(name = "content_score")
    private Integer contentScore;

    @Column(name = "performance_score")
    private Integer performanceScore;

    @Column(name = "mobile_score")
    private Integer mobileScore;

    @Column(name = "security_score")
    private Integer securityScore;

    @Column(name = "accessibility_score")
    private Integer accessibilityScore;

    // ========== Crawl Stats ==========

    @Column(name = "pages_discovered")
    @Builder.Default
    private Integer pagesDiscovered = 0;

    @Column(name = "pages_crawled")
    @Builder.Default
    private Integer pagesCrawled = 0;

    @Column(name = "pages_with_issues")
    @Builder.Default
    private Integer pagesWithIssues = 0;

    @Column(name = "total_issues")
    @Builder.Default
    private Integer totalIssues = 0;

    @Column(name = "critical_issues")
    @Builder.Default
    private Integer criticalIssues = 0;

    @Column(name = "high_issues")
    @Builder.Default
    private Integer highIssues = 0;

    @Column(name = "medium_issues")
    @Builder.Default
    private Integer mediumIssues = 0;

    @Column(name = "low_issues")
    @Builder.Default
    private Integer lowIssues = 0;

    // ========== Results ==========

    @Column(name = "sitemap_found")
    private Boolean sitemapFound;

    @Column(name = "robots_txt_found")
    private Boolean robotsTxtFound;

    @Column(name = "ssl_valid")
    private Boolean sslValid;

    @Type(JsonType.class)
    @Column(name = "crawl_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> crawlData = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> summary = new HashMap<>();

    // ========== Status ==========

    @Column(length = 30)
    @Builder.Default
    private String status = "PENDING"; // PENDING, IN_PROGRESS, COMPLETED, FAILED, PAUSED

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "triggered_by")
    private User triggeredBy;

    // ========== Helper Methods ==========

    /**
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the external site ID.
     */
    public UUID getExternalSiteId() {
        return externalSite != null ? externalSite.getId() : null;
    }

    /**
     * Check if audit is in progress.
     */
    public boolean isInProgress() {
        return "IN_PROGRESS".equals(status);
    }

    /**
     * Check if audit is completed.
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    /**
     * Check if audit has failed.
     */
    public boolean hasFailed() {
        return "FAILED".equals(status);
    }

    /**
     * Start the audit.
     */
    public void start() {
        this.status = "IN_PROGRESS";
        this.startedAt = Instant.now();
    }

    /**
     * Complete the audit.
     */
    public void complete() {
        this.status = "COMPLETED";
        this.completedAt = Instant.now();
        if (this.startedAt != null) {
            this.processingTimeMs = (int) (this.completedAt.toEpochMilli() - this.startedAt.toEpochMilli());
        }
    }

    /**
     * Mark as failed.
     */
    public void fail(String error) {
        this.status = "FAILED";
        this.errorMessage = error;
        this.completedAt = Instant.now();
        if (this.startedAt != null) {
            this.processingTimeMs = (int) (this.completedAt.toEpochMilli() - this.startedAt.toEpochMilli());
        }
    }

    /**
     * Pause the audit.
     */
    public void pause() {
        this.status = "PAUSED";
    }

    /**
     * Increment pages discovered.
     */
    public void incrementPagesDiscovered(int count) {
        this.pagesDiscovered = (this.pagesDiscovered != null ? this.pagesDiscovered : 0) + count;
    }

    /**
     * Increment pages crawled.
     */
    public void incrementPagesCrawled() {
        this.pagesCrawled = (this.pagesCrawled != null ? this.pagesCrawled : 0) + 1;
    }

    /**
     * Update issue counts.
     */
    public void updateIssueCounts(int critical, int high, int medium, int low) {
        this.criticalIssues = critical;
        this.highIssues = high;
        this.mediumIssues = medium;
        this.lowIssues = low;
        this.totalIssues = critical + high + medium + low;
    }

    /**
     * Calculate overall score from component scores.
     */
    public void calculateOverallScore() {
        int count = 0;
        int total = 0;

        if (technicalScore != null) { total += technicalScore; count++; }
        if (contentScore != null) { total += contentScore; count++; }
        if (performanceScore != null) { total += performanceScore; count++; }
        if (mobileScore != null) { total += mobileScore; count++; }
        if (securityScore != null) { total += securityScore; count++; }
        if (accessibilityScore != null) { total += accessibilityScore; count++; }

        this.overallScore = count > 0 ? total / count : 0;
    }
}
