package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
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
 * Entity representing triggered competitor alert history.
 */
@Entity
@Table(name = "competitor_alert_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorAlertHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_id")
    private CompetitorAlert alert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id")
    private Competitor competitor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "alert_type", nullable = false, columnDefinition = "alert_type")
    private AlertType alertType;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "severity", columnDefinition = "alert_severity")
    @Builder.Default
    private AlertSeverity severity = AlertSeverity.INFO;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> data = new HashMap<>();

    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "is_actioned")
    @Builder.Default
    private Boolean isActioned = false;

    @Column(name = "actioned_at")
    private Instant actionedAt;

    @Column(name = "action_taken", columnDefinition = "TEXT")
    private String actionTaken;

    @Column(name = "triggered_at")
    @Builder.Default
    private Instant triggeredAt = Instant.now();

    /**
     * Mark the alert as read.
     */
    public void markAsRead() {
        this.isRead = true;
        this.readAt = Instant.now();
    }

    /**
     * Mark the alert as actioned.
     */
    public void markAsActioned(String action) {
        this.isActioned = true;
        this.actionedAt = Instant.now();
        this.actionTaken = action;
    }

    /**
     * Determine severity based on alert type and data.
     */
    public static AlertSeverity determineSeverity(AlertType type, Map<String, Object> data) {
        return switch (type) {
            case CONTENT_PUBLISHED -> AlertSeverity.INFO;
            case RANKING_CHANGE -> {
                Integer change = (Integer) data.get("positionChange");
                if (change != null && change >= 10) yield AlertSeverity.WARNING;
                yield AlertSeverity.INFO;
            }
            case TRAFFIC_CHANGE -> {
                Double change = (Double) data.get("changePercent");
                if (change != null && Math.abs(change) >= 30) yield AlertSeverity.WARNING;
                yield AlertSeverity.INFO;
            }
            case BACKLINK_ACQUIRED -> {
                Integer dr = (Integer) data.get("domainRating");
                if (dr != null && dr >= 60) yield AlertSeverity.WARNING;
                yield AlertSeverity.INFO;
            }
            case NEW_COMPETITOR -> AlertSeverity.INFO;
        };
    }

    /**
     * Generate title based on alert type and data.
     */
    public static String generateTitle(AlertType type, String competitorName, Map<String, Object> data) {
        return switch (type) {
            case CONTENT_PUBLISHED -> competitorName + " published new content";
            case RANKING_CHANGE -> competitorName + " ranking changed for \"" + data.get("keyword") + "\"";
            case TRAFFIC_CHANGE -> competitorName + " traffic changed by " + data.get("changePercent") + "%";
            case BACKLINK_ACQUIRED -> competitorName + " acquired backlink from " + data.get("sourceDomain");
            case NEW_COMPETITOR -> "New competitor detected: " + competitorName;
        };
    }
}
