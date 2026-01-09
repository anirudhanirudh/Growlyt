package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalGscConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExternalGscConnection entity operations.
 */
@Repository
public interface ExternalGscConnectionRepository extends JpaRepository<ExternalGscConnection, UUID> {

    /**
     * Find GSC connection by external site.
     */
    Optional<ExternalGscConnection> findByExternalSiteId(UUID externalSiteId);

    /**
     * Find GSC connection by site and organization.
     */
    Optional<ExternalGscConnection> findByOrganizationIdAndExternalSiteId(
            UUID organizationId, UUID externalSiteId);

    /**
     * Find all GSC connections for an organization.
     */
    List<ExternalGscConnection> findByOrganizationId(UUID organizationId);

    /**
     * Find verified GSC connections.
     */
    @Query("SELECT g FROM ExternalGscConnection g WHERE g.organizationId = :orgId " +
            "AND g.verificationStatus = 'VERIFIED'")
    List<ExternalGscConnection> findVerifiedByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find connections needing token refresh.
     */
    @Query("SELECT g FROM ExternalGscConnection g WHERE g.tokenExpiresAt < :threshold")
    List<ExternalGscConnection> findConnectionsNeedingRefresh(@Param("threshold") Instant threshold);

    /**
     * Find connections that need sync.
     */
    @Query("SELECT g FROM ExternalGscConnection g WHERE g.verificationStatus = 'VERIFIED' " +
            "AND (g.lastSyncAt IS NULL OR g.lastSyncAt < :since)")
    List<ExternalGscConnection> findConnectionsNeedingSync(@Param("since") Instant since);

    /**
     * Check if GSC connection exists for site.
     */
    boolean existsByExternalSiteId(UUID externalSiteId);

    /**
     * Delete GSC connection by site.
     */
    void deleteByExternalSiteId(UUID externalSiteId);
}
