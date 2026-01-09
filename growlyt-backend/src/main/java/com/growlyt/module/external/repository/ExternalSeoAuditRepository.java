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
    Optional<ExternalSeoAudit> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find audits for an organization.
     */
    Page<ExternalSeoAudit> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find audits for a site.
     */
    Page<ExternalSeoAudit> findByExternalSiteId(UUID siteId, Pageable pageable);

    /**
     * Find audits for a site in an organization.
     */
    Page<ExternalSeoAudit> findByOrganizationIdAndExternalSiteId(
            UUID organizationId, UUID siteId, Pageable pageable);

    /**
     * Find latest completed audit for a site.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.externalSiteId = :siteId " +
            "AND a.status = 'COMPLETED' ORDER BY a.completedAt DESC LIMIT 1")
    Optional<ExternalSeoAudit> findLatestCompletedByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Find in-progress audits.
     */
    List<ExternalSeoAudit> findByStatus(String status);

    /**
     * Find in-progress audits for an organization.
     */
    List<ExternalSeoAudit> findByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Check if a site has an in-progress audit.
     */
    boolean existsByExternalSiteIdAndStatus(UUID siteId, String status);

    /**
     * Count audits for an organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Count audits by status for an organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Find audits created after a date.
     */
    List<ExternalSeoAudit> findByOrganizationIdAndCreatedAtAfter(
            UUID organizationId, Instant after);

    /**
     * Find recent audits for an organization.
     */
    @Query("SELECT a FROM ExternalSeoAudit a WHERE a.organizationId = :orgId " +
            "ORDER BY a.createdAt DESC")
    List<ExternalSeoAudit> findRecentByOrganizationId(
            @Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Get average scores for a site.
     */
    @Query("SELECT AVG(a.overallScore) FROM ExternalSeoAudit a " +
            "WHERE a.externalSiteId = :siteId AND a.status = 'COMPLETED'")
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
