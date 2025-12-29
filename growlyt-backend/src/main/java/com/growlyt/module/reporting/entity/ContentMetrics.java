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
 * Daily content performance metrics per article.
 */
@Entity
@Table(name = "content_metrics",
       uniqueConstraints = @UniqueConstraint(columnNames = {"article_id", "snapshot_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "article_id", nullable = false)
    private UUID articleId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "page_views")
    @Builder.Default
    private Integer pageViews = 0;

    @Column(name = "unique_visitors")
    @Builder.Default
    private Integer uniqueVisitors = 0;

    @Column(name = "avg_time_on_page")
    private Integer avgTimeOnPage;

    @Column(name = "bounce_rate", precision = 5, scale = 4)
    private BigDecimal bounceRate;

    @Column(name = "scroll_depth", precision = 5, scale = 4)
    private BigDecimal scrollDepth;

    @Column(name = "social_shares")
    @Builder.Default
    private Integer socialShares = 0;

    @Column(name = "backlinks_count")
    @Builder.Default
    private Integer backlinksCount = 0;

    @Column(name = "comments_count")
    @Builder.Default
    private Integer commentsCount = 0;

    @Column(name = "leads_generated")
    @Builder.Default
    private Integer leadsGenerated = 0;

    @Column(name = "revenue_attributed", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal revenueAttributed = BigDecimal.ZERO;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();
}
