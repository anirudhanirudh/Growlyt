package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.ContentFreshnessAnalysis;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ContentFreshnessAnalysis entity operations.
 */
@Repository
public interface ContentFreshnessAnalysisRepository extends JpaRepository<ContentFreshnessAnalysis, UUID> {

    /**
     * Find analysis by competitor and date.
     */
    Optional<ContentFreshnessAnalysis> findByCompetitorIdAndAnalysisDate(UUID competitorId, LocalDate analysisDate);

    /**
     * Find latest analysis for competitor.
     */
    Optional<ContentFreshnessAnalysis> findFirstByCompetitorIdOrderByAnalysisDateDesc(UUID competitorId);

    /**
     * Find analysis history for competitor.
     */
    List<ContentFreshnessAnalysis> findByCompetitorIdOrderByAnalysisDateDesc(UUID competitorId, Pageable pageable);

    /**
     * Find analyses within date range.
     */
    @Query("SELECT f FROM ContentFreshnessAnalysis f WHERE f.competitor.id = :competitorId " +
           "AND f.analysisDate BETWEEN :startDate AND :endDate ORDER BY f.analysisDate DESC")
    List<ContentFreshnessAnalysis> findByCompetitorIdAndDateRange(
            @Param("competitorId") UUID competitorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Find competitors with increasing velocity.
     */
    @Query("SELECT f FROM ContentFreshnessAnalysis f WHERE f.competitor.organization.id = :orgId " +
           "AND f.velocityTrend = 'INCREASING' AND f.analysisDate = :date")
    List<ContentFreshnessAnalysis> findCompetitorsWithIncreasingVelocity(
            @Param("orgId") UUID organizationId,
            @Param("date") LocalDate date
    );

    /**
     * Get average posts per week across competitors for organization.
     */
    @Query("SELECT AVG(f.postsPerWeek) FROM ContentFreshnessAnalysis f " +
           "WHERE f.competitor.organization.id = :orgId AND f.analysisDate = :date")
    Double getAveragePostsPerWeek(@Param("orgId") UUID organizationId, @Param("date") LocalDate date);

    /**
     * Get latest analysis for all competitors in organization.
     */
    @Query("SELECT f FROM ContentFreshnessAnalysis f WHERE f.competitor.organization.id = :orgId " +
           "AND f.analysisDate = (SELECT MAX(f2.analysisDate) FROM ContentFreshnessAnalysis f2 " +
           "WHERE f2.competitor.id = f.competitor.id)")
    List<ContentFreshnessAnalysis> findLatestByOrganization(@Param("orgId") UUID organizationId);
}
