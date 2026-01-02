package com.growlyt.module.differentiation.entity;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Content ROI tracking entity.
 */
@Entity
@Table(name = "content_roi",
       uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "article_id"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentRoi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    // Costs
    @Column(name = "creation_cost", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal creationCost = BigDecimal.ZERO;

    @Column(name = "ai_cost", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal aiCost = BigDecimal.ZERO;

    @Column(name = "time_spent_minutes")
    @Builder.Default
    private Integer timeSpentMinutes = 0;

    @Column(name = "estimated_hourly_rate", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal estimatedHourlyRate = new BigDecimal("50.00");

    // Traffic Metrics
    @Column(name = "total_pageviews")
    @Builder.Default
    private Integer totalPageviews = 0;

    @Column(name = "unique_visitors")
    @Builder.Default
    private Integer uniqueVisitors = 0;

    @Column(name = "avg_time_on_page")
    @Builder.Default
    private Integer avgTimeOnPage = 0;

    @Column(name = "bounce_rate", precision = 5, scale = 2)
    private BigDecimal bounceRate;

    // Engagement
    @Column(name = "scroll_depth_avg", precision = 5, scale = 2)
    private BigDecimal scrollDepthAvg;

    @Column(name = "social_shares")
    @Builder.Default
    private Integer socialShares = 0;

    @Column
    @Builder.Default
    private Integer comments = 0;

    @Column(name = "backlinks_earned")
    @Builder.Default
    private Integer backlinksEarned = 0;

    // Lead Attribution
    @Column(name = "leads_captured")
    @Builder.Default
    private Integer leadsCaptured = 0;

    @Column(name = "leads_value", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal leadsValue = BigDecimal.ZERO;

    // Revenue Attribution
    @Column(name = "customers_converted")
    @Builder.Default
    private Integer customersConverted = 0;

    @Column(name = "revenue_attributed", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal revenueAttributed = BigDecimal.ZERO;

    // ROI Calculations
    @Column(name = "total_cost", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "roi_percentage", precision = 10, scale = 2)
    private BigDecimal roiPercentage;

    @Column(name = "roi_multiplier", precision = 10, scale = 2)
    private BigDecimal roiMultiplier;

    // Time to value
    @Column(name = "days_to_first_lead")
    private Integer daysToFirstLead;

    @Column(name = "days_to_first_conversion")
    private Integer daysToFirstConversion;

    @Column(name = "tracking_started_at")
    @Builder.Default
    private Instant trackingStartedAt = Instant.now();

    @Column(name = "last_calculated_at")
    private Instant lastCalculatedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Recalculate total cost and ROI metrics.
     */
    public void recalculate() {
        // Calculate total cost
        BigDecimal timeCost = estimatedHourlyRate.multiply(
            BigDecimal.valueOf(timeSpentMinutes).divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP)
        );
        this.totalCost = creationCost.add(aiCost).add(timeCost);

        // Calculate ROI if we have costs
        if (totalCost.compareTo(BigDecimal.ZERO) > 0) {
            this.roiMultiplier = revenueAttributed.divide(totalCost, 2, java.math.RoundingMode.HALF_UP);
            this.roiPercentage = revenueAttributed.subtract(totalCost)
                .divide(totalCost, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }

        this.lastCalculatedAt = Instant.now();
    }
}
