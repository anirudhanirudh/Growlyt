package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.Competitor;
import com.growlyt.module.competitor.entity.CompetitorStatus;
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
 * Repository for Competitor entity operations.
 */
@Repository
public interface CompetitorRepository extends JpaRepository<Competitor, UUID> {

    /**
     * Find all active competitors for an organization.
     */
    List<Competitor> findByOrganizationIdAndStatus(UUID organizationId, CompetitorStatus status);

    /**
     * Find all competitors for an organization by status with pagination.
     */
    Page<Competitor> findByOrganizationIdAndStatus(UUID organizationId, CompetitorStatus status, Pageable pageable);

    /**
     * Count competitors by organization and status.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, CompetitorStatus status);

    /**
     * Find all competitors for an organization with pagination.
     */
    Page<Competitor> findByOrganizationIdAndStatusNot(UUID organizationId, CompetitorStatus status, Pageable pageable);

    /**
     * Find competitor by organization and domain.
     */
    Optional<Competitor> findByOrganizationIdAndDomain(UUID organizationId, String domain);

    /**
     * Check if competitor exists by organization and domain.
     */
    boolean existsByOrganizationIdAndDomain(UUID organizationId, String domain);

    /**
     * Count competitors for an organization (excluding archived).
     */
    @Query("SELECT COUNT(c) FROM Competitor c WHERE c.organization.id = :orgId AND c.status != 'ARCHIVED'")
    long countByOrganizationIdExcludingArchived(@Param("orgId") UUID organizationId);

    /**
     * Find primary competitor for an organization.
     */
    Optional<Competitor> findByOrganizationIdAndIsPrimaryTrue(UUID organizationId);

    /**
     * Find competitors due for analysis.
     */
    @Query("SELECT c FROM Competitor c WHERE c.status = 'ACTIVE' AND " +
           "(c.nextAnalysisAt IS NULL OR c.nextAnalysisAt <= :now)")
    List<Competitor> findDueForAnalysis(@Param("now") Instant now);

    /**
     * Find competitors by organization due for analysis.
     */
    @Query("SELECT c FROM Competitor c WHERE c.organization.id = :orgId AND c.status = 'ACTIVE' AND " +
           "(c.nextAnalysisAt IS NULL OR c.nextAnalysisAt <= :now)")
    List<Competitor> findByOrganizationIdDueForAnalysis(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Find all active competitors.
     */
    @Query("SELECT c FROM Competitor c WHERE c.organization.id = :orgId AND c.status = 'ACTIVE' ORDER BY c.isPrimary DESC, c.name ASC")
    List<Competitor> findActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find competitors by organization with search.
     */
    @Query("SELECT c FROM Competitor c WHERE c.organization.id = :orgId AND c.status != 'ARCHIVED' " +
           "AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.domain) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Competitor> searchByOrganizationId(@Param("orgId") UUID organizationId, @Param("search") String search, Pageable pageable);

    /**
     * Find by organization and ID.
     */
    Optional<Competitor> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Get recently analyzed competitors.
     */
    @Query("SELECT c FROM Competitor c WHERE c.organization.id = :orgId AND c.status = 'ACTIVE' " +
           "AND c.lastAnalyzedAt IS NOT NULL ORDER BY c.lastAnalyzedAt DESC")
    List<Competitor> findRecentlyAnalyzed(@Param("orgId") UUID organizationId, Pageable pageable);
}
