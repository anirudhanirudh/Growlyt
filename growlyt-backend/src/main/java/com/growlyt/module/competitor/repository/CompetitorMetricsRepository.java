package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.CompetitorMetrics;
import org.springframework.data.domain.Page;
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
 * Repository for CompetitorMetrics entity operations.
 */
@Repository
public interface CompetitorMetricsRepository extends JpaRepository<CompetitorMetrics, UUID> {

    /**
     * Find latest metrics for a competitor.
     */
    Optional<CompetitorMetrics> findFirstByCompetitorIdOrderBySnapshotDateDesc(UUID competitorId);

    /**
     * Find metrics by competitor and date.
     */
    Optional<CompetitorMetrics> findByCompetitorIdAndSnapshotDate(UUID competitorId, LocalDate snapshotDate);

    /**
     * Find metrics history for a competitor.
     */
    List<CompetitorMetrics> findByCompetitorIdOrderBySnapshotDateDesc(UUID competitorId);

    /**
     * Find metrics history for a competitor with pagination.
     */
    Page<CompetitorMetrics> findByCompetitorIdOrderBySnapshotDateDesc(UUID competitorId, Pageable pageable);

    /**
     * Find metrics in date range.
     */
    @Query("SELECT m FROM CompetitorMetrics m WHERE m.competitor.id = :competitorId " +
           "AND m.snapshotDate BETWEEN :startDate AND :endDate ORDER BY m.snapshotDate ASC")
    List<CompetitorMetrics> findByCompetitorIdAndDateRange(
        @Param("competitorId") UUID competitorId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Find metrics in date range with pagination.
     */
    @Query("SELECT m FROM CompetitorMetrics m WHERE m.competitor.id = :competitorId " +
           "AND m.snapshotDate BETWEEN :startDate AND :endDate ORDER BY m.snapshotDate DESC")
    Page<CompetitorMetrics> findByCompetitorIdAndDateRange(
        @Param("competitorId") UUID competitorId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );

    /**
     * Find recent metrics for a competitor.
     */
    @Query("SELECT m FROM CompetitorMetrics m WHERE m.competitor.id = :competitorId " +
           "AND m.snapshotDate >= :sinceDate ORDER BY m.snapshotDate DESC")
    List<CompetitorMetrics> findRecentByCompetitorId(
        @Param("competitorId") UUID competitorId,
        @Param("sinceDate") LocalDate sinceDate
    );

    /**
     * Get average traffic for a competitor over period.
     */
    @Query("SELECT AVG(m.estimatedMonthlyTraffic) FROM CompetitorMetrics m WHERE m.competitor.id = :competitorId " +
           "AND m.snapshotDate >= :sinceDate")
    Long getAverageTrafficSince(@Param("competitorId") UUID competitorId, @Param("sinceDate") LocalDate sinceDate);

    /**
     * Get traffic trend for multiple competitors on a date.
     */
    @Query("SELECT m FROM CompetitorMetrics m WHERE m.competitor.id IN :competitorIds " +
           "AND m.snapshotDate = :date")
    List<CompetitorMetrics> findByCompetitorIdsAndDate(
        @Param("competitorIds") List<UUID> competitorIds,
        @Param("date") LocalDate date
    );

    /**
     * Delete old metrics beyond retention period.
     */
    @Query("DELETE FROM CompetitorMetrics m WHERE m.snapshotDate < :cutoffDate")
    void deleteOlderThan(@Param("cutoffDate") LocalDate cutoffDate);
}
