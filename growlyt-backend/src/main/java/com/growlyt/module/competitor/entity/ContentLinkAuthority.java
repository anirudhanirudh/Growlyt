package com.growlyt.module.competitor.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing calculated link authority metrics for competitor content.
 * Stores PageRank-like scores and hub detection results.
 */
@Entity
@Table(name = "content_link_authority",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "content_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentLinkAuthority {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = false)
    private CompetitorContent content;

    @Column(name = "in_link_count")
    @Builder.Default
    private Integer inLinkCount = 0;

    @Column(name = "out_link_count")
    @Builder.Default
    private Integer outLinkCount = 0;

    @Column(name = "internal_in_links")
    @Builder.Default
    private Integer internalInLinks = 0;

    @Column(name = "internal_out_links")
    @Builder.Default
    private Integer internalOutLinks = 0;

    @Column(name = "external_out_links")
    @Builder.Default
    private Integer externalOutLinks = 0;

    @Column(name = "authority_score", precision = 10, scale = 6)
    @Builder.Default
    private BigDecimal authorityScore = BigDecimal.ZERO;

    @Column(name = "hub_score", precision = 10, scale = 6)
    @Builder.Default
    private BigDecimal hubScore = BigDecimal.ZERO;

    @Column(name = "is_hub_page")
    @Builder.Default
    private Boolean isHubPage = false;

    @Column(name = "is_orphan_page")
    @Builder.Default
    private Boolean isOrphanPage = false;

    @Column(name = "calculated_at")
    @Builder.Default
    private Instant calculatedAt = Instant.now();

    /**
     * Update link counts from graph analysis.
     */
    public void updateLinkCounts(int inLinks, int outLinks, int internalIn, int internalOut, int externalOut) {
        this.inLinkCount = inLinks;
        this.outLinkCount = outLinks;
        this.internalInLinks = internalIn;
        this.internalOutLinks = internalOut;
        this.externalOutLinks = externalOut;
        this.calculatedAt = Instant.now();

        // Detect orphan pages (no internal in-links)
        this.isOrphanPage = internalIn == 0;
    }

    /**
     * Update authority and hub scores.
     */
    public void updateScores(double authority, double hub) {
        this.authorityScore = BigDecimal.valueOf(authority);
        this.hubScore = BigDecimal.valueOf(hub);
        this.calculatedAt = Instant.now();
    }

    /**
     * Evaluate hub page status.
     * Hub pages have significant internal in-links AND out-links.
     */
    public void evaluateHubStatus(double authorityThreshold, double hubThreshold) {
        this.isHubPage = authorityScore.doubleValue() >= authorityThreshold &&
                         hubScore.doubleValue() >= hubThreshold &&
                         internalInLinks >= 3 &&
                         internalOutLinks >= 3;
    }

    /**
     * Get link ratio (in-links / out-links).
     */
    public double getLinkRatio() {
        if (outLinkCount == 0) return inLinkCount > 0 ? Double.MAX_VALUE : 0;
        return (double) inLinkCount / outLinkCount;
    }

    /**
     * Check if this is a high-authority page.
     */
    public boolean isHighAuthority(double threshold) {
        return authorityScore.doubleValue() >= threshold;
    }
}
