package com.growlyt.module.onboarding.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Industry benchmark data for ROI calculations.
 */
@Entity
@Table(name = "industry_benchmarks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndustryBenchmark {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id", nullable = false, unique = true)
    private Industry industry;

    // ========== Traffic & Conversion ==========

    @Column(name = "avg_monthly_traffic")
    private Integer avgMonthlyTraffic;

    @Column(name = "avg_conversion_rate", precision = 5, scale = 4)
    private BigDecimal avgConversionRate;

    @Column(name = "avg_bounce_rate", precision = 5, scale = 4)
    private BigDecimal avgBounceRate;

    @Column(name = "avg_pages_per_session", precision = 5, scale = 2)
    private BigDecimal avgPagesPerSession;

    @Column(name = "avg_session_duration_seconds")
    private Integer avgSessionDurationSeconds;

    // ========== Lead Generation ==========

    @Column(name = "avg_monthly_leads")
    private Integer avgMonthlyLeads;

    @Column(name = "avg_cost_per_lead", precision = 12, scale = 2)
    private BigDecimal avgCostPerLead;

    @Column(name = "avg_lead_to_customer_rate", precision = 5, scale = 4)
    private BigDecimal avgLeadToCustomerRate;

    // ========== Customer Value ==========

    @Column(name = "avg_customer_value", precision = 12, scale = 2)
    private BigDecimal avgCustomerValue;

    @Column(name = "avg_customer_lifetime_value", precision = 12, scale = 2)
    private BigDecimal avgCustomerLifetimeValue;

    // ========== Content Metrics ==========

    @Column(name = "avg_content_pieces")
    private Integer avgContentPieces;

    @Column(name = "optimal_publishing_frequency", length = 50)
    private String optimalPublishingFrequency;

    // ========== Growlyt Performance Data ==========

    @Column(name = "growlyt_avg_traffic_growth", precision = 5, scale = 4)
    private BigDecimal growlytAvgTrafficGrowth;

    @Column(name = "growlyt_avg_lead_growth", precision = 5, scale = 4)
    private BigDecimal growlytAvgLeadGrowth;

    @Column(name = "growlyt_avg_time_to_results_days")
    private Integer growlytAvgTimeToResultsDays;

    // ========== Agency Cost Ranges ==========

    @Column(name = "web_agency_cost_low", precision = 12, scale = 2)
    private BigDecimal webAgencyCostLow;

    @Column(name = "web_agency_cost_high", precision = 12, scale = 2)
    private BigDecimal webAgencyCostHigh;

    @Column(name = "seo_agency_cost_low", precision = 12, scale = 2)
    private BigDecimal seoAgencyCostLow;

    @Column(name = "seo_agency_cost_high", precision = 12, scale = 2)
    private BigDecimal seoAgencyCostHigh;

    @Column(name = "content_cost_low", precision = 12, scale = 2)
    private BigDecimal contentCostLow;

    @Column(name = "content_cost_high", precision = 12, scale = 2)
    private BigDecimal contentCostHigh;

    @Column(name = "coordinator_cost_low", precision = 12, scale = 2)
    private BigDecimal coordinatorCostLow;

    @Column(name = "coordinator_cost_high", precision = 12, scale = 2)
    private BigDecimal coordinatorCostHigh;

    // ========== Timestamps ==========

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

    // ========== Helper Methods ==========

    /**
     * Get total agency cost low.
     */
    public BigDecimal getTotalAgencyCostLow() {
        BigDecimal total = BigDecimal.ZERO;
        if (webAgencyCostLow != null) total = total.add(webAgencyCostLow);
        if (seoAgencyCostLow != null) total = total.add(seoAgencyCostLow);
        if (contentCostLow != null) total = total.add(contentCostLow);
        if (coordinatorCostLow != null) total = total.add(coordinatorCostLow);
        return total;
    }

    /**
     * Get total agency cost high.
     */
    public BigDecimal getTotalAgencyCostHigh() {
        BigDecimal total = BigDecimal.ZERO;
        if (webAgencyCostHigh != null) total = total.add(webAgencyCostHigh);
        if (seoAgencyCostHigh != null) total = total.add(seoAgencyCostHigh);
        if (contentCostHigh != null) total = total.add(contentCostHigh);
        if (coordinatorCostHigh != null) total = total.add(coordinatorCostHigh);
        return total;
    }

    /**
     * Get industry ID.
     */
    public UUID getIndustryId() {
        return industry != null ? industry.getId() : null;
    }

    /**
     * Get industry name.
     */
    public String getIndustryName() {
        return industry != null ? industry.getName() : null;
    }
}
