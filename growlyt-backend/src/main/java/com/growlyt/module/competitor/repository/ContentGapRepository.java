package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.ContentGap;
import com.growlyt.module.competitor.entity.ContentGapStatus;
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
 * Repository for ContentGap entity operations.
 */
@Repository
public interface ContentGapRepository extends JpaRepository<ContentGap, UUID> {

    /**
     * Find gaps by organization with pagination.
     */
    Page<ContentGap> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find gap by organization and keyword.
     */
    Optional<ContentGap> findByOrganizationIdAndKeyword(UUID organizationId, String keyword);

    /**
     * Find gaps by status.
     */
    List<ContentGap> findByOrganizationIdAndStatus(UUID organizationId, ContentGapStatus status);

    /**
     * Find high opportunity gaps.
     */
    @Query("SELECT g FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.opportunityScore >= :minScore AND g.status = 'IDENTIFIED' " +
           "ORDER BY g.opportunityScore DESC")
    List<ContentGap> findHighOpportunityGaps(
        @Param("orgId") UUID organizationId,
        @Param("minScore") int minScore,
        Pageable pageable
    );

    /**
     * Find gaps by volume range.
     */
    @Query("SELECT g FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.searchVolume >= :minVolume " +
           "AND (:maxDifficulty IS NULL OR g.keywordDifficulty <= :maxDifficulty) " +
           "AND g.status IN :statuses " +
           "ORDER BY g.opportunityScore DESC")
    Page<ContentGap> findFilteredGaps(
        @Param("orgId") UUID organizationId,
        @Param("minVolume") int minVolume,
        @Param("maxDifficulty") Integer maxDifficulty,
        @Param("statuses") List<ContentGapStatus> statuses,
        Pageable pageable
    );

    /**
     * Count gaps by status.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, ContentGapStatus status);

    /**
     * Count high opportunity gaps.
     */
    @Query("SELECT COUNT(g) FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.opportunityScore >= :minScore AND g.status = 'IDENTIFIED'")
    long countHighOpportunityGaps(@Param("orgId") UUID organizationId, @Param("minScore") int minScore);

    /**
     * Find top opportunity gaps.
     */
    @Query("SELECT g FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.status = 'IDENTIFIED' " +
           "ORDER BY g.opportunityScore DESC")
    List<ContentGap> findTopOpportunities(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find top opportunity gaps with limit.
     */
    default List<ContentGap> findTopOpportunities(UUID organizationId, int limit) {
        return findTopOpportunities(organizationId, Pageable.ofSize(limit));
    }

    /**
     * Find gaps for a specific competitor.
     */
    @Query("SELECT g FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.topCompetitor.id = :competitorId ORDER BY g.opportunityScore DESC")
    List<ContentGap> findByOrganizationIdAndTopCompetitorId(
        @Param("orgId") UUID organizationId,
        @Param("competitorId") UUID competitorId
    );

    /**
     * Find gap by ID and organization.
     */
    Optional<ContentGap> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Get search intent distribution.
     */
    @Query("SELECT g.searchIntent, COUNT(g) FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.status = 'IDENTIFIED' GROUP BY g.searchIntent")
    List<Object[]> getSearchIntentDistribution(@Param("orgId") UUID organizationId);

    /**
     * Get total estimated traffic potential.
     */
    @Query("SELECT SUM(g.estimatedTrafficPotential) FROM ContentGap g WHERE g.organization.id = :orgId " +
           "AND g.status = 'IDENTIFIED'")
    Long getTotalTrafficPotential(@Param("orgId") UUID organizationId);
}
