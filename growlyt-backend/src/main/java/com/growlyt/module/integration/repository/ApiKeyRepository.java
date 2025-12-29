package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.ApiKey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ApiKey entity.
 */
@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    /**
     * Find all API keys for an organization.
     */
    List<ApiKey> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId);

    /**
     * Find all API keys for an organization (paginated).
     */
    Page<ApiKey> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find active API keys for an organization.
     */
    List<ApiKey> findByOrganization_IdAndIsActiveTrue(UUID organizationId);

    /**
     * Find API key by prefix (for authentication lookup).
     */
    Optional<ApiKey> findByKeyPrefix(String keyPrefix);

    /**
     * Find API key by hash (for authentication).
     */
    Optional<ApiKey> findByKeyHash(String keyHash);

    /**
     * Find active API key by prefix.
     */
    @Query("SELECT a FROM ApiKey a WHERE a.keyPrefix = :prefix AND a.isActive = true " +
           "AND (a.expiresAt IS NULL OR a.expiresAt > :now)")
    Optional<ApiKey> findActiveByKeyPrefix(@Param("prefix") String prefix, @Param("now") Instant now);

    /**
     * Count active API keys for an organization.
     */
    @Query("SELECT COUNT(a) FROM ApiKey a WHERE a.organization.id = :orgId AND a.isActive = true")
    long countActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Update last used timestamp.
     */
    @Modifying
    @Query("UPDATE ApiKey a SET a.lastUsedAt = :timestamp, a.usageCount = a.usageCount + 1 WHERE a.id = :id")
    void recordUsage(@Param("id") UUID id, @Param("timestamp") Instant timestamp);

    /**
     * Find expired API keys.
     */
    @Query("SELECT a FROM ApiKey a WHERE a.expiresAt IS NOT NULL AND a.expiresAt < :now AND a.isActive = true")
    List<ApiKey> findExpiredKeys(@Param("now") Instant now);

    /**
     * Deactivate expired keys.
     */
    @Modifying
    @Query("UPDATE ApiKey a SET a.isActive = false WHERE a.expiresAt IS NOT NULL AND a.expiresAt < :now AND a.isActive = true")
    int deactivateExpiredKeys(@Param("now") Instant now);

    /**
     * Check if key name exists for organization.
     */
    boolean existsByOrganization_IdAndName(UUID organizationId, String name);
}
