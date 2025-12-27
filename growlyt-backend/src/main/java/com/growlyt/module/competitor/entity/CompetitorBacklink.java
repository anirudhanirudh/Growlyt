package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing competitor backlinks.
 */
@Entity
@Table(name = "competitor_backlinks",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "source_url", "target_url"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorBacklink {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(name = "source_url", nullable = false, length = 2000)
    private String sourceUrl;

    @Column(name = "source_domain", nullable = false)
    private String sourceDomain;

    @Column(name = "target_url", length = 2000)
    private String targetUrl;

    @Column(name = "anchor_text", length = 500)
    private String anchorText;

    @Column(name = "domain_rating")
    private Integer domainRating;

    @Column(name = "page_authority")
    private Integer pageAuthority;

    @Column(name = "is_dofollow")
    @Builder.Default
    private Boolean isDofollow = true;

    @Column(name = "is_image_link")
    @Builder.Default
    private Boolean isImageLink = false;

    @Column(name = "is_opportunity")
    @Builder.Default
    private Boolean isOpportunity = false;

    @Column(name = "opportunity_score")
    private Integer opportunityScore;

    @Column(name = "we_have_link")
    @Builder.Default
    private Boolean weHaveLink = false;

    @Column(name = "first_seen_at")
    @Builder.Default
    private Instant firstSeenAt = Instant.now();

    @Column(name = "last_seen_at")
    @Builder.Default
    private Instant lastSeenAt = Instant.now();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    /**
     * Extract domain from URL.
     */
    public static String extractDomain(String url) {
        if (url == null) return null;
        try {
            String domain = url.replaceAll("^(https?://)?", "")
                              .replaceAll("^www\\.", "")
                              .split("/")[0]
                              .split("\\?")[0];
            return domain.toLowerCase();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Calculate opportunity score based on domain rating and whether we have link.
     */
    public void calculateOpportunityScore() {
        if (weHaveLink || !isDofollow) {
            this.opportunityScore = 0;
            this.isOpportunity = false;
            return;
        }

        int score = 0;

        // Domain rating contributes up to 60 points
        if (domainRating != null) {
            score += Math.min(60, domainRating);
        }

        // Dofollow adds 20 points
        if (isDofollow) {
            score += 20;
        }

        // Non-image link adds 10 points
        if (!isImageLink) {
            score += 10;
        }

        // Page authority adds up to 10 points
        if (pageAuthority != null) {
            score += Math.min(10, pageAuthority / 10);
        }

        this.opportunityScore = Math.min(100, score);
        this.isOpportunity = score >= 40; // Minimum threshold for opportunity
    }

    /**
     * Update last seen timestamp.
     */
    public void markSeen() {
        this.lastSeenAt = Instant.now();
    }
}
