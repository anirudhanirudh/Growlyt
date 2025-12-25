package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsiteStatus;
import com.growlyt.module.website.entity.WebsiteType;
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
 * Repository for Website entity operations.
 */
@Repository
public interface WebsiteRepository extends JpaRepository<Website, UUID> {

    /**
     * Find all websites for an organization.
     */
    Page<Website> findByOrganization_Id(UUID organizationId, Pageable pageable);

    /**
     * Find all websites for an organization (no pagination).
     */
    List<Website> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId);

    /**
     * Find websites by organization and status.
     */
    List<Website> findByOrganization_IdAndStatus(UUID organizationId, WebsiteStatus status);

    /**
     * Find websites by organization and type.
     */
    List<Website> findByOrganization_IdAndType(UUID organizationId, WebsiteType type);

    /**
     * Find a website by ID and organization (for authorization).
     */
    Optional<Website> findByIdAndOrganization_Id(UUID id, UUID organizationId);

    /**
     * Check if website exists by ID and organization.
     */
    boolean existsByIdAndOrganization_Id(UUID id, UUID organizationId);

    /**
     * Find a website by subdomain.
     */
    Optional<Website> findBySubdomain(String subdomain);

    /**
     * Check if a subdomain is already taken.
     */
    boolean existsBySubdomain(String subdomain);

    /**
     * Check if a custom domain is already registered.
     */
    boolean existsByCustomDomain(String customDomain);

    /**
     * Count websites by organization.
     */
    long countByOrganization_Id(UUID organizationId);

    /**
     * Count websites by organization and type.
     */
    long countByOrganization_IdAndType(UUID organizationId, WebsiteType type);

    /**
     * Count published websites by organization.
     */
    long countByOrganization_IdAndStatus(UUID organizationId, WebsiteStatus status);

    /**
     * Check if organization has a website of a specific type.
     */
    boolean existsByOrganization_IdAndType(UUID organizationId, WebsiteType type);

    /**
     * Find website by custom domain.
     */
    Optional<Website> findByCustomDomain(String customDomain);

    /**
     * Find all published websites.
     */
    @Query("SELECT w FROM Website w WHERE w.status = 'PUBLISHED'")
    List<Website> findAllPublished();

    /**
     * Find websites that need generation task cleanup.
     */
    @Query("SELECT w FROM Website w WHERE w.generationStatus IN ('QUEUED', 'IN_PROGRESS') " +
           "AND w.updatedAt < :cutoffTime")
    List<Website> findStaleGenerationTasks(@Param("cutoffTime") java.time.Instant cutoffTime);

    /**
     * Find website by generation task ID.
     */
    Optional<Website> findByGenerationTaskId(String taskId);

    /**
     * Count active websites for analytics.
     */
    @Query("SELECT COUNT(w) FROM Website w WHERE w.status IN ('DRAFT', 'PUBLISHED', 'GENERATING')")
    long countActiveWebsites();

    /**
     * Get website count by type for organization (for limit enforcement).
     */
    @Query("SELECT w.type, COUNT(w) FROM Website w WHERE w.organization.id = :orgId " +
           "AND w.status != 'ARCHIVED' GROUP BY w.type")
    List<Object[]> countByTypeForOrganization(@Param("orgId") UUID organizationId);
}
