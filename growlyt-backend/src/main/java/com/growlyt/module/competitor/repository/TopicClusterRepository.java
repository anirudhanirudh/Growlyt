package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.TopicCluster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TopicCluster entity operations.
 */
@Repository
public interface TopicClusterRepository extends JpaRepository<TopicCluster, UUID> {

    /**
     * Find clusters by competitor with pagination.
     */
    Page<TopicCluster> findByCompetitorIdOrderByDepthScoreDesc(UUID competitorId, Pageable pageable);

    /**
     * Find all clusters for a competitor.
     */
    List<TopicCluster> findByCompetitorIdOrderByClusterIndex(UUID competitorId);

    /**
     * Find cluster by competitor and index.
     */
    Optional<TopicCluster> findByCompetitorIdAndClusterIndex(UUID competitorId, Integer clusterIndex);

    /**
     * Find pillar topic clusters.
     */
    @Query("SELECT c FROM TopicCluster c WHERE c.competitor.id = :competitorId " +
           "AND c.isPillarTopic = true ORDER BY c.depthScore DESC")
    List<TopicCluster> findPillarTopics(@Param("competitorId") UUID competitorId);

    /**
     * Find top clusters by traffic.
     */
    @Query("SELECT c FROM TopicCluster c WHERE c.competitor.id = :competitorId " +
           "ORDER BY c.totalEstimatedTraffic DESC")
    List<TopicCluster> findTopClustersByTraffic(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find clusters with comprehensive coverage (high depth score).
     */
    @Query("SELECT c FROM TopicCluster c WHERE c.competitor.id = :competitorId " +
           "AND c.depthScore >= :minScore ORDER BY c.depthScore DESC")
    List<TopicCluster> findComprehensiveClusters(
            @Param("competitorId") UUID competitorId,
            @Param("minScore") Integer minScore
    );

    /**
     * Find clusters containing a specific content ID.
     */
    @Query(value = "SELECT c.* FROM topic_clusters c WHERE c.competitor_id = :competitorId " +
           "AND :contentId = ANY(c.content_ids)", nativeQuery = true)
    List<TopicCluster> findByContentId(
            @Param("competitorId") UUID competitorId,
            @Param("contentId") UUID contentId
    );

    /**
     * Count clusters by competitor.
     */
    long countByCompetitorId(UUID competitorId);

    /**
     * Count pillar topics by competitor.
     */
    @Query("SELECT COUNT(c) FROM TopicCluster c WHERE c.competitor.id = :competitorId AND c.isPillarTopic = true")
    long countPillarTopics(@Param("competitorId") UUID competitorId);

    /**
     * Delete all clusters for a competitor (for re-clustering).
     */
    @Modifying
    @Query("DELETE FROM TopicCluster c WHERE c.competitor.id = :competitorId")
    void deleteByCompetitorId(@Param("competitorId") UUID competitorId);

    /**
     * Get average depth score across all clusters for a competitor.
     */
    @Query("SELECT AVG(c.depthScore) FROM TopicCluster c WHERE c.competitor.id = :competitorId")
    Double getAverageDepthScore(@Param("competitorId") UUID competitorId);

    /**
     * Find clusters by organization (across all competitors).
     */
    @Query("SELECT c FROM TopicCluster c WHERE c.competitor.organization.id = :orgId " +
           "ORDER BY c.totalEstimatedTraffic DESC")
    List<TopicCluster> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);
}
