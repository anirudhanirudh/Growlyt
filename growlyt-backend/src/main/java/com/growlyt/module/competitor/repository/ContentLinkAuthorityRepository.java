package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.ContentLinkAuthority;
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
 * Repository for ContentLinkAuthority entity operations.
 */
@Repository
public interface ContentLinkAuthorityRepository extends JpaRepository<ContentLinkAuthority, UUID> {

    /**
     * Find authority data for a specific content.
     */
    Optional<ContentLinkAuthority> findByCompetitorIdAndContentId(UUID competitorId, UUID contentId);

    /**
     * Find all authority data for a competitor.
     */
    List<ContentLinkAuthority> findByCompetitorId(UUID competitorId);

    /**
     * Find hub pages.
     */
    @Query("SELECT a FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.isHubPage = true ORDER BY a.authorityScore DESC")
    List<ContentLinkAuthority> findHubPages(@Param("competitorId") UUID competitorId);

    /**
     * Find orphan pages.
     */
    @Query("SELECT a FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.isOrphanPage = true")
    List<ContentLinkAuthority> findOrphanPages(@Param("competitorId") UUID competitorId);

    /**
     * Find top authority pages.
     */
    @Query("SELECT a FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "ORDER BY a.authorityScore DESC")
    List<ContentLinkAuthority> findTopAuthorityPages(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find pages with high hub score.
     */
    @Query("SELECT a FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "ORDER BY a.hubScore DESC")
    List<ContentLinkAuthority> findTopHubScorePages(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Count orphan pages.
     */
    @Query("SELECT COUNT(a) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.isOrphanPage = true")
    long countOrphanPages(@Param("competitorId") UUID competitorId);

    /**
     * Count hub pages.
     */
    @Query("SELECT COUNT(a) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.isHubPage = true")
    long countHubPages(@Param("competitorId") UUID competitorId);

    /**
     * Get average authority score for competitor.
     */
    @Query("SELECT AVG(a.authorityScore) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId")
    Double getAverageAuthorityScore(@Param("competitorId") UUID competitorId);

    /**
     * Get average internal in-links.
     */
    @Query("SELECT AVG(a.internalInLinks) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId")
    Double getAverageInternalInLinks(@Param("competitorId") UUID competitorId);

    /**
     * Delete all authority data for competitor.
     */
    @Modifying
    @Query("DELETE FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId")
    void deleteByCompetitorId(@Param("competitorId") UUID competitorId);

    /**
     * Find top hub pages with pagination.
     */
    @Query("SELECT a FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.isHubPage = true ORDER BY a.hubScore DESC, a.authorityScore DESC")
    List<ContentLinkAuthority> findTopHubPages(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find orphan pages with pagination.
     */
    @Query("SELECT a FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.isOrphanPage = true ORDER BY a.content.wordCount DESC")
    List<ContentLinkAuthority> findOrphanPages(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Count pages with high authority score.
     */
    @Query("SELECT COUNT(a) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.authorityScore >= :minScore")
    long countByCompetitorIdAndAuthorityScoreGreaterThanEqual(
            @Param("competitorId") UUID competitorId,
            @Param("minScore") java.math.BigDecimal minScore);

    /**
     * Count pages with authority score in range.
     */
    @Query("SELECT COUNT(a) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.authorityScore >= :minScore AND a.authorityScore < :maxScore")
    long countByCompetitorIdAndAuthorityScoreBetween(
            @Param("competitorId") UUID competitorId,
            @Param("minScore") java.math.BigDecimal minScore,
            @Param("maxScore") java.math.BigDecimal maxScore);

    /**
     * Count pages with low authority score.
     */
    @Query("SELECT COUNT(a) FROM ContentLinkAuthority a WHERE a.competitor.id = :competitorId " +
           "AND a.authorityScore < :maxScore")
    long countByCompetitorIdAndAuthorityScoreLessThan(
            @Param("competitorId") UUID competitorId,
            @Param("maxScore") java.math.BigDecimal maxScore);
}
