package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.ComparisonGap;
import com.growlyt.module.competitor.entity.GapCategory;
import com.growlyt.module.competitor.entity.GapStatus;
import com.growlyt.module.competitor.entity.RoadmapCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ComparisonGap entity operations.
 */
@Repository
public interface ComparisonGapRepository extends JpaRepository<ComparisonGap, UUID> {

    /**
     * Find gaps by organization with pagination.
     */
    Page<ComparisonGap> findByOrganizationIdOrderByPriorityScoreDesc(UUID organizationId, Pageable pageable);

    /**
     * Find gaps by category.
     */
    List<ComparisonGap> findByOrganizationIdAndCategoryOrderByPriorityScoreDesc(UUID organizationId, GapCategory category);

    /**
     * Find gaps by category with pagination.
     */
    Page<ComparisonGap> findByOrganizationIdAndCategory(UUID organizationId, GapCategory category, Pageable pageable);

    /**
     * Find gaps by status.
     */
    List<ComparisonGap> findByOrganizationIdAndStatusOrderByPriorityScoreDesc(UUID organizationId, GapStatus status);

    /**
     * Find gaps by roadmap category.
     */
    List<ComparisonGap> findByOrganizationIdAndRoadmapCategoryOrderByPriorityScoreDesc(UUID organizationId, RoadmapCategory roadmapCategory);

    /**
     * Find quick wins.
     */
    @Query("SELECT g FROM ComparisonGap g WHERE g.organization.id = :orgId " +
           "AND g.roadmapCategory = 'QUICK_WIN' AND g.status = 'IDENTIFIED' " +
           "ORDER BY g.priorityScore DESC")
    List<ComparisonGap> findQuickWins(@Param("orgId") UUID organizationId);

    /**
     * Find top priority gaps.
     */
    @Query("SELECT g FROM ComparisonGap g WHERE g.organization.id = :orgId " +
           "AND g.status = 'IDENTIFIED' ORDER BY g.priorityScore DESC")
    List<ComparisonGap> findTopPriorityGaps(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find high opportunity gaps.
     */
    @Query("SELECT g FROM ComparisonGap g WHERE g.organization.id = :orgId " +
           "AND g.opportunityScore >= :minScore ORDER BY g.opportunityScore DESC")
    List<ComparisonGap> findHighOpportunityGaps(
            @Param("orgId") UUID organizationId,
            @Param("minScore") Integer minScore
    );

    /**
     * Count gaps by category.
     */
    @Query("SELECT g.category, COUNT(g) FROM ComparisonGap g WHERE g.organization.id = :orgId " +
           "AND g.status = 'IDENTIFIED' GROUP BY g.category")
    List<Object[]> countGapsByCategory(@Param("orgId") UUID organizationId);

    /**
     * Count gaps by roadmap category.
     */
    @Query("SELECT g.roadmapCategory, COUNT(g) FROM ComparisonGap g WHERE g.organization.id = :orgId " +
           "AND g.status = 'IDENTIFIED' GROUP BY g.roadmapCategory")
    List<Object[]> countGapsByRoadmapCategory(@Param("orgId") UUID organizationId);

    /**
     * Get total estimated traffic gain.
     */
    @Query("SELECT COALESCE(SUM(g.estimatedTrafficGain), 0) FROM ComparisonGap g " +
           "WHERE g.organization.id = :orgId AND g.status = 'IDENTIFIED'")
    Integer getTotalEstimatedTrafficGain(@Param("orgId") UUID organizationId);

    /**
     * Count gaps by organization and status.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, GapStatus status);

    /**
     * Find gaps associated with a competitor.
     */
    @Query(value = "SELECT g.* FROM comparison_gaps g WHERE g.organization_id = :orgId " +
           "AND :competitorId = ANY(g.competitor_ids) ORDER BY g.priority_score DESC", nativeQuery = true)
    List<ComparisonGap> findByCompetitorId(
            @Param("orgId") UUID organizationId,
            @Param("competitorId") UUID competitorId
    );

    /**
     * Find gaps by type.
     */
    List<ComparisonGap> findByOrganizationIdAndGapTypeOrderByPriorityScoreDesc(UUID organizationId, String gapType);
}
