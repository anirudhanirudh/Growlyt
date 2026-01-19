package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.PublishedVideo;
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

@Repository
public interface PublishedVideoRepository extends JpaRepository<PublishedVideo, UUID> {

    /**
     * Find all published videos for organization.
     */
    Page<PublishedVideo> findByOrganizationIdOrderByPublishedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find published videos by platform.
     */
    @Query("SELECT pv FROM PublishedVideo pv WHERE pv.organization.id = :orgId AND pv.platform = :platform " +
            "AND pv.status = 'PUBLISHED' ORDER BY pv.publishedAt DESC")
    Page<PublishedVideo> findByOrganizationIdAndPlatform(
            @Param("orgId") UUID organizationId,
            @Param("platform") String platform,
            Pageable pageable);

    /**
     * Find publications for a project.
     */
    List<PublishedVideo> findByProjectIdOrderByPlatformAsc(UUID projectId);

    /**
     * Find publication by project and platform.
     */
    Optional<PublishedVideo> findByProjectIdAndPlatform(UUID projectId, String platform);

    /**
     * Find top performing videos.
     */
    @Query("SELECT pv FROM PublishedVideo pv WHERE pv.organization.id = :orgId AND pv.status = 'PUBLISHED' " +
            "ORDER BY pv.viewCount DESC")
    List<PublishedVideo> findTopPerformingByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find videos needing analytics sync.
     */
    @Query("SELECT pv FROM PublishedVideo pv WHERE pv.status = 'PUBLISHED' " +
            "AND (pv.lastSyncedAt IS NULL OR pv.lastSyncedAt < :threshold)")
    List<PublishedVideo> findNeedingSync(@Param("threshold") Instant threshold);

    /**
     * Get aggregated stats for organization.
     */
    @Query("SELECT SUM(pv.viewCount) as views, SUM(pv.likeCount) as likes, " +
            "SUM(pv.commentCount) as comments, SUM(pv.shareCount) as shares, " +
            "SUM(pv.watchTimeSeconds) as watchTime, COUNT(pv) as count " +
            "FROM PublishedVideo pv WHERE pv.organization.id = :orgId AND pv.status = 'PUBLISHED'")
    Object[] getAggregatedStatsForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Get stats by platform for organization.
     */
    @Query("SELECT pv.platform as platform, SUM(pv.viewCount) as views, " +
            "SUM(pv.likeCount) as likes, COUNT(pv) as count " +
            "FROM PublishedVideo pv WHERE pv.organization.id = :orgId AND pv.status = 'PUBLISHED' " +
            "GROUP BY pv.platform")
    List<Object[]> getStatsByPlatformForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Count published videos by platform.
     */
    @Query("SELECT COUNT(pv) FROM PublishedVideo pv WHERE pv.organization.id = :orgId " +
            "AND pv.platform = :platform AND pv.status = 'PUBLISHED'")
    long countByOrganizationIdAndPlatform(@Param("orgId") UUID organizationId, @Param("platform") String platform);

    /**
     * Count total views for organization.
     */
    @Query("SELECT COALESCE(SUM(pv.viewCount), 0) FROM PublishedVideo pv WHERE pv.organization.id = :orgId " +
            "AND pv.status = 'PUBLISHED'")
    long sumViewsByOrganizationId(@Param("orgId") UUID organizationId);
}
