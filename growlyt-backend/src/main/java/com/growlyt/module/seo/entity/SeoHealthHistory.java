package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.Website;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * SEO health history for trend tracking.
 */
@Entity
@Table(name = "seo_health_history", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"website_id", "recorded_date"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoHealthHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    // Scores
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

    // Issue Counts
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

    // Pages
    @Column(name = "total_pages")
    @Builder.Default
    private Integer totalPages = 0;

    @Column(name = "indexed_pages")
    @Builder.Default
    private Integer indexedPages = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
