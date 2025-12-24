package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.PageSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for PageSection entity operations.
 */
@Repository
public interface PageSectionRepository extends JpaRepository<PageSection, UUID> {

    /**
     * Find all sections for a page.
     */
    List<PageSection> findByPageIdOrderBySortOrderAsc(UUID pageId);

    /**
     * Find section by ID and page ID.
     */
    Optional<PageSection> findByIdAndPageId(UUID id, UUID pageId);

    /**
     * Find visible sections for a page.
     */
    List<PageSection> findByPageIdAndIsVisibleTrueOrderBySortOrderAsc(UUID pageId);

    /**
     * Find sections by type.
     */
    List<PageSection> findByPageIdAndSectionType(UUID pageId, String sectionType);

    /**
     * Find section by key.
     */
    Optional<PageSection> findByPageIdAndSectionKey(UUID pageId, String sectionKey);

    /**
     * Count sections by page.
     */
    long countByPageId(UUID pageId);

    /**
     * Get max sort order for a page.
     */
    @Query("SELECT COALESCE(MAX(s.sortOrder), 0) FROM PageSection s WHERE s.page.id = :pageId")
    int getMaxSortOrder(@Param("pageId") UUID pageId);

    /**
     * Update sort order.
     */
    @Modifying
    @Query("UPDATE PageSection s SET s.sortOrder = :sortOrder WHERE s.id = :sectionId")
    void updateSortOrder(@Param("sectionId") UUID sectionId, @Param("sortOrder") int sortOrder);

    /**
     * Delete all sections for a page.
     */
    void deleteByPageId(UUID pageId);

    /**
     * Find hero section for a page.
     */
    @Query("SELECT s FROM PageSection s WHERE s.page.id = :pageId " +
           "AND s.sectionType = 'HERO' ORDER BY s.sortOrder ASC LIMIT 1")
    Optional<PageSection> findHeroSection(@Param("pageId") UUID pageId);

    /**
     * Find CTA sections for a page.
     */
    @Query("SELECT s FROM PageSection s WHERE s.page.id = :pageId " +
           "AND s.sectionType LIKE 'CTA%' ORDER BY s.sortOrder ASC")
    List<PageSection> findCtaSections(@Param("pageId") UUID pageId);

    /**
     * Check if page has a specific section type.
     */
    boolean existsByPageIdAndSectionType(UUID pageId, String sectionType);
}
