package com.growlyt.module.differentiation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Aggregated insights from cross-customer data (data moat).
 */
@Entity
@Table(name = "aggregated_insights")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedInsight {

    public enum InsightType {
        CONTENT, KEYWORD, TIMING, ENGAGEMENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "insight_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private InsightType insightType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id")
    private IndustryVertical industry;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "metric_name", length = 100)
    private String metricName;

    @Column(name = "metric_value", precision = 10, scale = 4)
    private BigDecimal metricValue;

    @Column(name = "comparison_value", precision = 10, scale = 4)
    private BigDecimal comparisonValue;

    @Column(name = "improvement_percentage", precision = 10, scale = 2)
    private BigDecimal improvementPercentage;

    @Column(name = "sample_size")
    private Integer sampleSize;

    @Column(name = "confidence_level", precision = 5, scale = 4)
    private BigDecimal confidenceLevel;

    @Column(name = "statistical_significance")
    private Boolean statisticalSignificance;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "action_items", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> actionItems = List.of();

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
