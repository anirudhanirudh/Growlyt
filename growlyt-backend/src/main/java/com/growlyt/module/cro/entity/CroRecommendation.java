package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * AI-generated CRO recommendation.
 */
@Entity
@Table(name = "cro_recommendations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CroRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(name = "page_url")
    private String pageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommendation_type", nullable = false)
    private RecommendationType recommendationType;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    private String evidence;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "suggested_changes", columnDefinition = "jsonb")
    private List<Map<String, Object>> suggestedChanges;

    @Enumerated(EnumType.STRING)
    @Column(name = "expected_impact")
    private ImpactLevel expectedImpact;

    @Enumerated(EnumType.STRING)
    @Column(name = "effort_level")
    private ImpactLevel effortLevel;

    @Builder.Default
    private Integer priority = 50;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RecommendationStatus status = RecommendationStatus.PENDING;

    @Column(name = "related_experiment_id")
    private UUID relatedExperimentId;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @Column(name = "actioned_at")
    private Instant actionedAt;

    @Column(name = "actioned_by")
    private UUID actionedBy;

    @Column(name = "dismissed_reason")
    private String dismissedReason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @PrePersist
    protected void onCreate() {
        generatedAt = Instant.now();
    }

    /**
     * Mark recommendation as testing.
     */
    public void startTesting(UUID experimentId) {
        this.status = RecommendationStatus.TESTING;
        this.relatedExperimentId = experimentId;
        this.actionedAt = Instant.now();
    }

    /**
     * Mark recommendation as implemented.
     */
    public void markImplemented(UUID userId) {
        this.status = RecommendationStatus.IMPLEMENTED;
        this.actionedAt = Instant.now();
        this.actionedBy = userId;
    }

    /**
     * Dismiss the recommendation.
     */
    public void dismiss(UUID userId, String reason) {
        this.status = RecommendationStatus.DISMISSED;
        this.actionedAt = Instant.now();
        this.actionedBy = userId;
        this.dismissedReason = reason;
    }
}
