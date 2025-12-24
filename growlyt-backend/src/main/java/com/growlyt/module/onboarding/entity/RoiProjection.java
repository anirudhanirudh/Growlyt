package com.growlyt.module.onboarding.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * ROI projection calculation results.
 */
@Entity
@Table(name = "roi_projections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoiProjection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id")
    private BusinessProfile businessProfile;

    // ========== Current State Inputs ==========

    @Column(name = "current_monthly_spend", precision = 12, scale = 2)
    private BigDecimal currentMonthlySpend;

    @Column(name = "current_monthly_traffic")
    private Integer currentMonthlyTraffic;

    @Column(name = "current_monthly_leads")
    private Integer currentMonthlyLeads;

    @Column(name = "current_conversion_rate", precision = 5, scale = 4)
    private BigDecimal currentConversionRate;

    @Column(name = "average_customer_value", precision = 12, scale = 2)
    private BigDecimal averageCustomerValue;

    @Column(name = "customer_lifetime_value", precision = 12, scale = 2)
    private BigDecimal customerLifetimeValue;

    // ========== Benchmarks ==========

    @Type(JsonType.class)
    @Column(name = "industry_benchmarks", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> industryBenchmarks = new HashMap<>();

    // ========== Projections ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> projections = new HashMap<>();

    // ========== Cost Comparison ==========

    @Type(JsonType.class)
    @Column(name = "agency_cost_monthly", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> agencyCostMonthly = new HashMap<>();

    @Column(name = "growlyt_cost_monthly", precision = 12, scale = 2)
    private BigDecimal growlytCostMonthly;

    @Column(name = "annual_savings_low", precision = 12, scale = 2)
    private BigDecimal annualSavingsLow;

    @Column(name = "annual_savings_high", precision = 12, scale = 2)
    private BigDecimal annualSavingsHigh;

    // ========== ROI Metrics ==========

    @Column(name = "estimated_roi_percent", precision = 10, scale = 2)
    private BigDecimal estimatedRoiPercent;

    @Column(name = "payback_period_months")
    private Integer paybackPeriodMonths;

    @Column(name = "break_even_month")
    private Integer breakEvenMonth;

    @Column(name = "year1_value", precision = 12, scale = 2)
    private BigDecimal year1Value;

    @Column(name = "year1_cost", precision = 12, scale = 2)
    private BigDecimal year1Cost;

    @Column(name = "net_gain", precision = 12, scale = 2)
    private BigDecimal netGain;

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
     * Get 3-month projection.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMonth3Projection() {
        return projections != null ? (Map<String, Object>) projections.get("month_3") : null;
    }

    /**
     * Get 6-month projection.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMonth6Projection() {
        return projections != null ? (Map<String, Object>) projections.get("month_6") : null;
    }

    /**
     * Get 12-month projection.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMonth12Projection() {
        return projections != null ? (Map<String, Object>) projections.get("month_12") : null;
    }

    /**
     * Get total agency costs (low end).
     */
    public BigDecimal getTotalAgencyCostLow() {
        if (agencyCostMonthly == null) return BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        for (Object value : agencyCostMonthly.values()) {
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Number> range = (Map<String, Number>) value;
                Number low = range.get("low");
                if (low != null) {
                    total = total.add(BigDecimal.valueOf(low.doubleValue()));
                }
            }
        }
        return total;
    }

    /**
     * Get total agency costs (high end).
     */
    public BigDecimal getTotalAgencyCostHigh() {
        if (agencyCostMonthly == null) return BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        for (Object value : agencyCostMonthly.values()) {
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Number> range = (Map<String, Number>) value;
                Number high = range.get("high");
                if (high != null) {
                    total = total.add(BigDecimal.valueOf(high.doubleValue()));
                }
            }
        }
        return total;
    }

    /**
     * Check if ROI is positive.
     */
    public boolean hasPositiveRoi() {
        return estimatedRoiPercent != null && estimatedRoiPercent.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Get organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Format the ROI as a percentage string.
     */
    public String getFormattedRoi() {
        if (estimatedRoiPercent == null) return "N/A";
        return estimatedRoiPercent.setScale(0, java.math.RoundingMode.HALF_UP) + "%";
    }

    /**
     * Format the annual savings range.
     */
    public String getFormattedSavingsRange() {
        if (annualSavingsLow == null || annualSavingsHigh == null) return "N/A";
        return String.format("$%,.0f - $%,.0f", annualSavingsLow, annualSavingsHigh);
    }
}
