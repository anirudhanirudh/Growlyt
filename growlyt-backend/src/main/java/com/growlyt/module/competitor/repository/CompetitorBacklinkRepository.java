package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.CompetitorBacklink;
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
 * Repository for CompetitorBacklink entity operations.
 */
@Repository
public interface CompetitorBacklinkRepository extends JpaRepository<CompetitorBacklink, UUID> {

    /**
     * Find backlinks by competitor with pagination.
     */
    Page<CompetitorBacklink> findByCompetitorId(UUID competitorId, Pageable pageable);

    /**
     * Find backlinks by competitor and dofollow status with pagination.
     */
    Page<CompetitorBacklink> findByCompetitorIdAndIsDofollow(UUID competitorId, Boolean isDofollow, Pageable pageable);

    /**
     * Find backlink by competitor, source URL, and target URL.
     */
    Optional<CompetitorBacklink> findByCompetitorIdAndSourceUrlAndTargetUrl(
        UUID competitorId, String sourceUrl, String targetUrl
    );

    /**
     * Find opportunity backlinks.
     */
    List<CompetitorBacklink> findByCompetitorIdAndIsOpportunityTrueOrderByOpportunityScoreDesc(UUID competitorId);

    /**
     * Find dofollow backlinks.
     */
    List<CompetitorBacklink> findByCompetitorIdAndIsDofollowTrue(UUID competitorId);

    /**
     * Find backlinks by source domain.
     */
    List<CompetitorBacklink> findByCompetitorIdAndSourceDomain(UUID competitorId, String sourceDomain);

    /**
     * Find top backlinks by domain rating.
     */
    @Query("SELECT b FROM CompetitorBacklink b WHERE b.competitor.id = :competitorId " +
           "ORDER BY b.domainRating DESC NULLS LAST")
    List<CompetitorBacklink> findTopBacklinksByDomainRating(
        @Param("competitorId") UUID competitorId, Pageable pageable
    );

    /**
     * Find recently acquired backlinks.
     */
    @Query("SELECT b FROM CompetitorBacklink b WHERE b.competitor.id = :competitorId " +
           "AND b.firstSeenAt >= :since ORDER BY b.firstSeenAt DESC")
    List<CompetitorBacklink> findRecentlyAcquired(
        @Param("competitorId") UUID competitorId,
        @Param("since") Instant since
    );

    /**
     * Count referring domains.
     */
    @Query("SELECT COUNT(DISTINCT b.sourceDomain) FROM CompetitorBacklink b WHERE b.competitor.id = :competitorId")
    long countReferringDomains(@Param("competitorId") UUID competitorId);

    /**
     * Count total backlinks.
     */
    long countByCompetitorId(UUID competitorId);

    /**
     * Find common backlink sources across competitors.
     */
    @Query("SELECT b.sourceDomain FROM CompetitorBacklink b WHERE b.competitor.id IN :competitorIds " +
           "GROUP BY b.sourceDomain HAVING COUNT(DISTINCT b.competitor.id) >= :minCount")
    List<String> findCommonBacklinkSources(
        @Param("competitorIds") List<UUID> competitorIds,
        @Param("minCount") long minCount
    );

    /**
     * Find link opportunities we don't have.
     */
    @Query("SELECT b FROM CompetitorBacklink b WHERE b.competitor.id = :competitorId " +
           "AND b.weHaveLink = false AND b.isDofollow = true AND b.domainRating >= :minDr " +
           "ORDER BY b.domainRating DESC")
    List<CompetitorBacklink> findLinkOpportunities(
        @Param("competitorId") UUID competitorId,
        @Param("minDr") int minDomainRating,
        Pageable pageable
    );

    /**
     * Get domain rating distribution.
     */
    @Query("SELECT " +
           "CASE " +
           "  WHEN b.domainRating >= 60 THEN 'high' " +
           "  WHEN b.domainRating >= 30 THEN 'medium' " +
           "  ELSE 'low' " +
           "END as tier, COUNT(b) " +
           "FROM CompetitorBacklink b WHERE b.competitor.id = :competitorId " +
           "GROUP BY " +
           "CASE " +
           "  WHEN b.domainRating >= 60 THEN 'high' " +
           "  WHEN b.domainRating >= 30 THEN 'medium' " +
           "  ELSE 'low' " +
           "END")
    List<Object[]> getDomainRatingDistribution(@Param("competitorId") UUID competitorId);
}
