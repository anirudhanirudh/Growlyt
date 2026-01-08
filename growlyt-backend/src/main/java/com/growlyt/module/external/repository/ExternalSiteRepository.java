package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalSite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExternalSite entity operations.
 */
@Repository
public interface ExternalSiteRepository extends JpaRepository<ExternalSite, UUID> {

    /**
     * Find all external sites for an organization.
     */
    List<ExternalSite> findByOrganizationId(UUID organizationId);

    /**
     * Find all external sites for an organization with pagination.
     */
    Page<ExternalSite> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find active external sites for an organization.
     */
    List<ExternalSite> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    /**
     * Find active external sites for an organization with pagination.
     */
    Page<ExternalSite> findByOrganizationIdAndIsActiveTrue(UUID organizationId, Pageable pageable);

    /**
     * Find external site by ID and organization.
     */
    Optional<ExternalSite> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find external site by organization and ID.
     */
    Optional<ExternalSite> findByOrganizationIdAndId(UUID organizationId, UUID id);

    /**
     * Check if external site exists by organization and ID.
     */
    boolean existsByOrganizationIdAndId(UUID organizationId, UUID id);

    /**
     * Find external site by URL and organization.
     */
    Optional<ExternalSite> findByOrganizationIdAndSiteUrl(UUID organizationId, String siteUrl);

    /**
     * Find external sites by type for an organization.
     */
    List<ExternalSite> findByOrganizationIdAndSiteType(UUID organizationId, String siteType);

    /**
     * Find external sites by type for an organization with pagination.
     */
    Page<ExternalSite> findByOrganizationIdAndSiteType(UUID organizationId, String siteType, Pageable pageable);

    /**
     * Check if a site URL already exists for an organization.
     */
    boolean existsByOrganizationIdAndSiteUrl(UUID organizationId, String siteUrl);

    /**
     * Count external sites for an organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Count active external sites for an organization.
     */
    long countByOrganizationIdAndIsActiveTrue(UUID organizationId);

    /**
     * Find verified external sites for an organization.
     */
    List<ExternalSite> findByOrganizationIdAndIsVerifiedTrue(UUID organizationId);

    /**
     * Find unverified external sites for an organization.
     */
    List<ExternalSite> findByOrganizationIdAndIsVerifiedFalse(UUID organizationId);

    /**
     * Find external sites with analytics connected.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organizationId = :orgId AND (e.ga4Connected = true OR e.gscConnected = true)")
    List<ExternalSite> findWithAnalyticsConnected(@Param("orgId") UUID organizationId);

    /**
     * Search external sites by name.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organizationId = :orgId AND LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<ExternalSite> searchByName(@Param("orgId") UUID organizationId, @Param("query") String query, Pageable pageable);

    /**
     * Get site counts by type for an organization.
     */
    @Query("SELECT e.siteType, COUNT(e) FROM ExternalSite e WHERE e.organizationId = :orgId GROUP BY e.siteType")
    List<Object[]> countBySiteType(@Param("orgId") UUID organizationId);
}
