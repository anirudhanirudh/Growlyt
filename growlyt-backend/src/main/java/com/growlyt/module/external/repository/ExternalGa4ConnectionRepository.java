package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalGa4Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExternalGa4Connection entity operations.
 */
@Repository
public interface ExternalGa4ConnectionRepository extends JpaRepository<ExternalGa4Connection, UUID> {

    /**
     * Find GA4 connection by external site.
     */
    Optional<ExternalGa4Connection> findByExternalSiteId(UUID externalSiteId);

    /**
     * Find GA4 connection by site and organization.
     */
    Optional<ExternalGa4Connection> findByOrganizationIdAndExternalSiteId(
            UUID organizationId, UUID externalSiteId);

    /**
     * Find all GA4 connections for an organization.
     */
    List<ExternalGa4Connection> findByOrganizationId(UUID organizationId);

    /**
     * Find synced GA4 connections.
     */
    @Query("SELECT g FROM ExternalGa4Connection g WHERE g.organizationId = :orgId " +
            "AND g.syncStatus = 'SYNCED'")
    List<ExternalGa4Connection> findSyncedByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find connections needing token refresh.
     */
    @Query("SELECT g FROM ExternalGa4Connection g WHERE g.tokenExpiresAt < :threshold")
    List<ExternalGa4Connection> findConnectionsNeedingRefresh(@Param("threshold") Instant threshold);

    /**
     * Find connections that need sync.
     */
    @Query("SELECT g FROM ExternalGa4Connection g WHERE g.syncStatus = 'SYNCED' " +
            "AND (g.lastSyncAt IS NULL OR g.lastSyncAt < :since)")
    List<ExternalGa4Connection> findConnectionsNeedingSync(@Param("since") Instant since);

    /**
     * Check if GA4 connection exists for site.
     */
    boolean existsByExternalSiteId(UUID externalSiteId);

    /**
     * Delete GA4 connection by site.
     */
    void deleteByExternalSiteId(UUID externalSiteId);
}
