package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.ContentLink;
import com.growlyt.module.competitor.entity.LinkContext;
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
 * Repository for ContentLink entity operations.
 */
@Repository
public interface ContentLinkRepository extends JpaRepository<ContentLink, UUID> {

    /**
     * Find links by competitor with pagination.
     */
    Page<ContentLink> findByCompetitorId(UUID competitorId, Pageable pageable);

    /**
     * Find outgoing links from a source content.
     */
    List<ContentLink> findBySourceContentId(UUID sourceContentId);

    /**
     * Find incoming links to a target content.
     */
    List<ContentLink> findByTargetContentId(UUID targetContentId);

    /**
     * Find internal links for competitor.
     */
    @Query("SELECT l FROM ContentLink l WHERE l.competitor.id = :competitorId AND l.isInternal = true")
    List<ContentLink> findInternalLinks(@Param("competitorId") UUID competitorId);

    /**
     * Find body links (most valuable for SEO).
     */
    @Query("SELECT l FROM ContentLink l WHERE l.competitor.id = :competitorId " +
           "AND l.linkContext = 'BODY' AND l.isInternal = true")
    List<ContentLink> findBodyLinks(@Param("competitorId") UUID competitorId);

    /**
     * Find links by context type.
     */
    List<ContentLink> findByCompetitorIdAndLinkContext(UUID competitorId, LinkContext context);

    /**
     * Find existing link by source and target URL.
     */
    Optional<ContentLink> findBySourceContentIdAndTargetUrl(UUID sourceContentId, String targetUrl);

    /**
     * Count outgoing links from a content.
     */
    @Query("SELECT COUNT(l) FROM ContentLink l WHERE l.sourceContent.id = :contentId")
    long countOutgoingLinks(@Param("contentId") UUID contentId);

    /**
     * Count incoming links to a content.
     */
    @Query("SELECT COUNT(l) FROM ContentLink l WHERE l.targetContent.id = :contentId")
    long countIncomingLinks(@Param("contentId") UUID contentId);

    /**
     * Count internal incoming links.
     */
    @Query("SELECT COUNT(l) FROM ContentLink l WHERE l.targetContent.id = :contentId " +
           "AND l.isInternal = true")
    long countInternalIncomingLinks(@Param("contentId") UUID contentId);

    /**
     * Count internal outgoing links.
     */
    @Query("SELECT COUNT(l) FROM ContentLink l WHERE l.sourceContent.id = :contentId " +
           "AND l.isInternal = true")
    long countInternalOutgoingLinks(@Param("contentId") UUID contentId);

    /**
     * Find orphan pages (content with no internal incoming links).
     */
    @Query("SELECT DISTINCT c.id FROM CompetitorContent c WHERE c.competitor.id = :competitorId " +
           "AND NOT EXISTS (SELECT 1 FROM ContentLink l WHERE l.targetContent.id = c.id AND l.isInternal = true)")
    List<UUID> findOrphanPageIds(@Param("competitorId") UUID competitorId);

    /**
     * Get link context distribution for a competitor.
     */
    @Query("SELECT l.linkContext, COUNT(l) FROM ContentLink l WHERE l.competitor.id = :competitorId " +
           "AND l.isInternal = true GROUP BY l.linkContext")
    List<Object[]> getLinkContextDistribution(@Param("competitorId") UUID competitorId);

    /**
     * Delete all links for a competitor.
     */
    @Modifying
    @Query("DELETE FROM ContentLink l WHERE l.competitor.id = :competitorId")
    void deleteByCompetitorId(@Param("competitorId") UUID competitorId);

    /**
     * Delete links from a source content.
     */
    @Modifying
    @Query("DELETE FROM ContentLink l WHERE l.sourceContent.id = :sourceContentId")
    void deleteBySourceContentId(@Param("sourceContentId") UUID sourceContentId);

    /**
     * Count total internal links for competitor.
     */
    @Query("SELECT COUNT(l) FROM ContentLink l WHERE l.competitor.id = :competitorId AND l.isInternal = true")
    long countInternalLinksByCompetitorId(@Param("competitorId") UUID competitorId);

    /**
     * Get average internal links per page for competitor.
     */
    @Query("SELECT AVG(cnt) FROM (SELECT COUNT(l) as cnt FROM ContentLink l " +
           "WHERE l.competitor.id = :competitorId AND l.isInternal = true " +
           "GROUP BY l.sourceContent.id) sub")
    Double getAverageInternalLinksPerPage(@Param("competitorId") UUID competitorId);
}
