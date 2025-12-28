package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.ImpactLevel;
import com.growlyt.module.competitor.entity.RecommendationStatus;
import com.growlyt.module.competitor.entity.RecommendationType;
import com.growlyt.module.competitor.entity.StrategyRecommendation;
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
 * Repository for StrategyRecommendation entity operations.
 */
@Repository
public interface StrategyRecommendationRepository extends JpaRepository<StrategyRecommendation, UUID> {

    /**
     * Find recommendations by organization with pagination.
     */
    Page<StrategyRecommendation> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find pending recommendations by organization.
     */
    @Query(value = "SELECT * FROM strategy_recommendations WHERE organization_id = :orgId " +
           "AND status = 'PENDING' AND (expires_at IS NULL OR expires_at > :now) " +
           "ORDER BY priority DESC", nativeQuery = true)
    List<StrategyRecommendation> findPendingRecommendations(
        @Param("orgId") UUID organizationId,
        @Param("now") Instant now
    );

    /**
     * Find recommendations by type.
     */
    List<StrategyRecommendation> findByOrganizationIdAndRecommendationType(
        UUID organizationId, RecommendationType type
    );

    /**
     * Find recommendations by status.
     */
    List<StrategyRecommendation> findByOrganizationIdAndStatus(
        UUID organizationId, RecommendationStatus status
    );

    /**
     * Find high impact recommendations.
     */
    @Query(value = "SELECT * FROM strategy_recommendations WHERE organization_id = :orgId " +
           "AND expected_impact = 'HIGH' AND status = 'PENDING' " +
           "AND (expires_at IS NULL OR expires_at > :now) " +
           "ORDER BY priority DESC", nativeQuery = true)
    List<StrategyRecommendation> findHighImpactRecommendations(
        @Param("orgId") UUID organizationId,
        @Param("now") Instant now
    );

    /**
     * Find quick win recommendations (high impact, low effort).
     */
    @Query(value = "SELECT * FROM strategy_recommendations WHERE organization_id = :orgId " +
           "AND expected_impact = 'HIGH' AND effort_level = 'LOW' AND status = 'PENDING' " +
           "AND (expires_at IS NULL OR expires_at > :now) " +
           "ORDER BY priority DESC", nativeQuery = true)
    List<StrategyRecommendation> findQuickWins(
        @Param("orgId") UUID organizationId,
        @Param("now") Instant now
    );

    /**
     * Find recommendations for a competitor.
     */
    List<StrategyRecommendation> findByCompetitorIdAndStatusOrderByPriorityDesc(
        UUID competitorId, RecommendationStatus status
    );

    /**
     * Count pending recommendations.
     */
    @Query(value = "SELECT COUNT(*) FROM strategy_recommendations WHERE organization_id = :orgId " +
           "AND status = 'PENDING' AND (expires_at IS NULL OR expires_at > :now)", nativeQuery = true)
    long countPendingRecommendations(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Count by status.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, RecommendationStatus status);

    /**
     * Find recommendation by ID and organization.
     */
    Optional<StrategyRecommendation> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Get recommendation type distribution.
     */
    @Query(value = "SELECT recommendation_type, COUNT(*) FROM strategy_recommendations " +
           "WHERE organization_id = :orgId AND status = 'PENDING' " +
           "GROUP BY recommendation_type", nativeQuery = true)
    List<Object[]> getTypeDistribution(@Param("orgId") UUID organizationId);

    /**
     * Get estimated total traffic gain from pending recommendations.
     */
    @Query(value = "SELECT SUM(estimated_traffic_gain) FROM strategy_recommendations " +
           "WHERE organization_id = :orgId AND status = 'PENDING'", nativeQuery = true)
    Long getTotalEstimatedTrafficGain(@Param("orgId") UUID organizationId);

    /**
     * Find similar recommendations (for deduplication).
     */
    @Query(value = "SELECT * FROM strategy_recommendations WHERE organization_id = :orgId " +
           "AND recommendation_type = :type AND competitor_id = :competitorId " +
           "AND status IN ('PENDING', 'ACCEPTED', 'IN_PROGRESS') " +
           "AND generated_at >= :since", nativeQuery = true)
    List<StrategyRecommendation> findSimilarRecommendations(
        @Param("orgId") UUID organizationId,
        @Param("type") String type,
        @Param("competitorId") UUID competitorId,
        @Param("since") Instant since
    );
}
