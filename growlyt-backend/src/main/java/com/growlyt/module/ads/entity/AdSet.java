package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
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
 * Entity representing an ad set / ad group.
 */
@Entity
@Table(name = "ad_sets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdSet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private AdCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "platform_adset_id")
    private String platformAdsetId;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(name = "daily_budget", precision = 12, scale = 2)
    private BigDecimal dailyBudget;

    @Column(name = "lifetime_budget", precision = 12, scale = 2)
    private BigDecimal lifetimeBudget;

    @Column(name = "bid_amount", precision = 12, scale = 2)
    private BigDecimal bidAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audience_id")
    private AdAudience audience;

    @Type(JsonType.class)
    @Column(name = "targeting_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> targetingConfig = Map.of();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> placements = new ArrayList<>();

    @Column(name = "placement_type")
    @Builder.Default
    private String placementType = "AUTOMATIC";

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> keywords = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "negative_keywords", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> negativeKeywords = new ArrayList<>();

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column
    @Builder.Default
    private String status = "DRAFT";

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

    @OneToMany(mappedBy = "adSet", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Ad> ads = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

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

    public void addAd(Ad ad) {
        ads.add(ad);
        ad.setAdSet(this);
    }

    public void removeAd(Ad ad) {
        ads.remove(ad);
        ad.setAdSet(null);
    }
}
