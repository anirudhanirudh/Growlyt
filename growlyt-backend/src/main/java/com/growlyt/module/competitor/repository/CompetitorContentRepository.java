package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.CompetitorContent;
import com.growlyt.module.competitor.entity.CompetitorContentType;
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

/**
 * Repository for CompetitorContent entity operations.
 */
@Repository
public interface CompetitorContentRepository extends JpaRepository<CompetitorContent, UUID> {

    /**
     * Find content by competitor with pagination.
     */
    Page<CompetitorContent> findByCompetitorId(UUID competitorId, Pageable pageable);

    /**
     * Find content by competitor and URL.
     */
    Optional<CompetitorContent> findByCompetitorIdAndUrl(UUID competitorId, String url);

    /**
     * Find content by competitor and type.
     */
    List<CompetitorContent> findByCompetitorIdAndContentType(UUID competitorId, CompetitorContentType contentType);

    /**
     * Find content by competitor and type with pagination.
     */
    Page<CompetitorContent> findByCompetitorIdAndContentType(UUID competitorId, CompetitorContentType contentType, Pageable pageable);

    /**
     * Find top performing content by traffic.
     */
    @Query("SELECT c FROM CompetitorContent c WHERE c.competitor.id = :competitorId " +
           "ORDER BY c.estimatedTraffic DESC NULLS LAST")
    List<CompetitorContent> findTopPerformingContent(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find recently published content.
     */
    @Query("SELECT c FROM CompetitorContent c WHERE c.competitor.id = :competitorId " +
           "AND c.publishedAt >= :since ORDER BY c.publishedAt DESC")
    List<CompetitorContent> findRecentlyPublished(
        @Param("competitorId") UUID competitorId,
        @Param("since") Instant since
    );

    /**
     * Find content discovered since a date for multiple competitors.
     */
    @Query("SELECT c FROM CompetitorContent c WHERE c.competitor.organization.id = :orgId " +
           "AND c.discoveredAt >= :since ORDER BY c.discoveredAt DESC")
    List<CompetitorContent> findRecentlyDiscoveredByOrganization(
        @Param("orgId") UUID organizationId,
        @Param("since") Instant since,
        Pageable pageable
    );

    /**
     * Count content by competitor.
     */
    long countByCompetitorId(UUID competitorId);

    /**
     * Count content published in period.
     */
    @Query("SELECT COUNT(c) FROM CompetitorContent c WHERE c.competitor.id = :competitorId " +
           "AND c.publishedAt >= :since")
    long countPublishedSince(@Param("competitorId") UUID competitorId, @Param("since") Instant since);

    /**
     * Find content with changes.
     */
    @Query("SELECT c FROM CompetitorContent c WHERE c.competitor.id = :competitorId " +
           "AND c.hasChanged = true ORDER BY c.lastCheckedAt DESC")
    List<CompetitorContent> findChangedContent(@Param("competitorId") UUID competitorId);

    /**
     * Find content by keyword.
     */
    @Query("SELECT c FROM CompetitorContent c WHERE c.competitor.id = :competitorId " +
           "AND LOWER(c.topKeyword) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<CompetitorContent> findByCompetitorIdAndKeyword(
        @Param("competitorId") UUID competitorId,
        @Param("keyword") String keyword
    );

    /**
     * Get content type distribution.
     */
    @Query("SELECT c.contentType, COUNT(c) FROM CompetitorContent c WHERE c.competitor.id = :competitorId GROUP BY c.contentType")
    List<Object[]> getContentTypeDistribution(@Param("competitorId") UUID competitorId);

    /**
     * Find content by competitor ordered by created date descending.
     */
    @Query("SELECT c FROM CompetitorContent c WHERE c.competitor.id = :competitorId ORDER BY c.createdAt DESC")
    Page<CompetitorContent> findByCompetitorIdOrderByCreatedAtDesc(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find all content for a competitor.
     */
    List<CompetitorContent> findByCompetitorId(UUID competitorId);
}
