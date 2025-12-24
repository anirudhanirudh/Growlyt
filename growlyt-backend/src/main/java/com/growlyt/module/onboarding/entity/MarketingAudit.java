package com.growlyt.module.onboarding.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Marketing audit results for a website.
 */
@Entity
@Table(name = "marketing_audits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketingAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id")
    private BusinessProfile businessProfile;

    // ========== Audit Target ==========

    @Column(name = "audit_url", nullable = false, columnDefinition = "TEXT")
    private String auditUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "audit_type", columnDefinition = "audit_type")
    @Builder.Default
    private AuditType auditType = AuditType.FULL;

    // ========== Scores (0-100) ==========

    @Column(name = "overall_score")
    private Integer overallScore;

    @Column(name = "seo_score")
    private Integer seoScore;

    @Column(name = "content_score")
    private Integer contentScore;

    @Column(name = "technical_score")
    private Integer technicalScore;

    @Column(name = "mobile_score")
    private Integer mobileScore;

    @Column(name = "performance_score")
    private Integer performanceScore;

    @Column(name = "ux_score")
    private Integer uxScore;

    @Column(name = "conversion_score")
    private Integer conversionScore;

    @Column(name = "social_score")
    private Integer socialScore;

    @Column(name = "local_seo_score")
    private Integer localSeoScore;

    // ========== Detailed Results ==========

    @Type(JsonType.class)
    @Column(name = "seo_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> seoResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "content_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> contentResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "technical_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> technicalResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "mobile_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> mobileResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "performance_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> performanceResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "ux_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> uxResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "conversion_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> conversionResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "social_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> socialResults = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "local_seo_results", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> localSeoResults = new HashMap<>();

    // ========== Recommendations ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> recommendations = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "quick_wins", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> quickWins = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "long_term_improvements", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> longTermImprovements = new ArrayList<>();

    // ========== Competitor Data ==========

    @Type(JsonType.class)
    @Column(name = "competitors_analyzed", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> competitorsAnalyzed = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "benchmark_comparison", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> benchmarkComparison = new HashMap<>();

    // ========== Meta ==========

    @Type(JsonType.class)
    @Column(name = "crawl_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> crawlData = new HashMap<>();

    @Column(name = "pages_analyzed")
    @Builder.Default
    private Integer pagesAnalyzed = 0;

    // ========== Status ==========

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "audit_status")
    @Builder.Default
    private AuditStatus status = AuditStatus.PENDING;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @Column(name = "cached_until")
    private Instant cachedUntil;

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    // ========== Helper Methods ==========

    /**
     * Check if the audit is in progress.
     */
    public boolean isInProgress() {
        return status == AuditStatus.IN_PROGRESS;
    }

    /**
     * Check if the audit is complete.
     */
    public boolean isCompleted() {
        return status == AuditStatus.COMPLETED;
    }

    /**
     * Check if the audit failed.
     */
    public boolean isFailed() {
        return status == AuditStatus.FAILED;
    }

    /**
     * Check if the cached results are still valid.
     */
    public boolean isCacheValid() {
        return cachedUntil != null && Instant.now().isBefore(cachedUntil);
    }

    /**
     * Start the audit processing.
     */
    public void startProcessing() {
        this.status = AuditStatus.IN_PROGRESS;
    }

    /**
     * Complete the audit successfully.
     */
    public void complete() {
        this.status = AuditStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.cachedUntil = Instant.now().plusSeconds(86400); // 24 hours
    }

    /**
     * Mark the audit as failed.
     */
    public void fail(String errorMessage) {
        this.status = AuditStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();
    }

    /**
     * Calculate the overall score from category scores.
     */
    public void calculateOverallScore() {
        int totalScore = 0;
        int count = 0;

        Integer[] scores = {seoScore, contentScore, technicalScore, mobileScore,
                           performanceScore, uxScore, conversionScore, socialScore, localSeoScore};

        for (Integer score : scores) {
            if (score != null) {
                totalScore += score;
                count++;
            }
        }

        if (count > 0) {
            this.overallScore = totalScore / count;
        }
    }

    /**
     * Get the score grade (A-F).
     */
    public String getGrade() {
        if (overallScore == null) return "N/A";
        if (overallScore >= 90) return "A";
        if (overallScore >= 80) return "B";
        if (overallScore >= 70) return "C";
        if (overallScore >= 60) return "D";
        return "F";
    }

    /**
     * Get all scores as a map.
     */
    public Map<String, Integer> getScores() {
        Map<String, Integer> scores = new HashMap<>();
        if (seoScore != null) scores.put("seo", seoScore);
        if (contentScore != null) scores.put("content", contentScore);
        if (technicalScore != null) scores.put("technical", technicalScore);
        if (mobileScore != null) scores.put("mobile", mobileScore);
        if (performanceScore != null) scores.put("performance", performanceScore);
        if (uxScore != null) scores.put("ux", uxScore);
        if (conversionScore != null) scores.put("conversion", conversionScore);
        if (socialScore != null) scores.put("social", socialScore);
        if (localSeoScore != null) scores.put("localSeo", localSeoScore);
        return scores;
    }

    /**
     * Get organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }
}
