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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing an individual ad.
 */
@Entity
@Table(name = "ads")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ad {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_set_id", nullable = false)
    private AdSet adSet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "platform_ad_id")
    private String platformAdId;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(name = "ad_format", nullable = false)
    private String adFormat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creative_id")
    private AdCreative creative;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> headlines = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> descriptions = new ArrayList<>();

    @Column(name = "final_url", columnDefinition = "TEXT")
    private String finalUrl;

    @Column(name = "display_url")
    private String displayUrl;

    @Column(name = "tracking_url", columnDefinition = "TEXT")
    private String trackingUrl;

    @Column(name = "cta_type")
    private String ctaType;

    @Column
    @Builder.Default
    private String status = "DRAFT";

    @Column(name = "approval_status")
    private String approvalStatus;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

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

    @Column(precision = 8, scale = 6)
    private BigDecimal ctr;

    @Column(precision = 12, scale = 4)
    private BigDecimal cpc;

    @Column(precision = 12, scale = 2)
    private BigDecimal cpa;

    @Column(precision = 8, scale = 4)
    private BigDecimal roas;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public AdFormat getAdFormatEnum() {
        try {
            return AdFormat.valueOf(adFormat);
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

    public void calculateMetrics() {
        if (impressions != null && impressions > 0) {
            this.ctr = BigDecimal.valueOf(clicks)
                .divide(BigDecimal.valueOf(impressions), 6, java.math.RoundingMode.HALF_UP);
        }
        if (clicks != null && clicks > 0) {
            this.cpc = spend.divide(BigDecimal.valueOf(clicks), 4, java.math.RoundingMode.HALF_UP);
        }
        if (conversions != null && conversions.compareTo(BigDecimal.ZERO) > 0) {
            this.cpa = spend.divide(conversions, 2, java.math.RoundingMode.HALF_UP);
        }
    }

    public boolean canEdit() {
        return getStatusEnum().isEditable();
    }
}
