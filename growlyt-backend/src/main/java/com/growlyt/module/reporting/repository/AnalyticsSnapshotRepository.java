package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.AnalyticsSnapshot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnalyticsSnapshotRepository extends JpaRepository<AnalyticsSnapshot, UUID> {

    Optional<AnalyticsSnapshot> findByOrganizationIdAndSnapshotDate(UUID organizationId, LocalDate snapshotDate);

    @Query("SELECT a FROM AnalyticsSnapshot a WHERE a.organizationId = :orgId ORDER BY a.snapshotDate DESC")
    List<AnalyticsSnapshot> findRecentSnapshots(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT a FROM AnalyticsSnapshot a WHERE a.organizationId = :orgId AND a.snapshotDate BETWEEN :startDate AND :endDate ORDER BY a.snapshotDate ASC")
    List<AnalyticsSnapshot> findByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM AnalyticsSnapshot a WHERE a.organizationId = :orgId AND a.snapshotDate >= :startDate ORDER BY a.snapshotDate DESC")
    List<AnalyticsSnapshot> findSinceDate(@Param("orgId") UUID organizationId, @Param("startDate") LocalDate startDate);

    @Query("SELECT COALESCE(SUM(a.totalVisitors), 0) FROM AnalyticsSnapshot a WHERE a.organizationId = :orgId AND a.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumVisitorsByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(a.leadsCaptured), 0) FROM AnalyticsSnapshot a WHERE a.organizationId = :orgId AND a.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumLeadsByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(AVG(a.overallHealthScore), 0) FROM AnalyticsSnapshot a WHERE a.organizationId = :orgId AND a.snapshotDate BETWEEN :startDate AND :endDate")
    Double avgHealthScoreByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    boolean existsByOrganizationIdAndSnapshotDate(UUID organizationId, LocalDate snapshotDate);

    void deleteByOrganizationIdAndSnapshotDateBefore(UUID organizationId, LocalDate date);
}
