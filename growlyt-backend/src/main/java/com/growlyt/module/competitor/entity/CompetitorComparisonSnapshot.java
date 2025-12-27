package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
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
 * Entity representing historical comparison snapshots between us and a competitor.
 */
@Entity
@Table(name = "competitor_comparison_snapshots",
    uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "competitor_id", "snapshot_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorComparisonSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    // Our Metrics
    @Column(name = "our_traffic")
    private Long ourTraffic;

    @Column(name = "our_keywords")
    private Integer ourKeywords;

    @Column(name = "our_top_10_keywords")
    private Integer ourTop10Keywords;

    @Column(name = "our_domain_authority")
    private Integer ourDomainAuthority;

    @Column(name = "our_content_count")
    private Integer ourContentCount;

    @Column(name = "our_backlinks")
    private Long ourBacklinks;

    // Their Metrics
    @Column(name = "their_traffic")
    private Long theirTraffic;

    @Column(name = "their_keywords")
    private Integer theirKeywords;

    @Column(name = "their_top_10_keywords")
    private Integer theirTop10Keywords;

    @Column(name = "their_domain_authority")
    private Integer theirDomainAuthority;

    @Column(name = "their_content_count")
    private Integer theirContentCount;

    @Column(name = "their_backlinks")
    private Long theirBacklinks;

    // Differences (positive = we're ahead, negative = behind)
    @Column(name = "traffic_diff")
    private Long trafficDiff;

    @Column(name = "traffic_diff_percent", precision = 10, scale = 2)
    private BigDecimal trafficDiffPercent;

    @Column(name = "keywords_diff")
    private Integer keywordsDiff;

    @Column(name = "keywords_diff_percent", precision = 10, scale = 2)
    private BigDecimal keywordsDiffPercent;

    @Column(name = "authority_diff")
    private Integer authorityDiff;

    @Column(name = "content_diff")
    private Integer contentDiff;

    @Column(name = "backlinks_diff")
    private Long backlinksDiff;

    @Column(name = "overall_position", length = 20)
    private String overallPosition; // 'ahead', 'behind', 'competitive'

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Calculate all differences.
     */
    public void calculateDifferences() {
        // Traffic
        if (ourTraffic != null && theirTraffic != null) {
            trafficDiff = ourTraffic - theirTraffic;
            if (theirTraffic > 0) {
                trafficDiffPercent = BigDecimal.valueOf((double) trafficDiff / theirTraffic * 100);
            }
        }

        // Keywords
        if (ourKeywords != null && theirKeywords != null) {
            keywordsDiff = ourKeywords - theirKeywords;
            if (theirKeywords > 0) {
                keywordsDiffPercent = BigDecimal.valueOf((double) keywordsDiff / theirKeywords * 100);
            }
        }

        // Authority
        if (ourDomainAuthority != null && theirDomainAuthority != null) {
            authorityDiff = ourDomainAuthority - theirDomainAuthority;
        }

        // Content
        if (ourContentCount != null && theirContentCount != null) {
            contentDiff = ourContentCount - theirContentCount;
        }

        // Backlinks
        if (ourBacklinks != null && theirBacklinks != null) {
            backlinksDiff = ourBacklinks - theirBacklinks;
        }

        // Determine overall position
        determineOverallPosition();
    }

    /**
     * Determine overall competitive position.
     */
    private void determineOverallPosition() {
        int aheadCount = 0;
        int behindCount = 0;

        if (trafficDiff != null) {
            if (trafficDiff > 0) aheadCount++;
            else if (trafficDiff < 0) behindCount++;
        }

        if (keywordsDiff != null) {
            if (keywordsDiff > 0) aheadCount++;
            else if (keywordsDiff < 0) behindCount++;
        }

        if (authorityDiff != null) {
            if (authorityDiff > 0) aheadCount++;
            else if (authorityDiff < 0) behindCount++;
        }

        if (contentDiff != null) {
            if (contentDiff > 0) aheadCount++;
            else if (contentDiff < 0) behindCount++;
        }

        if (backlinksDiff != null) {
            if (backlinksDiff > 0) aheadCount++;
            else if (backlinksDiff < 0) behindCount++;
        }

        if (aheadCount > behindCount + 1) {
            overallPosition = "ahead";
        } else if (behindCount > aheadCount + 1) {
            overallPosition = "behind";
        } else {
            overallPosition = "competitive";
        }
    }

    /**
     * Check if we are ahead in traffic.
     */
    public boolean isAheadInTraffic() {
        return trafficDiff != null && trafficDiff > 0;
    }

    /**
     * Check if we are ahead overall.
     */
    public boolean isAhead() {
        return "ahead".equals(overallPosition);
    }
}
