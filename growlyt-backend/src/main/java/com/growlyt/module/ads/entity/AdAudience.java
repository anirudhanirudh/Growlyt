package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an ad audience for targeting.
 */
@Entity
@Table(name = "ad_audiences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdAudience {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "audience_type", nullable = false)
    private String audienceType;

    @Column(name = "estimated_size_min")
    private Long estimatedSizeMin;

    @Column(name = "estimated_size_max")
    private Long estimatedSizeMax;

    @Type(JsonType.class)
    @Column(name = "targeting_config", columnDefinition = "jsonb", nullable = false)
    @Builder.Default
    private Map<String, Object> targetingConfig = Map.of();

    @Column(name = "age_min")
    private Integer ageMin;

    @Column(name = "age_max")
    private Integer ageMax;

    @Column(columnDefinition = "TEXT[]")
    @Type(io.hypersistence.utils.hibernate.type.array.ListArrayType.class)
    private List<String> genders;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> interests = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> behaviors = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "job_titles", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> jobTitles = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> industries = new ArrayList<>();

    @Column(name = "source_type")
    private String sourceType;

    @Type(JsonType.class)
    @Column(name = "source_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> sourceConfig = Map.of();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_audience_id")
    private AdAudience sourceAudience;

    @Column(name = "lookalike_percentage")
    private Integer lookalikePercentage;

    @Type(JsonType.class)
    @Column(name = "platform_audience_ids", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> platformAudienceIds = Map.of();

    @Column(name = "use_count")
    @Builder.Default
    private Integer useCount = 0;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public AudienceType getAudienceTypeEnum() {
        try {
            return AudienceType.valueOf(audienceType);
        } catch (Exception e) {
            return null;
        }
    }

    public String getEstimatedSizeDisplay() {
        if (estimatedSizeMin == null && estimatedSizeMax == null) {
            return "Unknown";
        }
        if (estimatedSizeMin != null && estimatedSizeMax != null) {
            return formatNumber(estimatedSizeMin) + " - " + formatNumber(estimatedSizeMax);
        }
        if (estimatedSizeMin != null) {
            return formatNumber(estimatedSizeMin) + "+";
        }
        return "Up to " + formatNumber(estimatedSizeMax);
    }

    private String formatNumber(Long num) {
        if (num >= 1_000_000) {
            return String.format("%.1fM", num / 1_000_000.0);
        } else if (num >= 1_000) {
            return String.format("%.0fK", num / 1_000.0);
        }
        return num.toString();
    }

    public void incrementUseCount() {
        this.useCount = (this.useCount == null ? 0 : this.useCount) + 1;
        this.lastUsedAt = Instant.now();
    }
}
