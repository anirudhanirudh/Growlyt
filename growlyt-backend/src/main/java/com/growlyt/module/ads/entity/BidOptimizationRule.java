package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing bid optimization automation rules.
 */
@Entity
@Table(name = "bid_optimization_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidOptimizationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private AdCampaign campaign;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String metric;

    @Column(nullable = false)
    private String operator;

    @Column(name = "threshold_value", precision = 12, scale = 4)
    private BigDecimal thresholdValue;

    @Column(name = "threshold_value_max", precision = 12, scale = 4)
    private BigDecimal thresholdValueMax;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(name = "action_value", precision = 6, scale = 2)
    private BigDecimal actionValue;

    @Column(name = "action_cap", precision = 12, scale = 2)
    private BigDecimal actionCap;

    @Column(name = "evaluation_window_days")
    @Builder.Default
    private Integer evaluationWindowDays = 7;

    @Column(name = "min_data_threshold")
    @Builder.Default
    private Integer minDataThreshold = 100;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_triggered_at")
    private Instant lastTriggeredAt;

    @Column(name = "trigger_count")
    @Builder.Default
    private Integer triggerCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void recordTrigger() {
        this.lastTriggeredAt = Instant.now();
        this.triggerCount = (this.triggerCount == null ? 0 : this.triggerCount) + 1;
    }

    public boolean isApplicableToAllCampaigns() {
        return campaign == null;
    }

    public enum Metric {
        CPA, ROAS, CTR, CPC, CONVERSIONS, SPEND, IMPRESSIONS
    }

    public enum Operator {
        GREATER_THAN, LESS_THAN, BETWEEN, EQUALS
    }

    public enum ActionType {
        INCREASE_BID, DECREASE_BID, PAUSE, ENABLE, ADJUST_BUDGET
    }
}
