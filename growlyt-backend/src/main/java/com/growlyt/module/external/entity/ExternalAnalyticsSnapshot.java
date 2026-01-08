package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entity for External Analytics Snapshots (BE-354).
 * Stores daily analytics data for external sites.
 */
@Entity
@Table(name = "external_analytics_snapshots",
        uniqueConstraints = @UniqueConstraint(columnNames = {"external_site_id", "snapshot_date"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalAnalyticsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id", nullable = false)
    private UUID externalSiteId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    // Traffic metrics (from GA4)
    @Column(name = "sessions")
    @Builder.Default
    private Integer sessions = 0;

    @Column(name = "users")
    @Builder.Default
    private Integer users = 0;

    @Column(name = "page_views")
    @Builder.Default
    private Integer pageViews = 0;

    @Column(name = "bounce_rate", precision = 5, scale = 2)
    private BigDecimal bounceRate;

    @Column(name = "avg_session_duration")
    private Integer avgSessionDuration;

    // Search metrics (from GSC)
    @Column(name = "impressions")
    @Builder.Default
    private Integer impressions = 0;

    @Column(name = "clicks")
    @Builder.Default
    private Integer clicks = 0;

    @Column(name = "average_position", precision = 5, scale = 2)
    private BigDecimal averagePosition;

    @Column(name = "ctr", precision = 5, scale = 2)
    private BigDecimal ctr;

    // Conversion metrics
    @Column(name = "conversions")
    @Builder.Default
    private Integer conversions = 0;

    @Column(name = "conversion_rate", precision = 5, scale = 2)
    private BigDecimal conversionRate;

    @Column(name = "revenue", precision = 12, scale = 2)
    private BigDecimal revenue;

    // Content metrics
    @Column(name = "articles_published")
    @Builder.Default
    private Integer articlesPublished = 0;

    @Column(name = "social_posts")
    @Builder.Default
    private Integer socialPosts = 0;

    @Column(name = "leads_captured")
    @Builder.Default
    private Integer leadsCaptured = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
