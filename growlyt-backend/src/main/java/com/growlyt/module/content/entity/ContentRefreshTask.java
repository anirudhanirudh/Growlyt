package com.growlyt.module.content.entity;

import com.growlyt.module.auth.entity.User;
import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Content refresh task for tracking content that needs updating.
 */
@Entity
@Table(name = "content_refresh_tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentRefreshTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "trigger_type", nullable = false)
    private String triggerType;

    @Type(JsonType.class)
    @Column(name = "trigger_details", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> triggerDetails = new HashMap<>();

    @Column
    @Builder.Default
    private Integer priority = 50;

    @Column(name = "impact_score")
    private Integer impactScore;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<RefreshRecommendation> recommendations = new ArrayList<>();

    @Column
    @Builder.Default
    private String status = "PENDING";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Type(JsonType.class)
    @Column(name = "before_metrics", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> beforeMetrics = new HashMap<>();

    @Type(JsonType.class)
    @Column(name = "after_metrics", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> afterMetrics = new HashMap<>();

    @Column(name = "completed_at")
    private Instant completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Trigger type constants
    public static final String TRIGGER_RANKING_DROP = "RANKING_DROP";
    public static final String TRIGGER_TRAFFIC_DECLINE = "TRAFFIC_DECLINE";
    public static final String TRIGGER_OUTDATED = "OUTDATED";
    public static final String TRIGGER_COMPETITOR_UPDATE = "COMPETITOR_UPDATE";
    public static final String TRIGGER_CONTENT_DECAY = "CONTENT_DECAY";
    public static final String TRIGGER_MANUAL = "MANUAL";

    // Status constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_SKIPPED = "SKIPPED";

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RefreshRecommendation {
        private String type;
        private String description;
        private String effort; // LOW, MEDIUM, HIGH
        private String impact; // LOW, MEDIUM, HIGH
    }

    // Business methods

    public void start() {
        this.status = STATUS_IN_PROGRESS;
    }

    public void complete(Map<String, Object> afterMetrics) {
        this.status = STATUS_COMPLETED;
        this.completedAt = Instant.now();
        this.afterMetrics = afterMetrics;
    }

    public void skip(String reason) {
        this.status = STATUS_SKIPPED;
        this.triggerDetails.put("skipReason", reason);
        this.completedAt = Instant.now();
    }

    public boolean isHighPriority() {
        return priority != null && priority >= 80;
    }

    public boolean isMediumPriority() {
        return priority != null && priority >= 50 && priority < 80;
    }

    public boolean isLowPriority() {
        return priority == null || priority < 50;
    }
}
