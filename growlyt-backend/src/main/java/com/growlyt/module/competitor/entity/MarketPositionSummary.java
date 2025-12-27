package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Entity representing daily market position summary.
 */
@Entity
@Table(name = "market_position_summaries",
    uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "summary_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketPositionSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "summary_date", nullable = false)
    private LocalDate summaryDate;

    // Share of Voice
    @Column(name = "share_of_voice_percent", precision = 5, scale = 2)
    private BigDecimal shareOfVoicePercent;

    @Column(name = "share_of_voice_keywords")
    private Integer shareOfVoiceKeywords;

    @Column(name = "share_of_voice_rank")
    private Integer shareOfVoiceRank;

    // Content Velocity
    @Column(name = "our_posts_per_week", precision = 5, scale = 2)
    private BigDecimal ourPostsPerWeek;

    @Column(name = "avg_competitor_posts_per_week", precision = 5, scale = 2)
    private BigDecimal avgCompetitorPostsPerWeek;

    @Column(name = "content_velocity_rank")
    private Integer contentVelocityRank;

    // Authority
    @Column(name = "our_authority")
    private Integer ourAuthority;

    @Column(name = "industry_avg_authority", precision = 5, scale = 2)
    private BigDecimal industryAvgAuthority;

    @Column(name = "authority_rank")
    private Integer authorityRank;

    // Traffic
    @Column(name = "our_traffic")
    private Long ourTraffic;

    @Column(name = "total_market_traffic")
    private Long totalMarketTraffic;

    @Column(name = "traffic_rank")
    private Integer trafficRank;

    // Overall
    @Column(name = "overall_market_rank")
    private Integer overallMarketRank;

    @Column(name = "competitor_count")
    private Integer competitorCount;

    @Type(JsonType.class)
    @Column(name = "competitor_rankings", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> competitorRankings = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Calculate share of voice percentage.
     */
    public void calculateShareOfVoice(int ourKeywords, int totalMarketKeywords) {
        if (totalMarketKeywords > 0) {
            this.shareOfVoicePercent = BigDecimal.valueOf((double) ourKeywords / totalMarketKeywords * 100);
            this.shareOfVoiceKeywords = ourKeywords;
        }
    }

    /**
     * Calculate overall market rank.
     */
    public void calculateOverallRank() {
        if (shareOfVoiceRank == null && contentVelocityRank == null &&
            authorityRank == null && trafficRank == null) {
            return;
        }

        int count = 0;
        int sum = 0;

        if (shareOfVoiceRank != null) {
            sum += shareOfVoiceRank;
            count++;
        }
        if (contentVelocityRank != null) {
            sum += contentVelocityRank;
            count++;
        }
        if (authorityRank != null) {
            sum += authorityRank;
            count++;
        }
        if (trafficRank != null) {
            sum += trafficRank;
            count++;
        }

        this.overallMarketRank = count > 0 ? (int) Math.round((double) sum / count) : null;
    }

    /**
     * Add competitor ranking entry.
     */
    public void addCompetitorRanking(UUID competitorId, String name, BigDecimal shareOfVoice, int rank) {
        Map<String, Object> ranking = new HashMap<>();
        ranking.put("competitor_id", competitorId.toString());
        ranking.put("name", name);
        ranking.put("share_of_voice", shareOfVoice);
        ranking.put("rank", rank);
        this.competitorRankings.add(ranking);
    }

    /**
     * Get traffic share percentage.
     */
    public BigDecimal getTrafficSharePercent() {
        if (ourTraffic == null || totalMarketTraffic == null || totalMarketTraffic == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf((double) ourTraffic / totalMarketTraffic * 100);
    }

    /**
     * Check if we are market leader (rank 1).
     */
    public boolean isMarketLeader() {
        return overallMarketRank != null && overallMarketRank == 1;
    }

    /**
     * Get content velocity status compared to average.
     */
    public String getContentVelocityStatus() {
        if (ourPostsPerWeek == null || avgCompetitorPostsPerWeek == null) {
            return "unknown";
        }

        double ratio = ourPostsPerWeek.doubleValue() / avgCompetitorPostsPerWeek.doubleValue();
        if (ratio > 1.2) return "above_average";
        if (ratio < 0.8) return "below_average";
        return "average";
    }
}
