package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.SectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SectionType entity operations.
 */
@Repository
public interface SectionTypeRepository extends JpaRepository<SectionType, UUID> {

    /**
     * Find section type by key.
     */
    Optional<SectionType> findByTypeKey(String typeKey);

    /**
     * Check if section type exists by key.
     */
    boolean existsByTypeKey(String typeKey);

    /**
     * Find all active section types.
     */
    List<SectionType> findByIsActiveTrueOrderByDisplayOrderAscNameAsc();

    /**
     * Find section types by category.
     */
    List<SectionType> findByCategoryAndIsActiveTrueOrderByDisplayOrderAscNameAsc(String category);

    /**
     * Find non-premium section types.
     */
    List<SectionType> findByIsActiveTrueAndIsPremiumFalseOrderByDisplayOrderAscNameAsc();

    /**
     * Find section types allowed for a specific page type.
     */
    @Query(value = "SELECT * FROM section_types WHERE is_active = true " +
           "AND (allowed_page_types IS NULL OR :pageType = ANY(allowed_page_types)) " +
           "ORDER BY display_order ASC, name ASC",
           nativeQuery = true)
    List<SectionType> findByAllowedPageType(@Param("pageType") String pageType);

    /**
     * Get all categories.
     */
    @Query("SELECT DISTINCT st.category FROM SectionType st WHERE st.isActive = true ORDER BY st.category")
    List<String> findAllCategories();

    /**
     * Count section types by category.
     */
    long countByCategoryAndIsActiveTrue(String category);

    /**
     * Find section types by multiple type keys.
     */
    List<SectionType> findByTypeKeyIn(List<String> typeKeys);
}
