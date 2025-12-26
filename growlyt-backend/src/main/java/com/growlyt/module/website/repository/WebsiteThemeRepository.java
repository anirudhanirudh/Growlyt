package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.WebsiteTheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for WebsiteTheme entity operations.
 */
@Repository
public interface WebsiteThemeRepository extends JpaRepository<WebsiteTheme, UUID> {

    /**
     * Find a theme by slug.
     */
    Optional<WebsiteTheme> findBySlug(String slug);

    /**
     * Find all active themes.
     */
    List<WebsiteTheme> findByIsActiveTrueOrderByNameAsc();

    /**
     * Find active themes by category.
     */
    List<WebsiteTheme> findByCategoryAndIsActiveTrueOrderByNameAsc(String category);

    /**
     * Find free (non-premium) active themes.
     */
    List<WebsiteTheme> findByIsActiveTrueAndIsPremiumFalseOrderByNameAsc();

    /**
     * Find premium active themes.
     */
    List<WebsiteTheme> findByIsActiveTrueAndIsPremiumTrueOrderByNameAsc();

    /**
     * Check if a slug is taken.
     */
    boolean existsBySlug(String slug);

    /**
     * Find themes recommended for an industry.
     */
    @Query(value = "SELECT * FROM website_themes t WHERE :industry = ANY(t.industries) AND t.is_active = true", nativeQuery = true)
    List<WebsiteTheme> findByIndustry(String industry);

    /**
     * Count active themes.
     */
    long countByIsActiveTrue();
}
