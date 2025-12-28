package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.SocialAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SocialAnalytics entity.
 */
@Repository
public interface SocialAnalyticsRepository extends JpaRepository<SocialAnalytics, UUID> {

    List<SocialAnalytics> findBySocialPostId(UUID socialPostId);

    Optional<SocialAnalytics> findBySocialPostIdAndSnapshotDate(UUID socialPostId, LocalDate snapshotDate);

    @Query("SELECT sa FROM SocialAnalytics sa WHERE sa.socialPostId = :postId ORDER BY sa.snapshotDate DESC")
    List<SocialAnalytics> findLatestByPostId(@Param("postId") UUID postId);

    @Query("SELECT sa FROM SocialAnalytics sa WHERE sa.socialPostId IN :postIds AND sa.snapshotDate = :date")
    List<SocialAnalytics> findByPostIdsAndDate(@Param("postIds") List<UUID> postIds, @Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(sa.impressions), 0) FROM SocialAnalytics sa WHERE sa.socialPostId IN :postIds")
    long getTotalImpressions(@Param("postIds") List<UUID> postIds);

    @Query("SELECT COALESCE(SUM(sa.reach), 0) FROM SocialAnalytics sa WHERE sa.socialPostId IN :postIds")
    long getTotalReach(@Param("postIds") List<UUID> postIds);

    @Query("SELECT COALESCE(SUM(sa.engagements), 0) FROM SocialAnalytics sa WHERE sa.socialPostId IN :postIds")
    long getTotalEngagements(@Param("postIds") List<UUID> postIds);

    @Query("SELECT COALESCE(SUM(sa.clicks), 0) FROM SocialAnalytics sa WHERE sa.socialPostId IN :postIds")
    long getTotalClicks(@Param("postIds") List<UUID> postIds);

    @Query("""
        SELECT sa.snapshotDate, SUM(sa.impressions), SUM(sa.engagements)
        FROM SocialAnalytics sa
        WHERE sa.socialPostId IN :postIds AND sa.snapshotDate BETWEEN :start AND :end
        GROUP BY sa.snapshotDate
        ORDER BY sa.snapshotDate
    """)
    List<Object[]> getTimelineData(
            @Param("postIds") List<UUID> postIds,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    void deleteBySocialPostId(UUID socialPostId);
}
