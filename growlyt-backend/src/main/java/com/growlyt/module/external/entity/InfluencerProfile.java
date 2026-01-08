package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Influencer/creator profile entity.
 */
@Entity
@Table(name = "influencer_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfluencerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "niche", length = 100)
    private String niche;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "sub_niches", columnDefinition = "text[]")
    @Builder.Default
    private List<String> subNiches = new ArrayList<>();

    @Column(name = "total_followers")
    @Builder.Default
    private Integer totalFollowers = 0;

    @Column(name = "primary_platform", length = 50)
    private String primaryPlatform;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "platforms_connected", columnDefinition = "text[]")
    @Builder.Default
    private List<String> platformsConnected = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "content_pillars", columnDefinition = "text[]")
    @Builder.Default
    private List<String> contentPillars = new ArrayList<>();

    @Column(name = "posting_frequency", length = 50)
    private String postingFrequency;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "best_posting_times", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> bestPostingTimes = Map.of();

    @Column(name = "avg_engagement_rate", precision = 5, scale = 2)
    private BigDecimal avgEngagementRate;

    @Column(name = "avg_reach")
    private Integer avgReach;

    @Column(name = "avg_impressions")
    private Integer avgImpressions;

    @Column(name = "growth_rate_30d", precision = 5, scale = 2)
    private BigDecimal growthRate30d;

    @Column(name = "follower_goal")
    private Integer followerGoal;

    @Column(name = "engagement_goal", precision = 5, scale = 2)
    private BigDecimal engagementGoal;

    @Column(name = "content_goal_weekly")
    private Integer contentGoalWeekly;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "settings", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
