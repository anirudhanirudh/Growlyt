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
 * Entity representing competitor keyword rankings.
 */
@Entity
@Table(name = "competitor_keywords",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "keyword"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(nullable = false, length = 500)
    private String keyword;

    @Column(name = "search_volume")
    private Integer searchVolume;

    @Column(name = "keyword_difficulty")
    private Integer keywordDifficulty;

    @Column(name = "current_position")
    private Integer currentPosition;

    @Column(name = "previous_position")
    private Integer previousPosition;

    @Column(name = "position_change")
    private Integer positionChange;

    @Column(name = "best_position")
    private Integer bestPosition;

    @Column(name = "worst_position")
    private Integer worstPosition;

    @Column(name = "ranking_url", length = 2000)
    private String rankingUrl;

    @Column(name = "is_tracked")
    @Builder.Default
    private Boolean isTracked = false;

    @Column(name = "is_overlapping")
    @Builder.Default
    private Boolean isOverlapping = false;

    @Column(name = "our_position")
    private Integer ourPosition;

    @Column(name = "first_seen_at")
    @Builder.Default
    private Instant firstSeenAt = Instant.now();

    @Column(name = "last_updated_at")
    @Builder.Default
    private Instant lastUpdatedAt = Instant.now();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    /**
     * Update position and track changes.
     */
    public void updatePosition(Integer newPosition) {
        this.previousPosition = this.currentPosition;
        this.currentPosition = newPosition;

        if (previousPosition != null && newPosition != null) {
            this.positionChange = previousPosition - newPosition; // positive = improved
        } else {
            this.positionChange = null;
        }

        // Track best/worst positions
        if (newPosition != null) {
            if (bestPosition == null || newPosition < bestPosition) {
                this.bestPosition = newPosition;
            }
            if (worstPosition == null || newPosition > worstPosition) {
                this.worstPosition = newPosition;
            }
        }

        this.lastUpdatedAt = Instant.now();
    }

    /**
     * Check if position improved.
     */
    public boolean hasImproved() {
        return positionChange != null && positionChange > 0;
    }

    /**
     * Check if position dropped.
     */
    public boolean hasDropped() {
        return positionChange != null && positionChange < 0;
    }

    /**
     * Get estimated traffic based on position.
     */
    public Integer getEstimatedTraffic() {
        if (searchVolume == null || currentPosition == null) return null;

        // CTR estimates by position
        double ctr;
        if (currentPosition == 1) ctr = 0.32;
        else if (currentPosition == 2) ctr = 0.18;
        else if (currentPosition == 3) ctr = 0.11;
        else if (currentPosition <= 5) ctr = 0.06;
        else if (currentPosition <= 10) ctr = 0.03;
        else if (currentPosition <= 20) ctr = 0.015;
        else ctr = 0.005;

        return (int) (searchVolume * ctr);
    }
}
