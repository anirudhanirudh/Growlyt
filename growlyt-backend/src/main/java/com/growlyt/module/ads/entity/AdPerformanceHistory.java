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
 * Entity representing daily ad performance snapshots.
 */
@Entity
@Table(name = "ad_performance_history")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdPerformanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private AdCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_set_id")
    private AdSet adSet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_id")
    private Ad ad;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String platform;

    @Column
    @Builder.Default
    private Long impressions = 0L;

    @Column
    @Builder.Default
    private Long clicks = 0L;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal spend = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal conversions = BigDecimal.ZERO;

    @Column(name = "conversion_value", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal conversionValue = BigDecimal.ZERO;

    @Column(precision = 8, scale = 6)
    private BigDecimal ctr;

    @Column(precision = 12, scale = 4)
    private BigDecimal cpc;

    @Column(precision = 12, scale = 4)
    private BigDecimal cpm;

    @Column(precision = 12, scale = 2)
    private BigDecimal cpa;

    @Column(precision = 8, scale = 4)
    private BigDecimal roas;

    @Column
    @Builder.Default
    private Integer likes = 0;

    @Column
    @Builder.Default
    private Integer shares = 0;

    @Column
    @Builder.Default
    private Integer comments = 0;

    @Column(name = "video_views")
    @Builder.Default
    private Integer videoViews = 0;

    @Column(name = "video_completions")
    @Builder.Default
    private Integer videoCompletions = 0;

    @Column
    @Builder.Default
    private Long reach = 0L;

    @Column(precision = 6, scale = 2)
    private BigDecimal frequency;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public void calculateMetrics() {
        if (impressions != null && impressions > 0) {
            if (clicks != null) {
                this.ctr = BigDecimal.valueOf(clicks)
                    .divide(BigDecimal.valueOf(impressions), 6, java.math.RoundingMode.HALF_UP);
            }
            if (spend != null) {
                this.cpm = spend.multiply(BigDecimal.valueOf(1000))
                    .divide(BigDecimal.valueOf(impressions), 4, java.math.RoundingMode.HALF_UP);
            }
        }
        if (clicks != null && clicks > 0 && spend != null) {
            this.cpc = spend.divide(BigDecimal.valueOf(clicks), 4, java.math.RoundingMode.HALF_UP);
        }
        if (conversions != null && conversions.compareTo(BigDecimal.ZERO) > 0 && spend != null) {
            this.cpa = spend.divide(conversions, 2, java.math.RoundingMode.HALF_UP);
        }
        if (spend != null && spend.compareTo(BigDecimal.ZERO) > 0 && conversionValue != null) {
            this.roas = conversionValue.divide(spend, 4, java.math.RoundingMode.HALF_UP);
        }
    }
}
