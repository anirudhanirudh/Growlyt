package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.CompetitorKeyword;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CompetitorKeyword entity operations.
 */
@Repository
public interface CompetitorKeywordRepository extends JpaRepository<CompetitorKeyword, UUID> {

    /**
     * Find keywords by competitor with pagination.
     */
    Page<CompetitorKeyword> findByCompetitorId(UUID competitorId, Pageable pageable);

    /**
     * Find keyword by competitor and keyword text.
     */
    Optional<CompetitorKeyword> findByCompetitorIdAndKeyword(UUID competitorId, String keyword);

    /**
     * Search keywords by competitor.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND LOWER(k.keyword) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<CompetitorKeyword> searchByCompetitorId(
        @Param("competitorId") UUID competitorId,
        @Param("search") String search,
        Pageable pageable
    );

    /**
     * Find overlapping keywords (keywords we also target).
     */
    List<CompetitorKeyword> findByCompetitorIdAndIsOverlappingTrue(UUID competitorId);

    /**
     * Find tracked keywords.
     */
    List<CompetitorKeyword> findByCompetitorIdAndIsTrackedTrue(UUID competitorId);

    /**
     * Find top keywords by position.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.currentPosition IS NOT NULL ORDER BY k.currentPosition ASC")
    List<CompetitorKeyword> findTopRankingKeywords(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find top keywords by volume.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "ORDER BY k.searchVolume DESC NULLS LAST")
    List<CompetitorKeyword> findTopVolumeKeywords(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find keywords that improved.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.positionChange IS NOT NULL AND k.positionChange > 0 ORDER BY k.positionChange DESC")
    List<CompetitorKeyword> findImprovedKeywords(@Param("competitorId") UUID competitorId);

    /**
     * Find keywords that dropped.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.positionChange IS NOT NULL AND k.positionChange < 0 ORDER BY k.positionChange ASC")
    List<CompetitorKeyword> findDroppedKeywords(@Param("competitorId") UUID competitorId);

    /**
     * Count keywords in top 10.
     */
    @Query("SELECT COUNT(k) FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.currentPosition IS NOT NULL AND k.currentPosition <= 10")
    long countTop10Keywords(@Param("competitorId") UUID competitorId);

    /**
     * Count keywords in top 3.
     */
    @Query("SELECT COUNT(k) FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.currentPosition IS NOT NULL AND k.currentPosition <= 3")
    long countTop3Keywords(@Param("competitorId") UUID competitorId);

    /**
     * Find common keywords across competitors.
     */
    @Query("SELECT k.keyword FROM CompetitorKeyword k WHERE k.competitor.id IN :competitorIds " +
           "GROUP BY k.keyword HAVING COUNT(DISTINCT k.competitor.id) >= :minCount")
    List<String> findCommonKeywords(
        @Param("competitorIds") List<UUID> competitorIds,
        @Param("minCount") long minCount
    );

    /**
     * Find keywords unique to a competitor (not tracked by us).
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.isOverlapping = false AND k.searchVolume >= :minVolume " +
           "ORDER BY k.searchVolume DESC")
    List<CompetitorKeyword> findUniqueKeywordsWithMinVolume(
        @Param("competitorId") UUID competitorId,
        @Param("minVolume") int minVolume,
        Pageable pageable
    );

    /**
     * Count total keywords for a competitor.
     */
    long countByCompetitorId(UUID competitorId);

    /**
     * Get keywords where we rank better.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.ourPosition IS NOT NULL AND k.currentPosition IS NOT NULL " +
           "AND k.ourPosition < k.currentPosition ORDER BY k.searchVolume DESC NULLS LAST")
    List<CompetitorKeyword> findKeywordsWhereWeRankBetter(@Param("competitorId") UUID competitorId);

    /**
     * Get keywords where they rank better.
     */
    @Query("SELECT k FROM CompetitorKeyword k WHERE k.competitor.id = :competitorId " +
           "AND k.ourPosition IS NOT NULL AND k.currentPosition IS NOT NULL " +
           "AND k.currentPosition < k.ourPosition ORDER BY k.searchVolume DESC NULLS LAST")
    List<CompetitorKeyword> findKeywordsWhereTheyRankBetter(@Param("competitorId") UUID competitorId);
}
