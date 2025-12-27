package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Entity representing AI-generated strategy recommendations.
 */
@Entity
@Table(name = "strategy_recommendations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StrategyRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id")
    private Competitor competitor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "recommendation_type", nullable = false, columnDefinition = "recommendation_type")
    private RecommendationType recommendationType;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "expected_impact", columnDefinition = "impact_level")
    @Builder.Default
    private ImpactLevel expectedImpact = ImpactLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "effort_level", columnDefinition = "impact_level")
    @Builder.Default
    private ImpactLevel effortLevel = ImpactLevel.MEDIUM;

    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 50;

    @Column(name = "estimated_traffic_gain")
    private Integer estimatedTrafficGain;

    @Column(name = "estimated_time_weeks")
    private Integer estimatedTimeWeeks;

    @Type(JsonType.class)
    @Column(name = "action_items", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> actionItems = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "related_keywords", columnDefinition = "text[]")
    @Builder.Default
    private List<String> relatedKeywords = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "related_content_gap_ids", columnDefinition = "uuid[]")
    @Builder.Default
    private List<UUID> relatedContentGapIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "recommendation_status")
    @Builder.Default
    private RecommendationStatus status = RecommendationStatus.PENDING;

    @Column(name = "actioned_at")
    private Instant actionedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actioned_by")
    private User actionedBy;

    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dismissed_by")
    private User dismissedBy;

    @Column(name = "dismissed_reason", columnDefinition = "TEXT")
    private String dismissedReason;

    @Column(name = "generated_at")
    @Builder.Default
    private Instant generatedAt = Instant.now();

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    /**
     * Calculate priority score based on impact and effort.
     */
    public void calculatePriority() {
        int impactScore = switch (expectedImpact) {
            case HIGH -> 90;
            case MEDIUM -> 60;
            case LOW -> 30;
        };

        int effortPenalty = switch (effortLevel) {
            case HIGH -> 30;
            case MEDIUM -> 15;
            case LOW -> 0;
        };

        this.priority = Math.max(0, Math.min(100, impactScore - effortPenalty));
    }

    /**
     * Accept the recommendation.
     */
    public void accept(User user) {
        this.status = RecommendationStatus.ACCEPTED;
        this.actionedAt = Instant.now();
        this.actionedBy = user;
    }

    /**
     * Mark as in progress.
     */
    public void markInProgress() {
        this.status = RecommendationStatus.IN_PROGRESS;
    }

    /**
     * Mark as completed.
     */
    public void complete() {
        this.status = RecommendationStatus.COMPLETED;
    }

    /**
     * Dismiss the recommendation.
     */
    public void dismiss(User user, String reason) {
        this.status = RecommendationStatus.DISMISSED;
        this.dismissedAt = Instant.now();
        this.dismissedBy = user;
        this.dismissedReason = reason;
    }

    /**
     * Check if recommendation is expired.
     */
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    /**
     * Check if recommendation is actionable.
     */
    public boolean isActionable() {
        return status == RecommendationStatus.PENDING && !isExpired();
    }

    /**
     * Get impact/effort ratio label.
     */
    public String getImpactEffortRatio() {
        if (expectedImpact == ImpactLevel.HIGH && effortLevel == ImpactLevel.LOW) {
            return "Quick Win";
        }
        if (expectedImpact == ImpactLevel.HIGH && effortLevel == ImpactLevel.HIGH) {
            return "Major Project";
        }
        if (expectedImpact == ImpactLevel.LOW && effortLevel == ImpactLevel.LOW) {
            return "Fill In";
        }
        return "Thankless Task";
    }
}
