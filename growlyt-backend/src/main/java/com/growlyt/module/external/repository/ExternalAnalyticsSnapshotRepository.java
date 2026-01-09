package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalAnalyticsSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for External Analytics Snapshots (BE-354).
 */
@Repository
public interface ExternalAnalyticsSnapshotRepository extends JpaRepository<ExternalAnalyticsSnapshot, UUID> {

    Optional<ExternalAnalyticsSnapshot> findByExternalSiteIdAndSnapshotDate(UUID externalSiteId, LocalDate snapshotDate);

    List<ExternalAnalyticsSnapshot> findByExternalSiteIdAndSnapshotDateBetweenOrderBySnapshotDateAsc(
            UUID externalSiteId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT s FROM ExternalAnalyticsSnapshot s WHERE s.externalSiteId = :siteId " +
            "ORDER BY s.snapshotDate DESC LIMIT 1")
    Optional<ExternalAnalyticsSnapshot> findLatestByExternalSiteId(@Param("siteId") UUID externalSiteId);

    @Query("SELECT SUM(s.sessions) FROM ExternalAnalyticsSnapshot s WHERE s.externalSiteId = :siteId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumSessionsByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(s.users) FROM ExternalAnalyticsSnapshot s WHERE s.externalSiteId = :siteId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumUsersByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(s.pageViews) FROM ExternalAnalyticsSnapshot s WHERE s.externalSiteId = :siteId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumPageViewsByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(s.conversions) FROM ExternalAnalyticsSnapshot s WHERE s.externalSiteId = :siteId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumConversionsByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT AVG(s.bounceRate) FROM ExternalAnalyticsSnapshot s WHERE s.externalSiteId = :siteId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate")
    Double avgBounceRateByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    void deleteByExternalSiteIdAndSnapshotDateBefore(UUID externalSiteId, LocalDate date);
}
