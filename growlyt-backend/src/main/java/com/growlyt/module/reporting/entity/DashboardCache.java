package com.growlyt.module.reporting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Cache for expensive dashboard queries to ensure < 2s load time.
 */
@Entity
@Table(name = "dashboard_cache",
       uniqueConstraints = @UniqueConstraint(columnNames = {"organization_id", "cache_key"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardCache {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "cache_key", nullable = false, length = 100)
    private String cacheKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "cache_data", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> cacheData;

    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(name = "period_end")
    private LocalDate periodEnd;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if cache entry is expired.
     */
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
