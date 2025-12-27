package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing competitor alert configurations.
 */
@Entity
@Table(name = "competitor_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id")
    private Competitor competitor; // null = applies to all competitors

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "alert_type", nullable = false, columnDefinition = "alert_type")
    private AlertType alertType;

    @Column(name = "threshold_value", precision = 10, scale = 2)
    private BigDecimal thresholdValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "threshold_operator", columnDefinition = "threshold_operator")
    private ThresholdOperator thresholdOperator;

    @Column(name = "is_enabled")
    @Builder.Default
    private Boolean isEnabled = true;

    @Column(name = "notify_email")
    @Builder.Default
    private Boolean notifyEmail = true;

    @Column(name = "notify_in_app")
    @Builder.Default
    private Boolean notifyInApp = true;

    @Column(name = "notify_slack")
    @Builder.Default
    private Boolean notifySlack = false;

    @Column(name = "slack_webhook_url", columnDefinition = "TEXT")
    private String slackWebhookUrl;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if alert applies to a specific competitor.
     */
    public boolean appliesTo(UUID competitorId) {
        return competitor == null || competitor.getId().equals(competitorId);
    }

    /**
     * Evaluate if threshold is met.
     */
    public boolean evaluateThreshold(BigDecimal value) {
        if (thresholdValue == null || thresholdOperator == null || value == null) {
            return false;
        }

        int comparison = value.compareTo(thresholdValue);

        return switch (thresholdOperator) {
            case GT -> comparison > 0;
            case LT -> comparison < 0;
            case EQ -> comparison == 0;
            case GTE -> comparison >= 0;
            case LTE -> comparison <= 0;
            case PCT_CHANGE -> Math.abs(value.doubleValue()) >= thresholdValue.doubleValue();
        };
    }

    /**
     * Get default threshold for alert type.
     */
    public static BigDecimal getDefaultThreshold(AlertType type) {
        return switch (type) {
            case CONTENT_PUBLISHED -> null; // Triggered on any new content
            case RANKING_CHANGE -> BigDecimal.valueOf(5); // 5 position change
            case TRAFFIC_CHANGE -> BigDecimal.valueOf(20); // 20% change
            case BACKLINK_ACQUIRED -> BigDecimal.valueOf(40); // DR 40+
            case NEW_COMPETITOR -> null; // Triggered on any new competitor detection
        };
    }
}
