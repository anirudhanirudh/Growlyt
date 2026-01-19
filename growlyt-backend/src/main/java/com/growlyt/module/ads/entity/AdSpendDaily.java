package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entity representing daily ad spend aggregates.
 */
@Entity
@Table(name = "ad_spend_daily")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdSpendDaily {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String platform;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal spend;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Column
    @Builder.Default
    private Long impressions = 0L;

    @Column
    @Builder.Default
    private Long clicks = 0L;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal conversions = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal revenue = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public BigDecimal getBudgetUtilization() {
        if (budget == null || budget.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return spend.divide(budget, 4, java.math.RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }

    public BigDecimal getRoas() {
        if (spend == null || spend.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return revenue.divide(spend, 4, java.math.RoundingMode.HALF_UP);
    }
}
