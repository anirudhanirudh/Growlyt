package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Personalization rule for dynamic content.
 */
@Entity
@Table(name = "personalization_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalizationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "is_enabled")
    @Builder.Default
    private Boolean isEnabled = true;

    @Builder.Default
    private Integer priority = 50;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> conditions = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_pages", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> targetPages = new ArrayList<>(List.of("*"));

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private List<Map<String, Object>> changes = new ArrayList<>();

    @Column(name = "start_date")
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Builder.Default
    private Integer impressions = 0;

    @Builder.Default
    private Integer conversions = 0;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Check if the rule is currently active.
     */
    public boolean isActive() {
        if (!isEnabled) {
            return false;
        }
        Instant now = Instant.now();
        if (startDate != null && now.isBefore(startDate)) {
            return false;
        }
        if (endDate != null && now.isAfter(endDate)) {
            return false;
        }
        return true;
    }

    /**
     * Get conversion rate.
     */
    public double getConversionRate() {
        if (impressions == null || impressions == 0) {
            return 0.0;
        }
        return (double) conversions / impressions;
    }
}
