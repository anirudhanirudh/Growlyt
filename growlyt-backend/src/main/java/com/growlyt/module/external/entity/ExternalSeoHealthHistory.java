package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entity for tracking SEO health history for external sites (BE-349).
 */
@Entity
@Table(name = "external_seo_health_history",
        uniqueConstraints = @UniqueConstraint(columnNames = {"external_site_id", "snapshot_date"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalSeoHealthHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id", nullable = false)
    private UUID externalSiteId;

    // Health metrics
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

    // Issue counts
    @Column(name = "critical_issues")
    @Builder.Default
    private Integer criticalIssues = 0;

    @Column(name = "warning_issues")
    @Builder.Default
    private Integer warningIssues = 0;

    @Column(name = "info_issues")
    @Builder.Default
    private Integer infoIssues = 0;

    // Core Web Vitals scores
    @Column(name = "lcp_score", precision = 5, scale = 2)
    private BigDecimal lcpScore;

    @Column(name = "fid_score", precision = 5, scale = 2)
    private BigDecimal fidScore;

    @Column(name = "cls_score", precision = 5, scale = 2)
    private BigDecimal clsScore;

    // Tracking
    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
