package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Entity representing identified content gaps vs competitors.
 */
@Entity
@Table(name = "content_gaps",
    uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "keyword"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentGap {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 500)
    private String keyword;

    @Column(name = "search_volume")
    private Integer searchVolume;

    @Column(name = "keyword_difficulty")
    private Integer keywordDifficulty;

    @Column(name = "search_intent", length = 50)
    private String searchIntent; // informational, commercial, transactional, navigational

    @Column(name = "competitor_count")
    private Integer competitorCount;

    @Type(JsonType.class)
    @Column(name = "competitors_ranking", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> competitorsRanking = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "top_competitor_id")
    private Competitor topCompetitor;

    @Column(name = "top_competitor_position")
    private Integer topCompetitorPosition;

    @Column(name = "our_position")
    private Integer ourPosition;

    @Column(name = "our_url", length = 2000)
    private String ourUrl;

    @Column(name = "opportunity_score")
    private Integer opportunityScore;

    @Column(name = "opportunity_reason", columnDefinition = "TEXT")
    private String opportunityReason;

    @Column(name = "recommended_action", columnDefinition = "TEXT")
    private String recommendedAction;

    @Column(name = "estimated_traffic_potential")
    private Integer estimatedTrafficPotential;

    @Column(name = "content_age_factor", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal contentAgeFactor = BigDecimal.ONE;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "content_gap_status")
    @Builder.Default
    private ContentGapStatus status = ContentGapStatus.IDENTIFIED;

    @Column(name = "content_brief_id")
    private UUID contentBriefId;

    @Column(name = "article_id")
    private UUID articleId;

    @Column(name = "discovered_at")
    @Builder.Default
    private Instant discoveredAt = Instant.now();

    @Column(name = "status_changed_at")
    private Instant statusChangedAt;

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Calculate opportunity score.
     * Formula: (volume/1000) * (100-difficulty) * (1 + competitorCount*0.1) * ageFactor
     */
    public void calculateOpportunityScore() {
        double volume = searchVolume != null ? searchVolume : 0;
        double difficulty = keywordDifficulty != null ? keywordDifficulty : 50;
        int compCount = competitorCount != null ? competitorCount : 0;
        double ageFactor = contentAgeFactor != null ? contentAgeFactor.doubleValue() : 1.0;

        double score = (volume / 1000.0) * (100 - difficulty) * (1 + compCount * 0.1) * ageFactor;
        this.opportunityScore = (int) Math.min(100, Math.max(0, score));

        // Generate opportunity reason
        generateOpportunityReason();

        // Calculate traffic potential
        calculateTrafficPotential();
    }

    /**
     * Generate human-readable opportunity reason.
     */
    private void generateOpportunityReason() {
        List<String> reasons = new ArrayList<>();

        if (searchVolume != null && searchVolume > 1000) {
            reasons.add("High search volume (" + searchVolume + "/month)");
        }

        if (keywordDifficulty != null && keywordDifficulty < 40) {
            reasons.add("Low competition (KD: " + keywordDifficulty + ")");
        }

        if (competitorCount != null && competitorCount >= 2) {
            reasons.add(competitorCount + " competitors ranking");
        }

        if (contentAgeFactor != null && contentAgeFactor.compareTo(BigDecimal.ONE) > 0) {
            reasons.add("Competitor content is outdated");
        }

        if (ourPosition == null) {
            reasons.add("We don't currently rank for this keyword");
        }

        this.opportunityReason = String.join(". ", reasons);
    }

    /**
     * Calculate estimated traffic potential.
     */
    private void calculateTrafficPotential() {
        if (searchVolume == null) {
            this.estimatedTrafficPotential = null;
            return;
        }

        // Assume we can achieve position 5 on average
        // CTR for position 5 is roughly 6%
        this.estimatedTrafficPotential = (int) (searchVolume * 0.06);
    }

    /**
     * Update status.
     */
    public void updateStatus(ContentGapStatus newStatus) {
        this.status = newStatus;
        this.statusChangedAt = Instant.now();
    }

    /**
     * Check if this is a high opportunity gap.
     */
    public boolean isHighOpportunity() {
        return opportunityScore != null && opportunityScore >= 70;
    }

    /**
     * Add competitor ranking.
     */
    public void addCompetitorRanking(UUID competitorId, String competitorName, Integer position) {
        Map<String, Object> ranking = new HashMap<>();
        ranking.put("competitor_id", competitorId.toString());
        ranking.put("name", competitorName);
        ranking.put("position", position);
        this.competitorsRanking.add(ranking);

        // Update competitor count
        this.competitorCount = this.competitorsRanking.size();

        // Update top competitor if needed
        if (topCompetitorPosition == null || position < topCompetitorPosition) {
            this.topCompetitorPosition = position;
        }
    }
}
