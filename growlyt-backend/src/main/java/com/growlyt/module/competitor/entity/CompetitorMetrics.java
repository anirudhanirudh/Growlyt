package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a snapshot of competitor metrics at a point in time.
 */
@Entity
@Table(name = "competitor_metrics",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "snapshot_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    // Traffic Metrics
    @Column(name = "estimated_monthly_traffic")
    private Long estimatedMonthlyTraffic;

    @Column(name = "traffic_change_percent", precision = 10, scale = 2)
    private BigDecimal trafficChangePercent;

    @Column(name = "traffic_trend", length = 10)
    private String trafficTrend; // up, down, stable

    // Authority Metrics
    @Column(name = "domain_authority")
    private Integer domainAuthority;

    @Column(name = "domain_authority_change")
    private Integer domainAuthorityChange;

    // Keyword Metrics
    @Column(name = "total_keywords")
    private Integer totalKeywords;

    @Column(name = "top_10_keywords")
    private Integer top10Keywords;

    @Column(name = "top_3_keywords")
    private Integer top3Keywords;

    @Column(name = "keywords_gained")
    @Builder.Default
    private Integer keywordsGained = 0;

    @Column(name = "keywords_lost")
    @Builder.Default
    private Integer keywordsLost = 0;

    // Backlink Metrics
    @Column(name = "total_backlinks")
    private Long totalBacklinks;

    @Column(name = "referring_domains")
    private Integer referringDomains;

    @Column(name = "backlinks_gained")
    @Builder.Default
    private Integer backlinksGained = 0;

    @Column(name = "backlinks_lost")
    @Builder.Default
    private Integer backlinksLost = 0;

    // Content Metrics
    @Column(name = "content_count")
    private Integer contentCount;

    @Column(name = "content_published_this_week")
    @Builder.Default
    private Integer contentPublishedThisWeek = 0;

    @Column(name = "publishing_frequency", precision = 5, scale = 2)
    private BigDecimal publishingFrequency; // posts per week

    // Social Metrics
    @Type(JsonType.class)
    @Column(name = "social_followers", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> socialFollowers = new HashMap<>();

    // Advertising
    @Column(name = "estimated_ad_spend", precision = 12, scale = 2)
    private BigDecimal estimatedAdSpend;

    // Metadata
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Calculate traffic trend based on change percentage.
     */
    public static String calculateTrafficTrend(BigDecimal changePercent) {
        if (changePercent == null) return "stable";
        if (changePercent.compareTo(BigDecimal.valueOf(5)) > 0) return "up";
        if (changePercent.compareTo(BigDecimal.valueOf(-5)) < 0) return "down";
        return "stable";
    }
}
