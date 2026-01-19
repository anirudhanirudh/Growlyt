package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoPlatformConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VideoPlatformConnectionRepository extends JpaRepository<VideoPlatformConnection, UUID> {

    /**
     * Find all connections for organization.
     */
    List<VideoPlatformConnection> findByOrganizationIdOrderByPlatformAsc(UUID organizationId);

    /**
     * Find connected platforms for organization.
     */
    @Query("SELECT c FROM VideoPlatformConnection c WHERE c.organization.id = :orgId " +
            "AND c.isConnected = true ORDER BY c.platform ASC")
    List<VideoPlatformConnection> findConnectedByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find connection by organization and platform.
     */
    Optional<VideoPlatformConnection> findByOrganizationIdAndPlatform(UUID organizationId, String platform);

    /**
     * Check if platform is connected for organization.
     */
    boolean existsByOrganizationIdAndPlatformAndIsConnectedTrue(UUID organizationId, String platform);

    /**
     * Find connections needing token refresh.
     */
    @Query("SELECT c FROM VideoPlatformConnection c WHERE c.isConnected = true " +
            "AND c.tokenExpiresAt IS NOT NULL AND c.tokenExpiresAt < :threshold")
    List<VideoPlatformConnection> findNeedingTokenRefresh(@Param("threshold") Instant threshold);

    /**
     * Count connected platforms for organization.
     */
    @Query("SELECT COUNT(c) FROM VideoPlatformConnection c WHERE c.organization.id = :orgId " +
            "AND c.isConnected = true")
    long countConnectedByOrganizationId(@Param("orgId") UUID organizationId);
}
