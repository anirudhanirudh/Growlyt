package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.RoadmapStatus;
import com.growlyt.module.competitor.entity.SeoRoadmap;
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
 * Repository for SeoRoadmap entity operations.
 */
@Repository
public interface SeoRoadmapRepository extends JpaRepository<SeoRoadmap, UUID> {

    /**
     * Find roadmaps by organization with pagination.
     */
    Page<SeoRoadmap> findByOrganizationIdOrderByGeneratedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find the latest roadmap for organization.
     */
    Optional<SeoRoadmap> findFirstByOrganizationIdOrderByGeneratedAtDesc(UUID organizationId);

    /**
     * Find active roadmap for organization.
     */
    Optional<SeoRoadmap> findByOrganizationIdAndStatus(UUID organizationId, RoadmapStatus status);

    /**
     * Find roadmaps by status.
     */
    List<SeoRoadmap> findByOrganizationIdAndStatusOrderByGeneratedAtDesc(UUID organizationId, RoadmapStatus status);

    /**
     * Find all active roadmaps.
     */
    @Query("SELECT r FROM SeoRoadmap r WHERE r.status = 'ACTIVE' ORDER BY r.generatedAt DESC")
    List<SeoRoadmap> findAllActiveRoadmaps();

    /**
     * Count roadmaps by status for organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, RoadmapStatus status);

    /**
     * Check if organization has active roadmap.
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM SeoRoadmap r " +
           "WHERE r.organization.id = :orgId AND r.status = 'ACTIVE'")
    boolean hasActiveRoadmap(@Param("orgId") UUID organizationId);

    /**
     * Get roadmap with highest completion.
     */
    @Query("SELECT r FROM SeoRoadmap r WHERE r.organization.id = :orgId " +
           "AND r.status = 'ACTIVE' ORDER BY r.completionPercentage DESC")
    List<SeoRoadmap> findByCompletionProgress(@Param("orgId") UUID organizationId, Pageable pageable);
}
