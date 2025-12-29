package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Daily aggregated analytics metrics snapshot for an organization.
 */
@Entity
@Table(name = "analytics_snapshots",
       uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "snapshot_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    // Traffic metrics
    @Column(name = "total_visitors")
    @Builder.Default
    private Integer totalVisitors = 0;

    @Column(name = "unique_visitors")
    @Builder.Default
    private Integer uniqueVisitors = 0;

    @Column(name = "page_views")
    @Builder.Default
    private Integer pageViews = 0;

    @Column(name = "avg_session_duration")
    private Integer avgSessionDuration;

    @Column(name = "bounce_rate", precision = 5, scale = 4)
    private BigDecimal bounceRate;

    // Traffic sources
    @Column(name = "organic_visitors")
    @Builder.Default
    private Integer organicVisitors = 0;

    @Column(name = "direct_visitors")
    @Builder.Default
    private Integer directVisitors = 0;

    @Column(name = "referral_visitors")
    @Builder.Default
    private Integer referralVisitors = 0;

    @Column(name = "social_visitors")
    @Builder.Default
    private Integer socialVisitors = 0;

    @Column(name = "paid_visitors")
    @Builder.Default
    private Integer paidVisitors = 0;

    // SEO metrics
    @Column(name = "total_keywords")
    @Builder.Default
    private Integer totalKeywords = 0;

    @Column(name = "top_3_keywords")
    @Builder.Default
    private Integer top3Keywords = 0;

    @Column(name = "top_10_keywords")
    @Builder.Default
    private Integer top10Keywords = 0;

    @Column(name = "avg_position", precision = 6, scale = 2)
    private BigDecimal avgPosition;

    @Column(name = "impressions")
    @Builder.Default
    private Integer impressions = 0;

    @Column(name = "clicks")
    @Builder.Default
    private Integer clicks = 0;

    @Column(name = "ctr", precision = 5, scale = 4)
    private BigDecimal ctr;

    // Content metrics
    @Column(name = "articles_published")
    @Builder.Default
    private Integer articlesPublished = 0;

    @Column(name = "total_articles")
    @Builder.Default
    private Integer totalArticles = 0;

    @Column(name = "avg_content_score", precision = 5, scale = 2)
    private BigDecimal avgContentScore;

    // Lead metrics
    @Column(name = "leads_captured")
    @Builder.Default
    private Integer leadsCaptured = 0;

    @Column(name = "total_leads")
    @Builder.Default
    private Integer totalLeads = 0;

    @Column(name = "lead_conversion_rate", precision = 5, scale = 4)
    private BigDecimal leadConversionRate;

    // Engagement
    @Column(name = "social_engagements")
    @Builder.Default
    private Integer socialEngagements = 0;

    @Column(name = "email_opens")
    @Builder.Default
    private Integer emailOpens = 0;

    @Column(name = "email_clicks")
    @Builder.Default
    private Integer emailClicks = 0;

    // Scores
    @Column(name = "seo_health_score")
    private Integer seoHealthScore;

    @Column(name = "overall_health_score")
    private Integer overallHealthScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();
}
