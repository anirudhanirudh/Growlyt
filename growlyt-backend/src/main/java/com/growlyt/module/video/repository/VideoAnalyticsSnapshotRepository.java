package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoAnalyticsSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VideoAnalyticsSnapshotRepository extends JpaRepository<VideoAnalyticsSnapshot, UUID> {

    /**
     * Find snapshots for published video.
     */
    List<VideoAnalyticsSnapshot> findByPublishedVideoIdOrderBySnapshotDateDesc(UUID publishedVideoId);

    /**
     * Find snapshot by video and date.
     */
    Optional<VideoAnalyticsSnapshot> findByPublishedVideoIdAndSnapshotDate(UUID publishedVideoId, LocalDate snapshotDate);

    /**
     * Find snapshots for date range.
     */
    @Query("SELECT s FROM VideoAnalyticsSnapshot s WHERE s.publishedVideo.id = :videoId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate ORDER BY s.snapshotDate ASC")
    List<VideoAnalyticsSnapshot> findByVideoIdAndDateRange(
            @Param("videoId") UUID videoId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Get aggregated analytics for organization.
     */
    @Query("SELECT SUM(s.views) as views, SUM(s.watchTimeSeconds) as watchTime, " +
            "SUM(s.likes) as likes, SUM(s.comments) as comments, SUM(s.shares) as shares " +
            "FROM VideoAnalyticsSnapshot s WHERE s.organization.id = :orgId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate")
    Object[] getAggregatedByOrganizationAndDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Get daily metrics for organization.
     */
    @Query("SELECT s.snapshotDate as date, SUM(s.views) as views, SUM(s.watchTimeSeconds) as watchTime " +
            "FROM VideoAnalyticsSnapshot s WHERE s.organization.id = :orgId " +
            "AND s.snapshotDate BETWEEN :startDate AND :endDate " +
            "GROUP BY s.snapshotDate ORDER BY s.snapshotDate ASC")
    List<Object[]> getDailyMetricsByOrganization(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
