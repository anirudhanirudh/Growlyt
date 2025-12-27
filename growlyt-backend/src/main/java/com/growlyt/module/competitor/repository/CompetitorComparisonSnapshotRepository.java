package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.CompetitorComparisonSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CompetitorComparisonSnapshot entity operations.
 */
@Repository
public interface CompetitorComparisonSnapshotRepository extends JpaRepository<CompetitorComparisonSnapshot, UUID> {

    /**
     * Find latest snapshot for a competitor.
     */
    Optional<CompetitorComparisonSnapshot> findFirstByOrganizationIdAndCompetitorIdOrderBySnapshotDateDesc(
        UUID organizationId, UUID competitorId
    );

    /**
     * Find snapshot by date.
     */
    Optional<CompetitorComparisonSnapshot> findByOrganizationIdAndCompetitorIdAndSnapshotDate(
        UUID organizationId, UUID competitorId, LocalDate snapshotDate
    );

    /**
     * Find snapshots in date range.
     */
    @Query("SELECT s FROM CompetitorComparisonSnapshot s WHERE s.organization.id = :orgId " +
           "AND s.competitor.id = :competitorId " +
           "AND s.snapshotDate BETWEEN :startDate AND :endDate ORDER BY s.snapshotDate ASC")
    List<CompetitorComparisonSnapshot> findByDateRange(
        @Param("orgId") UUID organizationId,
        @Param("competitorId") UUID competitorId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Find recent snapshots.
     */
    @Query("SELECT s FROM CompetitorComparisonSnapshot s WHERE s.organization.id = :orgId " +
           "AND s.competitor.id = :competitorId AND s.snapshotDate >= :since ORDER BY s.snapshotDate DESC")
    List<CompetitorComparisonSnapshot> findRecentSnapshots(
        @Param("orgId") UUID organizationId,
        @Param("competitorId") UUID competitorId,
        @Param("since") LocalDate since
    );

    /**
     * Find all latest snapshots for organization.
     */
    @Query("SELECT s FROM CompetitorComparisonSnapshot s WHERE s.organization.id = :orgId " +
           "AND s.snapshotDate = (SELECT MAX(s2.snapshotDate) FROM CompetitorComparisonSnapshot s2 " +
           "WHERE s2.competitor.id = s.competitor.id)")
    List<CompetitorComparisonSnapshot> findLatestSnapshotsForOrganization(@Param("orgId") UUID organizationId);
}
