package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.TrendingTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TrendingTopic entity.
 */
@Repository
public interface TrendingTopicRepository extends JpaRepository<TrendingTopic, UUID> {

    @Query("SELECT tt FROM TrendingTopic tt WHERE tt.isActive = true " +
            "ORDER BY tt.trendScore DESC")
    List<TrendingTopic> findActiveTrends();

    @Query("SELECT tt FROM TrendingTopic tt WHERE tt.platform = :platform AND tt.isActive = true " +
            "ORDER BY tt.trendScore DESC")
    List<TrendingTopic> findActiveTrendsByPlatform(@Param("platform") String platform);

    @Query("SELECT tt FROM TrendingTopic tt WHERE tt.platform = :platform AND tt.region = :region " +
            "AND tt.isActive = true ORDER BY tt.trendScore DESC")
    List<TrendingTopic> findActiveTrendsByPlatformAndRegion(
            @Param("platform") String platform,
            @Param("region") String region);

    Optional<TrendingTopic> findByTopicAndPlatformAndRegion(String topic, String platform, String region);

    @Query("SELECT tt FROM TrendingTopic tt WHERE tt.isActive = true " +
            "AND tt.lastSeenAt < :threshold")
    List<TrendingTopic> findStaleTrends(@Param("threshold") Instant threshold);

    @Query("SELECT DISTINCT tt.platform FROM TrendingTopic tt WHERE tt.isActive = true")
    List<String> findDistinctActivePlatforms();

    @Query("SELECT DISTINCT tt.region FROM TrendingTopic tt WHERE tt.isActive = true")
    List<String> findDistinctActiveRegions();

    @Query("SELECT tt FROM TrendingTopic tt WHERE tt.isActive = true " +
            "AND LOWER(tt.topic) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<TrendingTopic> searchByTopic(@Param("query") String query);
}
