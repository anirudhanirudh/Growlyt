package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Aggregated form analytics data.
 */
@Entity
@Table(name = "form_analytics",
       uniqueConstraints = @UniqueConstraint(columnNames = {"website_id", "form_id", "date_bucket"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(name = "form_id", nullable = false)
    private String formId;

    @Column(name = "page_url")
    private String pageUrl;

    @Column(name = "date_bucket", nullable = false)
    private LocalDate dateBucket;

    @Column(name = "total_views")
    @Builder.Default
    private Integer totalViews = 0;

    @Column(name = "total_starts")
    @Builder.Default
    private Integer totalStarts = 0;

    @Column(name = "total_submissions")
    @Builder.Default
    private Integer totalSubmissions = 0;

    @Column(name = "total_abandons")
    @Builder.Default
    private Integer totalAbandons = 0;

    @Column(name = "avg_time_to_complete")
    private Integer avgTimeToComplete;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "field_analytics", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> fieldAnalytics = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "drop_off_points", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> dropOffPoints = new ArrayList<>();

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    /**
     * Get conversion rate (submissions / views).
     */
    public double getConversionRate() {
        if (totalViews == null || totalViews == 0) {
            return 0.0;
        }
        return (double) totalSubmissions / totalViews;
    }

    /**
     * Get start rate (starts / views).
     */
    public double getStartRate() {
        if (totalViews == null || totalViews == 0) {
            return 0.0;
        }
        return (double) totalStarts / totalViews;
    }

    /**
     * Get abandonment rate.
     */
    public double getAbandonmentRate() {
        if (totalStarts == null || totalStarts == 0) {
            return 0.0;
        }
        return (double) totalAbandons / totalStarts;
    }
}
