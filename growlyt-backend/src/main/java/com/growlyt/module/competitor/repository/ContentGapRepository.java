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
    @Query(value = "SELECT * FROM content_gaps WHERE organization_id = :orgId " +
           "AND opportunity_score >= :minScore AND status = 'IDENTIFIED' " +
           "ORDER BY opportunity_score DESC", nativeQuery = true)
    List<ContentGap> findHighOpportunityGaps(
        @Param("orgId") UUID organizationId,
        @Param("minScore") int minScore,
        Pageable pageable
    );

    /**
     * Find gaps by volume range.
     */
    @Query(value = "SELECT * FROM content_gaps WHERE organization_id = :orgId " +
           "AND search_volume >= :minVolume " +
           "AND (:maxDifficulty IS NULL OR keyword_difficulty <= :maxDifficulty) " +
           "AND status IN (:statuses) " +
           "ORDER BY opportunity_score DESC",
           countQuery = "SELECT COUNT(*) FROM content_gaps WHERE organization_id = :orgId " +
           "AND search_volume >= :minVolume " +
           "AND (:maxDifficulty IS NULL OR keyword_difficulty <= :maxDifficulty) " +
           "AND status IN (:statuses)",
           nativeQuery = true)
    Page<ContentGap> findFilteredGaps(
        @Param("orgId") UUID organizationId,
        @Param("minVolume") int minVolume,
        @Param("maxDifficulty") Integer maxDifficulty,
        @Param("statuses") List<String> statuses,
        Pageable pageable
    );

    /**
     * Count gaps by status.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, ContentGapStatus status);

    /**
     * Count high opportunity gaps.
     */
    @Query(value = "SELECT COUNT(*) FROM content_gaps WHERE organization_id = :orgId " +
           "AND opportunity_score >= :minScore AND status = 'IDENTIFIED'", nativeQuery = true)
    long countHighOpportunityGaps(@Param("orgId") UUID organizationId, @Param("minScore") int minScore);

    /**
     * Find top opportunity gaps.
     */
    @Query(value = "SELECT * FROM content_gaps WHERE organization_id = :orgId " +
           "AND status = 'IDENTIFIED' " +
           "ORDER BY opportunity_score DESC", nativeQuery = true)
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
    @Query(value = "SELECT * FROM content_gaps WHERE organization_id = :orgId " +
           "AND top_competitor_id = :competitorId ORDER BY opportunity_score DESC", nativeQuery = true)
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
    @Query(value = "SELECT search_intent, COUNT(*) FROM content_gaps WHERE organization_id = :orgId " +
           "AND status = 'IDENTIFIED' GROUP BY search_intent", nativeQuery = true)
    List<Object[]> getSearchIntentDistribution(@Param("orgId") UUID organizationId);

    /**
     * Get total estimated traffic potential.
     */
    @Query(value = "SELECT SUM(estimated_traffic_potential) FROM content_gaps WHERE organization_id = :orgId " +
           "AND status = 'IDENTIFIED'", nativeQuery = true)
    Long getTotalTrafficPotential(@Param("orgId") UUID organizationId);
}
