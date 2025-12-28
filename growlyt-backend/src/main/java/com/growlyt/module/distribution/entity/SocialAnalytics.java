package com.growlyt.module.distribution.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Per-post performance metrics from social platforms.
 */
@Entity
@Table(name = "social_analytics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "social_post_id", nullable = false)
    private UUID socialPostId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "impressions")
    @Builder.Default
    private Integer impressions = 0;

    @Column(name = "reach")
    @Builder.Default
    private Integer reach = 0;

    @Column(name = "engagements")
    @Builder.Default
    private Integer engagements = 0;

    @Column(name = "likes")
    @Builder.Default
    private Integer likes = 0;

    @Column(name = "comments")
    @Builder.Default
    private Integer comments = 0;

    @Column(name = "shares")
    @Builder.Default
    private Integer shares = 0;

    @Column(name = "clicks")
    @Builder.Default
    private Integer clicks = 0;

    @Column(name = "video_views")
    @Builder.Default
    private Integer videoViews = 0;

    @Column(name = "engagement_rate", precision = 5, scale = 4)
    private BigDecimal engagementRate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Calculate engagement rate.
     */
    public void calculateEngagementRate() {
        if (impressions != null && impressions > 0 && engagements != null) {
            this.engagementRate = BigDecimal.valueOf(engagements)
                    .divide(BigDecimal.valueOf(impressions), 4, java.math.RoundingMode.HALF_UP);
        } else {
            this.engagementRate = BigDecimal.ZERO;
        }
    }

    /**
     * Get total engagements (sum of likes, comments, shares).
     */
    public int getTotalEngagements() {
        return (likes != null ? likes : 0) +
               (comments != null ? comments : 0) +
               (shares != null ? shares : 0);
    }
}
