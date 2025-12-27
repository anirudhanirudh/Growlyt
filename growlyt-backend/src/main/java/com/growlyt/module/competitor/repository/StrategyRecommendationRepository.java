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
    @Query("SELECT r FROM StrategyRecommendation r WHERE r.organization.id = :orgId " +
           "AND r.status = 'PENDING' AND (r.expiresAt IS NULL OR r.expiresAt > :now) " +
           "ORDER BY r.priority DESC")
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
    @Query("SELECT r FROM StrategyRecommendation r WHERE r.organization.id = :orgId " +
           "AND r.expectedImpact = 'HIGH' AND r.status = 'PENDING' " +
           "AND (r.expiresAt IS NULL OR r.expiresAt > :now) " +
           "ORDER BY r.priority DESC")
    List<StrategyRecommendation> findHighImpactRecommendations(
        @Param("orgId") UUID organizationId,
        @Param("now") Instant now
    );

    /**
     * Find quick win recommendations (high impact, low effort).
     */
    @Query("SELECT r FROM StrategyRecommendation r WHERE r.organization.id = :orgId " +
           "AND r.expectedImpact = 'HIGH' AND r.effortLevel = 'LOW' AND r.status = 'PENDING' " +
           "AND (r.expiresAt IS NULL OR r.expiresAt > :now) " +
           "ORDER BY r.priority DESC")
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
    @Query("SELECT COUNT(r) FROM StrategyRecommendation r WHERE r.organization.id = :orgId " +
           "AND r.status = 'PENDING' AND (r.expiresAt IS NULL OR r.expiresAt > :now)")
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
    @Query("SELECT r.recommendationType, COUNT(r) FROM StrategyRecommendation r " +
           "WHERE r.organization.id = :orgId AND r.status = 'PENDING' " +
           "GROUP BY r.recommendationType")
    List<Object[]> getTypeDistribution(@Param("orgId") UUID organizationId);

    /**
     * Get estimated total traffic gain from pending recommendations.
     */
    @Query("SELECT SUM(r.estimatedTrafficGain) FROM StrategyRecommendation r " +
           "WHERE r.organization.id = :orgId AND r.status = 'PENDING'")
    Long getTotalEstimatedTrafficGain(@Param("orgId") UUID organizationId);

    /**
     * Find similar recommendations (for deduplication).
     */
    @Query("SELECT r FROM StrategyRecommendation r WHERE r.organization.id = :orgId " +
           "AND r.recommendationType = :type AND r.competitor.id = :competitorId " +
           "AND r.status IN ('PENDING', 'ACCEPTED', 'IN_PROGRESS') " +
           "AND r.generatedAt >= :since")
    List<StrategyRecommendation> findSimilarRecommendations(
        @Param("orgId") UUID organizationId,
        @Param("type") RecommendationType type,
        @Param("competitorId") UUID competitorId,
        @Param("since") Instant since
    );
}
