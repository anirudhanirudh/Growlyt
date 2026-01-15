package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.CmsConnection;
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
 * Repository for CmsConnection entity operations.
 */
@Repository
public interface CmsConnectionRepository extends JpaRepository<CmsConnection, UUID> {

    /**
     * Find all CMS connections for an organization.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.organization.id = :orgId")
    List<CmsConnection> findByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find CMS connection by external site ID.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.externalSite.id = :siteId")
    Optional<CmsConnection> findByExternalSiteId(@Param("siteId") UUID externalSiteId);

    /**
     * Find CMS connection by external site and organization.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.externalSite.id = :siteId AND c.organization.id = :orgId")
    Optional<CmsConnection> findByExternalSiteIdAndOrganizationId(
            @Param("siteId") UUID externalSiteId,
            @Param("orgId") UUID organizationId);

    /**
     * Find CMS connection by ID and organization.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.id = :id AND c.organization.id = :orgId")
    Optional<CmsConnection> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find CMS connection by organization ID and external site ID.
     */
    default Optional<CmsConnection> findByOrganizationIdAndExternalSiteId(UUID organizationId, UUID externalSiteId) {
        return findByExternalSiteIdAndOrganizationId(externalSiteId, organizationId);
    }

    /**
     * Check if a CMS connection exists for an external site.
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CmsConnection c WHERE c.externalSite.id = :siteId")
    boolean existsByExternalSiteId(@Param("siteId") UUID externalSiteId);

    /**
     * Find connections by status.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.organization.id = :orgId AND c.status = :status")
    List<CmsConnection> findByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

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
    @Query("SELECT COUNT(c) FROM CmsConnection c WHERE c.organization.id = :orgId AND c.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

    /**
     * Count all connections for an organization.
     */
    @Query("SELECT COUNT(c) FROM CmsConnection c WHERE c.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Delete connection by external site ID.
     */
    @Modifying
    @Query("DELETE FROM CmsConnection c WHERE c.externalSite.id = :siteId")
    void deleteByExternalSiteId(@Param("siteId") UUID externalSiteId);

    /**
     * Find connections by CMS type.
     */
    @Query("SELECT c FROM CmsConnection c WHERE c.organization.id = :orgId AND c.cmsType = :cmsType")
    List<CmsConnection> findByOrganizationIdAndCmsType(@Param("orgId") UUID organizationId, @Param("cmsType") String cmsType);
}
