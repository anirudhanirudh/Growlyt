package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.Industry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Industry entities.
 */
@Repository
public interface IndustryRepository extends JpaRepository<Industry, UUID> {

    /**
     * Find industry by slug.
     */
    Optional<Industry> findBySlug(String slug);

    /**
     * Find all active top-level industries.
     */
    @Query("SELECT i FROM Industry i WHERE i.parent IS NULL AND i.isActive = true ORDER BY i.displayOrder")
    List<Industry> findAllTopLevel();

    /**
     * Find all active sub-industries by parent.
     */
    @Query("SELECT i FROM Industry i WHERE i.parent.id = :parentId AND i.isActive = true ORDER BY i.displayOrder")
    List<Industry> findByParentId(@Param("parentId") UUID parentId);

    /**
     * Find all active industries.
     */
    @Query("SELECT i FROM Industry i WHERE i.isActive = true ORDER BY i.displayOrder, i.name")
    List<Industry> findAllActive();

    /**
     * Search industries by name.
     */
    @Query("SELECT i FROM Industry i WHERE i.isActive = true AND LOWER(i.name) LIKE LOWER(CONCAT('%', :query, '%')) ORDER BY i.displayOrder")
    List<Industry> searchByName(@Param("query") String query);

    /**
     * Find industries with their children (for tree view).
     */
    @Query("SELECT DISTINCT i FROM Industry i LEFT JOIN FETCH i.children WHERE i.parent IS NULL AND i.isActive = true ORDER BY i.displayOrder")
    List<Industry> findAllWithChildren();

    /**
     * Check if slug exists.
     */
    boolean existsBySlug(String slug);
}
