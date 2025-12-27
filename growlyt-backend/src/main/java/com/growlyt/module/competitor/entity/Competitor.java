package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a tracked competitor.
 */
@Entity
@Table(name = "competitors",
    uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "domain"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competitor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String domain;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String industry;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "estimated_size", columnDefinition = "company_size_estimate")
    private CompanySizeEstimate estimatedSize;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "competitor_status")
    @Builder.Default
    private CompetitorStatus status = CompetitorStatus.ACTIVE;

    @Column(name = "tracking_started_at")
    @Builder.Default
    private Instant trackingStartedAt = Instant.now();

    @Column(name = "last_analyzed_at")
    private Instant lastAnalyzedAt;

    @Column(name = "next_analysis_at")
    private Instant nextAnalysisAt;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if the competitor is active.
     */
    public boolean isActive() {
        return status == CompetitorStatus.ACTIVE;
    }

    /**
     * Check if analysis is needed.
     */
    public boolean needsAnalysis() {
        if (lastAnalyzedAt == null) return true;
        if (nextAnalysisAt == null) return true;
        return Instant.now().isAfter(nextAnalysisAt);
    }

    /**
     * Schedule next analysis.
     */
    public void scheduleNextAnalysis(int hoursFromNow) {
        this.nextAnalysisAt = Instant.now().plusSeconds(hoursFromNow * 3600L);
    }

    /**
     * Mark as analyzed.
     */
    public void markAnalyzed() {
        this.lastAnalyzedAt = Instant.now();
        scheduleNextAnalysis(24); // Default: analyze daily
    }

    /**
     * Archive the competitor (soft delete).
     */
    public void archive() {
        this.status = CompetitorStatus.ARCHIVED;
    }

    /**
     * Pause tracking.
     */
    public void pause() {
        this.status = CompetitorStatus.PAUSED;
    }

    /**
     * Resume tracking.
     */
    public void activate() {
        this.status = CompetitorStatus.ACTIVE;
    }
}
