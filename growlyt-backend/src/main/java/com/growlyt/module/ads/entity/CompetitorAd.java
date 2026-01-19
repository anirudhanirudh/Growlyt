package com.growlyt.module.ads.entity;

import com.growlyt.module.competitor.entity.Competitor;
import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing competitor ad intelligence.
 */
@Entity
@Table(name = "competitor_ads")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetitorAd {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id")
    private Competitor competitor;

    @Column(nullable = false)
    private String platform;

    @Column(name = "ad_url", columnDefinition = "TEXT")
    private String adUrl;

    @Column(columnDefinition = "TEXT")
    private String headline;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Type(JsonType.class)
    @Column(name = "estimated_audience", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> estimatedAudience = Map.of();

    @Column(name = "first_seen_at")
    private Instant firstSeenAt;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "estimated_spend_daily", precision = 12, scale = 2)
    private BigDecimal estimatedSpendDaily;

    @Column(name = "engagement_estimate")
    private String engagementEstimate;

    @Column(name = "creative_score")
    private Integer creativeScore;

    @Column(name = "ad_type")
    private String adType;

    @Column(columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> themes;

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

    public long getDaysActive() {
        if (firstSeenAt == null) {
            return 0;
        }
        Instant endDate = lastSeenAt != null ? lastSeenAt : Instant.now();
        return java.time.Duration.between(firstSeenAt, endDate).toDays();
    }
}
