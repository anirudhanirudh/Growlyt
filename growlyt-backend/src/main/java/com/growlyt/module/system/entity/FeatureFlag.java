package com.growlyt.module.system.entity;

import io.hypersistence.utils.hibernate.type.array.StringArrayType;
import io.hypersistence.utils.hibernate.type.array.UUIDArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a feature flag for gradual rollouts and A/B testing.
 */
@Entity
@Table(name = "feature_flags", indexes = {
        @Index(name = "idx_feature_flags_key", columnList = "flag_key", unique = true),
        @Index(name = "idx_feature_flags_enabled", columnList = "is_enabled")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeatureFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "flag_key", nullable = false, unique = true)
    private String flagKey;

    @Column(name = "flag_name", nullable = false)
    private String flagName;

    @Column(name = "description")
    private String description;

    @Column(name = "is_enabled", nullable = false)
    @Builder.Default
    private Boolean isEnabled = false;

    @Type(StringArrayType.class)
    @Column(name = "enabled_for_tiers", columnDefinition = "text[]")
    private String[] enabledForTiers;

    @Type(UUIDArrayType.class)
    @Column(name = "enabled_for_users", columnDefinition = "uuid[]")
    private UUID[] enabledForUsers;

    @Type(UUIDArrayType.class)
    @Column(name = "enabled_for_organizations", columnDefinition = "uuid[]")
    private UUID[] enabledForOrganizations;

    @Column(name = "rollout_percentage", nullable = false)
    @Builder.Default
    private Integer rolloutPercentage = 0;

    @Type(JsonType.class)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Check if the flag is enabled for a specific user.
     */
    public boolean isEnabledForUser(UUID userId) {
        if (!isEnabled) {
            return false;
        }
        if (enabledForUsers != null) {
            for (UUID enabledUserId : enabledForUsers) {
                if (enabledUserId.equals(userId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if the flag is enabled for a specific organization.
     */
    public boolean isEnabledForOrganization(UUID organizationId) {
        if (!isEnabled) {
            return false;
        }
        if (enabledForOrganizations != null) {
            for (UUID enabledOrgId : enabledForOrganizations) {
                if (enabledOrgId.equals(organizationId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if the flag is enabled for a specific subscription tier.
     */
    public boolean isEnabledForTier(String tier) {
        if (!isEnabled) {
            return false;
        }
        if (enabledForTiers != null) {
            for (String enabledTier : enabledForTiers) {
                if (enabledTier.equalsIgnoreCase(tier)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if the flag is enabled based on rollout percentage.
     * Uses a deterministic hash based on userId to ensure consistent results.
     */
    public boolean isEnabledByRollout(UUID userId) {
        if (!isEnabled || rolloutPercentage == 0) {
            return false;
        }
        if (rolloutPercentage >= 100) {
            return true;
        }
        // Use userId hash modulo 100 for deterministic rollout
        int bucket = Math.abs(userId.hashCode() % 100);
        return bucket < rolloutPercentage;
    }
}
