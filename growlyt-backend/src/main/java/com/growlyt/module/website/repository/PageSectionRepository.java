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
    List<PageSection> findByPage_IdOrderBySortOrderAsc(UUID pageId);

    /**
     * Find section by ID and page ID.
     */
    Optional<PageSection> findByIdAndPage_Id(UUID id, UUID pageId);

    /**
     * Find visible sections for a page.
     */
    List<PageSection> findByPage_IdAndIsVisibleTrueOrderBySortOrderAsc(UUID pageId);

    /**
     * Find sections by type.
     */
    List<PageSection> findByPage_IdAndSectionType(UUID pageId, String sectionType);

    /**
     * Find section by key.
     */
    Optional<PageSection> findByPage_IdAndSectionKey(UUID pageId, String sectionKey);

    /**
     * Count sections by page.
     */
    long countByPage_Id(UUID pageId);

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
    void deleteByPage_Id(UUID pageId);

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
    boolean existsByPage_IdAndSectionType(UUID pageId, String sectionType);
}
