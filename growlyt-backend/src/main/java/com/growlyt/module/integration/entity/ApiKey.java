package com.growlyt.module.integration.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing an API key for external access.
 */
@Entity
@Table(name = "api_keys")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "key_prefix", nullable = false, length = 12)
    private String keyPrefix;

    @Column(name = "key_hash", nullable = false, length = 255)
    private String keyHash;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> scopes = new ArrayList<>(List.of("read"));

    @Column(name = "rate_limit")
    @Builder.Default
    private Integer rateLimit = 1000;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "usage_count")
    @Builder.Default
    private Long usageCount = 0L;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    /**
     * Check if the API key is valid (active and not expired).
     */
    public boolean isValid() {
        if (!Boolean.TRUE.equals(isActive)) {
            return false;
        }
        if (expiresAt != null && Instant.now().isAfter(expiresAt)) {
            return false;
        }
        return true;
    }

    /**
     * Check if the API key has a specific scope.
     */
    public boolean hasScope(String scope) {
        if (scopes == null) {
            return false;
        }
        return scopes.contains("*") || scopes.contains(scope) || scopes.contains("admin");
    }

    /**
     * Record usage of the API key.
     */
    public void recordUsage() {
        this.lastUsedAt = Instant.now();
        this.usageCount = (usageCount != null ? usageCount : 0L) + 1;
    }

    /**
     * Get masked key for display.
     */
    public String getMaskedKey() {
        return keyPrefix + "****";
    }
}
