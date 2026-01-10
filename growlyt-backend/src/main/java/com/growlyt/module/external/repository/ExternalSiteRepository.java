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
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId")
    List<ExternalSite> findByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find all external sites for an organization with pagination.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId")
    Page<ExternalSite> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find active external sites for an organization.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.isActive = true")
    List<ExternalSite> findByOrganizationIdAndIsActiveTrue(@Param("orgId") UUID organizationId);

    /**
     * Find active external sites for an organization with pagination.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.isActive = true")
    Page<ExternalSite> findByOrganizationIdAndIsActiveTrue(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find external site by ID and organization.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.id = :id AND e.organization.id = :orgId")
    Optional<ExternalSite> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find external site by organization and ID.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.id = :id")
    Optional<ExternalSite> findByOrganizationIdAndId(@Param("orgId") UUID organizationId, @Param("id") UUID id);

    /**
     * Check if external site exists by organization and ID.
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM ExternalSite e WHERE e.organization.id = :orgId AND e.id = :id")
    boolean existsByOrganizationIdAndId(@Param("orgId") UUID organizationId, @Param("id") UUID id);

    /**
     * Find external site by URL and organization.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.siteUrl = :siteUrl")
    Optional<ExternalSite> findByOrganizationIdAndSiteUrl(@Param("orgId") UUID organizationId, @Param("siteUrl") String siteUrl);

    /**
     * Find external sites by type for an organization.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.siteType = :siteType")
    List<ExternalSite> findByOrganizationIdAndSiteType(@Param("orgId") UUID organizationId, @Param("siteType") String siteType);

    /**
     * Find external sites by type for an organization with pagination.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.siteType = :siteType")
    Page<ExternalSite> findByOrganizationIdAndSiteType(@Param("orgId") UUID organizationId, @Param("siteType") String siteType, Pageable pageable);

    /**
     * Check if a site URL already exists for an organization.
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM ExternalSite e WHERE e.organization.id = :orgId AND e.siteUrl = :siteUrl")
    boolean existsByOrganizationIdAndSiteUrl(@Param("orgId") UUID organizationId, @Param("siteUrl") String siteUrl);

    /**
     * Count external sites for an organization.
     */
    @Query("SELECT COUNT(e) FROM ExternalSite e WHERE e.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Count active external sites for an organization.
     */
    @Query("SELECT COUNT(e) FROM ExternalSite e WHERE e.organization.id = :orgId AND e.isActive = true")
    long countByOrganizationIdAndIsActiveTrue(@Param("orgId") UUID organizationId);

    /**
     * Find verified external sites for an organization.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.isVerified = true")
    List<ExternalSite> findByOrganizationIdAndIsVerifiedTrue(@Param("orgId") UUID organizationId);

    /**
     * Find unverified external sites for an organization.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND e.isVerified = false")
    List<ExternalSite> findByOrganizationIdAndIsVerifiedFalse(@Param("orgId") UUID organizationId);

    /**
     * Find external sites with analytics connected.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND (e.ga4Connected = true OR e.gscConnected = true)")
    List<ExternalSite> findWithAnalyticsConnected(@Param("orgId") UUID organizationId);

    /**
     * Search external sites by name.
     */
    @Query("SELECT e FROM ExternalSite e WHERE e.organization.id = :orgId AND LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<ExternalSite> searchByName(@Param("orgId") UUID organizationId, @Param("query") String query, Pageable pageable);

    /**
     * Get site counts by type for an organization.
     */
    @Query("SELECT e.siteType, COUNT(e) FROM ExternalSite e WHERE e.organization.id = :orgId GROUP BY e.siteType")
    List<Object[]> countBySiteType(@Param("orgId") UUID organizationId);
}
