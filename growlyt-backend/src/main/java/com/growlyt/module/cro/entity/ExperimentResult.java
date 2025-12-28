package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Pre-calculated statistical results for an experiment variant.
 */
@Entity
@Table(name = "experiment_results")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "experiment_id", nullable = false)
    private UUID experimentId;

    @Column(name = "variant_id", nullable = false)
    private UUID variantId;

    @Column(name = "calculated_at")
    private Instant calculatedAt;

    @Builder.Default
    private Integer impressions = 0;

    @Builder.Default
    private Integer conversions = 0;

    @Column(name = "conversion_rate")
    private BigDecimal conversionRate;

    @Builder.Default
    private BigDecimal revenue = BigDecimal.ZERO;

    @Column(name = "avg_revenue_per_visitor")
    private BigDecimal avgRevenuePerVisitor;

    private BigDecimal confidence;

    private BigDecimal uplift;

    @Column(name = "is_significant")
    @Builder.Default
    private Boolean isSignificant = false;

    @Column(name = "is_winner")
    @Builder.Default
    private Boolean isWinner = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @PrePersist
    protected void onCreate() {
        calculatedAt = Instant.now();
    }
}
