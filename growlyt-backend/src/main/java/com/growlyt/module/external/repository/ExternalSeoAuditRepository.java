package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalSeoAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExternalSeoAudit entity operations.
 */
@Repository
public interface ExternalSeoAuditRepository extends JpaRepository<ExternalSeoAudit, UUID> {

    /**
     * Find audit by ID and organization.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.id = :id AND a.organization.id = :orgId")
    Optional<ExternalSeoAudit> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find audit by ID with eagerly loaded external site and organization (for async operations).
     */
    @Query("SELECT a FROM ExternalSeoAudit a JOIN FETCH a.externalSite JOIN FETCH a.organization WHERE a.id = :id")
    Optional<ExternalSeoAudit> findByIdWithExternalSite(@Param("id") UUID id);

    /**
     * Find audits for an organization.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.organization.id = :orgId")
    Page<ExternalSeoAudit> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find audits for a site.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId")
    Page<ExternalSeoAudit> findByExternalSiteId(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find audits for a site in an organization.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.organization.id = :orgId AND a.externalSite.id = :siteId")
    Page<ExternalSeoAudit> findByOrganizationIdAndExternalSiteId(
            @Param("orgId") UUID organizationId, @Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find latest completed audit for a site.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "AND a.status = 'COMPLETED' ORDER BY a.completedAt DESC LIMIT 1")
    Optional<ExternalSeoAudit> findLatestCompletedByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Find latest audit for a site (any status).
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "ORDER BY a.createdAt DESC LIMIT 1")
    Optional<ExternalSeoAudit> findLatestByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Find latest two audits for a site (for comparison).
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "ORDER BY a.createdAt DESC")
    List<ExternalSeoAudit> findLatestTwoByExternalSiteId(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Convenience method to find latest two audits.
     */
    default List<ExternalSeoAudit> findLatestTwoByExternalSiteId(UUID siteId) {
        return findLatestTwoByExternalSiteId(siteId, Pageable.ofSize(2));
    }

    /**
     * Find audits for a site in date range.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "AND a.createdAt BETWEEN :startDate AND :endDate ORDER BY a.createdAt")
    List<ExternalSeoAudit> findByExternalSiteIdAndDateRange(
            @Param("siteId") UUID siteId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    /**
     * Find in-progress audits.
     */
    List<ExternalSeoAudit> findByStatus(String status);

    /**
     * Find in-progress audits for an organization.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.organization.id = :orgId AND a.status = :status")
    List<ExternalSeoAudit> findByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

    /**
     * Check if a site has an in-progress audit.
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId AND a.status = :status")
    boolean existsByExternalSiteIdAndStatus(@Param("siteId") UUID siteId, @Param("status") String status);

    /**
     * Count audits for an organization.
     */
    @Query("SELECT COUNT(a) FROM ExternalSeoAudit a WHERE a.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Count audits by status for an organization.
     */
    @Query("SELECT COUNT(a) FROM ExternalSeoAudit a WHERE a.organization.id = :orgId AND a.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

    /**
     * Count audits for a specific site in an organization.
     */
    @Query("SELECT COUNT(a) FROM ExternalSeoAudit a WHERE a.organization.id = :orgId AND a.externalSite.id = :siteId")
    long countByOrganizationIdAndExternalSiteId(@Param("orgId") UUID organizationId, @Param("siteId") UUID siteId);

    /**
     * Count audits by status for a specific site in an organization.
     */
    @Query("SELECT COUNT(a) FROM ExternalSeoAudit a WHERE a.organization.id = :orgId AND a.externalSite.id = :siteId AND a.status = :status")
    long countByOrganizationIdAndExternalSiteIdAndStatus(@Param("orgId") UUID organizationId, @Param("siteId") UUID siteId, @Param("status") String status);

    /**
     * Find audits created after a date.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.organization.id = :orgId AND a.createdAt > :after")
    List<ExternalSeoAudit> findByOrganizationIdAndCreatedAtAfter(
            @Param("orgId") UUID organizationId, @Param("after") Instant after);

    /**
     * Find recent audits for an organization.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.organization.id = :orgId " +
            "ORDER BY a.createdAt DESC")
    List<ExternalSeoAudit> findRecentByOrganizationId(
            @Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find recent audits for a site.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "ORDER BY a.createdAt DESC")
    List<ExternalSeoAudit> findRecentBySiteId(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find latest audit for a site (any status).
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "ORDER BY a.createdAt DESC LIMIT 1")
    Optional<ExternalSeoAudit> findLatestBySiteId(@Param("siteId") UUID siteId);

    /**
     * Find completed audits since a given date.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSite.id = :siteId " +
            "AND a.status = 'COMPLETED' AND a.createdAt >= :since ORDER BY a.createdAt")
    List<ExternalSeoAudit> findCompletedAuditsSince(@Param("siteId") UUID siteId, @Param("since") Instant since);

    /**
     * Get average scores for a site.
     */
    @Query("SELECT AVG(a.overallScore) FROM ExternalSeoAudit a " +
            "WHERE a.externalSite.id = :siteId AND a.status = 'COMPLETED'")
    Double getAverageOverallScoreByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Find audits that need cleanup (failed/old).
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE " +
            "(a.status = 'IN_PROGRESS' AND a.startedAt < :staleThreshold) OR " +
            "(a.status = 'FAILED' AND a.createdAt < :cleanupThreshold)")
    List<ExternalSeoAudit> findAuditsNeedingCleanup(
            @Param("staleThreshold") Instant staleThreshold,
            @Param("cleanupThreshold") Instant cleanupThreshold);
}
