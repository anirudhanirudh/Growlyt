package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.PageStatus;
import com.growlyt.module.website.entity.WebsitePage;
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
 * Repository for WebsitePage entity operations.
 */
@Repository
public interface WebsitePageRepository extends JpaRepository<WebsitePage, UUID> {

    /**
     * Find all pages for a website.
     */
    List<WebsitePage> findByWebsite_IdOrderBySortOrderAsc(UUID websiteId);

    /**
     * Find pages for a website with pagination.
     */
    Page<WebsitePage> findByWebsite_Id(UUID websiteId, Pageable pageable);

    /**
     * Find page by website and slug.
     */
    Optional<WebsitePage> findByWebsite_IdAndSlug(UUID websiteId, String slug);

    /**
     * Find page by ID and website ID (for authorization).
     */
    Optional<WebsitePage> findByIdAndWebsite_Id(UUID id, UUID websiteId);

    /**
     * Find navigation pages for a website.
     */
    List<WebsitePage> findByWebsite_IdAndIsInNavigationTrueOrderBySortOrderAsc(UUID websiteId);

    /**
     * Find pages by status.
     */
    List<WebsitePage> findByWebsite_IdAndStatus(UUID websiteId, PageStatus status);

    /**
     * Find published pages.
     */
    List<WebsitePage> findByWebsite_IdAndStatusOrderBySortOrderAsc(UUID websiteId, PageStatus status);

    /**
     * Find child pages.
     */
    List<WebsitePage> findByParentIdOrderBySortOrderAsc(UUID parentId);

    /**
     * Find root pages (no parent).
     */
    List<WebsitePage> findByWebsite_IdAndParentIdIsNullOrderBySortOrderAsc(UUID websiteId);

    /**
     * Find pages with unpublished changes.
     */
    List<WebsitePage> findByWebsite_IdAndHasUnpublishedChangesTrue(UUID websiteId);

    /**
     * Count pages by website.
     */
    long countByWebsite_Id(UUID websiteId);

    /**
     * Count published pages by website.
     */
    long countByWebsite_IdAndStatus(UUID websiteId, PageStatus status);

    /**
     * Check if slug exists for website.
     */
    boolean existsByWebsite_IdAndSlug(UUID websiteId, String slug);

    /**
     * Check if slug exists for website (excluding a specific page).
     */
    @Query("SELECT COUNT(p) > 0 FROM WebsitePage p WHERE p.website.id = :websiteId " +
           "AND p.slug = :slug AND p.id != :excludeId")
    boolean existsByWebsiteIdAndSlugExcluding(
            @Param("websiteId") UUID websiteId,
            @Param("slug") String slug,
            @Param("excludeId") UUID excludeId);

    /**
     * Get max sort order for a website.
     */
    @Query("SELECT COALESCE(MAX(p.sortOrder), 0) FROM WebsitePage p WHERE p.website.id = :websiteId")
    int getMaxSortOrder(@Param("websiteId") UUID websiteId);

    /**
     * Find home page.
     */
    @Query("SELECT p FROM WebsitePage p WHERE p.website.id = :websiteId " +
           "AND (p.pageType = 'HOME' OR p.slug = '/' OR p.slug = '')")
    Optional<WebsitePage> findHomePage(@Param("websiteId") UUID websiteId);

    /**
     * Update sort orders in bulk.
     */
    @Modifying
    @Query("UPDATE WebsitePage p SET p.sortOrder = :sortOrder WHERE p.id = :pageId")
    void updateSortOrder(@Param("pageId") UUID pageId, @Param("sortOrder") int sortOrder);

    /**
     * Mark all pages as having unpublished changes.
     */
    @Modifying
    @Query("UPDATE WebsitePage p SET p.hasUnpublishedChanges = true WHERE p.website.id = :websiteId")
    void markAllAsChanged(@Param("websiteId") UUID websiteId);

    /**
     * Clear unpublished changes flag for all pages.
     */
    @Modifying
    @Query("UPDATE WebsitePage p SET p.hasUnpublishedChanges = false, " +
           "p.publishedVersion = p.version WHERE p.website.id = :websiteId")
    void markAllAsPublished(@Param("websiteId") UUID websiteId);
}
