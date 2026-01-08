package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.CmsConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CmsConnection entity operations.
 */
@Repository
public interface CmsConnectionRepository extends JpaRepository<CmsConnection, UUID> {

    /**
     * Find all CMS connections for an organization.
     */
    List<CmsConnection> findByOrganizationId(UUID organizationId);

    /**
     * Find CMS connection by external site ID.
     */
    Optional<CmsConnection> findByExternalSiteId(UUID externalSiteId);

    /**
     * Find CMS connection by ID and organization.
     */
    Optional<CmsConnection> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find CMS connection by external site ID and organization.
     */
    Optional<CmsConnection> findByExternalSiteIdAndOrganizationId(UUID externalSiteId, UUID organizationId);

    /**
     * Check if a CMS connection exists for an external site.
     */
    boolean existsByExternalSiteId(UUID externalSiteId);

    /**
     * Find connections by status.
     */
    List<CmsConnection> findByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Find connected (active) connections for an organization.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.organization.id = :orgId AND c.status = 'CONNECTED'")
    List<CmsConnection> findConnectedByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find connections with errors.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.organization.id = :orgId AND c.status IN ('ERROR', 'EXPIRED')")
    List<CmsConnection> findConnectionsNeedingAttention(@Param("orgId") UUID organizationId);

    /**
     * Find connections with tokens expiring before a threshold.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.tokenExpiresAt IS NOT NULL AND c.tokenExpiresAt < :threshold AND c.status = 'CONNECTED'")
    List<CmsConnection> findConnectionsNeedingTokenRefresh(@Param("threshold") Instant threshold);

    /**
     * Count connections by status for an organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Count all connections for an organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Delete connection by external site ID.
     */
    void deleteByExternalSiteId(UUID externalSiteId);

    /**
     * Find connections by CMS type.
     */
    List<CmsConnection> findByOrganizationIdAndCmsType(UUID organizationId, String cmsType);
}
