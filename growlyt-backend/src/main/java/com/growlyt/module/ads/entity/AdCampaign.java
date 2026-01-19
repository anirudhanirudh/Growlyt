package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an ad campaign.
 */
@Entity
@Table(name = "ad_campaigns")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_id")
    private AdPlatformConnection connection;

    @Column(nullable = false)
    private String platform;

    @Column(name = "platform_campaign_id")
    private String platformCampaignId;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(nullable = false)
    private String objective;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "daily_budget", precision = 12, scale = 2)
    private BigDecimal dailyBudget;

    @Column(name = "lifetime_budget", precision = 12, scale = 2)
    private BigDecimal lifetimeBudget;

    @Column(name = "budget_type")
    @Builder.Default
    private String budgetType = "DAILY";

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Type(JsonType.class)
    @Column(name = "schedule_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> scheduleConfig = Map.of();

    @Column(name = "bid_strategy", nullable = false)
    private String bidStrategy;

    @Column(name = "target_cpa", precision = 12, scale = 2)
    private BigDecimal targetCpa;

    @Column(name = "target_roas", precision = 6, scale = 2)
    private BigDecimal targetRoas;

    @Column(name = "bid_cap", precision = 12, scale = 2)
    private BigDecimal bidCap;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> locations = new ArrayList<>();

    @Column(columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> languages;

    @Column(columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> devices;

    @Column
    @Builder.Default
    private String status = "DRAFT";

    @Column(name = "approval_status")
    private String approvalStatus;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "total_spend", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalSpend = BigDecimal.ZERO;

    @Column(name = "total_impressions")
    @Builder.Default
    private Long totalImpressions = 0L;

    @Column(name = "total_clicks")
    @Builder.Default
    private Long totalClicks = 0L;

    @Column(name = "total_conversions", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalConversions = BigDecimal.ZERO;

    @Column(name = "total_revenue", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @Type(JsonType.class)
    @Column(name = "ai_recommendations", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> aiRecommendations = new ArrayList<>();

    @Column(name = "optimization_score")
    private Integer optimizationScore;

    @Column(name = "last_optimized_at")
    private Instant lastOptimizedAt;

    @Column(columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> tags;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AdSet> adSets = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public AdPlatform getPlatformEnum() {
        try {
            return AdPlatform.valueOf(platform);
        } catch (Exception e) {
            return null;
        }
    }

    public CampaignObjective getObjectiveEnum() {
        try {
            return CampaignObjective.valueOf(objective);
        } catch (Exception e) {
            return null;
        }
    }

    public BidStrategy getBidStrategyEnum() {
        try {
            return BidStrategy.valueOf(bidStrategy);
        } catch (Exception e) {
            return null;
        }
    }

    public AdStatus getStatusEnum() {
        try {
            return AdStatus.valueOf(status);
        } catch (Exception e) {
            return AdStatus.DRAFT;
        }
    }

    public BigDecimal getCtr() {
        if (totalImpressions == null || totalImpressions == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(totalClicks)
            .divide(BigDecimal.valueOf(totalImpressions), 6, java.math.RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }

    public BigDecimal getCpc() {
        if (totalClicks == null || totalClicks == 0) {
            return BigDecimal.ZERO;
        }
        return totalSpend.divide(BigDecimal.valueOf(totalClicks), 4, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getRoas() {
        if (totalSpend == null || totalSpend.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(totalSpend, 4, java.math.RoundingMode.HALF_UP);
    }

    public boolean canEdit() {
        return getStatusEnum().isEditable();
    }

    public boolean canLaunch() {
        return getStatusEnum().isLaunchable();
    }

    public void addAdSet(AdSet adSet) {
        adSets.add(adSet);
        adSet.setCampaign(this);
    }

    public void removeAdSet(AdSet adSet) {
        adSets.remove(adSet);
        adSet.setCampaign(null);
    }
}
