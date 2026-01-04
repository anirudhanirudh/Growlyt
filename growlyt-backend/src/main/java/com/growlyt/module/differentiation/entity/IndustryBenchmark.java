package com.growlyt.module.differentiation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Aggregated industry vertical benchmarks for competitive intelligence.
 */
@Entity(name = "IndustryVerticalBenchmark")
@Table(name = "industry_vertical_benchmarks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"industry_id", "period_type", "period_start"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryBenchmark {

    public enum PeriodType {
        WEEKLY, MONTHLY, QUARTERLY
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id", nullable = false)
    private IndustryVertical industry;

    @Column(name = "period_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private PeriodType periodType;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    // Content Metrics (averages)
    @Column(name = "avg_article_word_count")
    private Integer avgArticleWordCount;

    @Column(name = "avg_articles_per_month", precision = 5, scale = 2)
    private BigDecimal avgArticlesPerMonth;

    @Column(name = "avg_seo_score", precision = 5, scale = 2)
    private BigDecimal avgSeoScore;

    @Column(name = "avg_time_to_rank_days")
    private Integer avgTimeToRankDays;

    // Performance Metrics
    @Column(name = "avg_traffic_per_article")
    private Integer avgTrafficPerArticle;

    @Column(name = "avg_leads_per_article", precision = 5, scale = 2)
    private BigDecimal avgLeadsPerArticle;

    @Column(name = "avg_conversion_rate", precision = 5, scale = 4)
    private BigDecimal avgConversionRate;

    @Column(name = "avg_roi_multiplier", precision = 10, scale = 2)
    private BigDecimal avgRoiMultiplier;

    // Top Performing
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "top_content_types", columnDefinition = "jsonb")
    private List<Map<String, Object>> topContentTypes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "top_keywords", columnDefinition = "jsonb")
    private List<Map<String, Object>> topKeywords;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "top_word_count_range", columnDefinition = "jsonb")
    private Map<String, Object> topWordCountRange;

    // Competitor Insights
    @Column(name = "avg_competitor_content_velocity", precision = 5, scale = 2)
    private BigDecimal avgCompetitorContentVelocity;

    @Column(name = "avg_competitor_domain_authority")
    private Integer avgCompetitorDomainAuthority;

    // Sample Size
    @Column(name = "organizations_sampled")
    private Integer organizationsSampled;

    @Column(name = "articles_sampled")
    private Integer articlesSampled;

    @Column(name = "calculated_at")
    @Builder.Default
    private Instant calculatedAt = Instant.now();
}
