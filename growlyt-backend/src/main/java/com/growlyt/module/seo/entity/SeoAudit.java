package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.Website;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * SEO audit entity for site health monitoring.
 */
@Entity
@Table(name = "seo_audits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @Column(name = "audit_type")
    @Builder.Default
    private String auditType = "FULL";

    @Column(name = "trigger_type")
    @Builder.Default
    private String triggerType = "MANUAL";

    // Scores (0-100)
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

    // Crawl Stats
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

    // Results
    @Type(JsonType.class)
    @Column(name = "crawl_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> crawlData = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "summary", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> summary = new HashMap<>();

    // Status
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "crawl_status")
    @Builder.Default
    private CrawlStatus status = CrawlStatus.PENDING;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public void startAudit() {
        this.status = CrawlStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
    }

    public void completeAudit() {
        this.status = CrawlStatus.COMPLETED;
        this.completedAt = Instant.now();
        if (this.startedAt != null) {
            this.processingTimeMs = (int) (this.completedAt.toEpochMilli() - this.startedAt.toEpochMilli());
        }
    }

    public void failAudit(String errorMessage) {
        this.status = CrawlStatus.FAILED;
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;
        if (this.startedAt != null) {
            this.processingTimeMs = (int) (this.completedAt.toEpochMilli() - this.startedAt.toEpochMilli());
        }
    }

    public void calculateOverallScore() {
        int count = 0;
        int sum = 0;

        if (technicalScore != null) { sum += technicalScore; count++; }
        if (contentScore != null) { sum += contentScore; count++; }
        if (performanceScore != null) { sum += performanceScore; count++; }
        if (mobileScore != null) { sum += mobileScore; count++; }
        if (securityScore != null) { sum += securityScore; count++; }

        this.overallScore = count > 0 ? sum / count : 0;
    }
}
