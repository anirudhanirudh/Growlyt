package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoProject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public interface VideoProjectRepository extends JpaRepository<VideoProject, UUID> {

    /**
     * Find all projects for organization.
     */
    Page<VideoProject> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find projects by status.
     */
    @Query("SELECT p FROM VideoProject p WHERE p.organization.id = :orgId AND p.status = :status " +
            "ORDER BY p.createdAt DESC")
    Page<VideoProject> findByOrganizationIdAndStatus(
            @Param("orgId") UUID organizationId,
            @Param("status") String status,
            Pageable pageable);

    /**
     * Find projects by video type.
     */
    @Query("SELECT p FROM VideoProject p WHERE p.organization.id = :orgId AND p.videoType = :videoType " +
            "ORDER BY p.createdAt DESC")
    Page<VideoProject> findByOrganizationIdAndVideoType(
            @Param("orgId") UUID organizationId,
            @Param("videoType") String videoType,
            Pageable pageable);

    /**
     * Find projects with filters.
     */
    @Query("SELECT p FROM VideoProject p WHERE p.organization.id = :orgId " +
            "AND (:status IS NULL OR p.status = :status) " +
            "AND (:videoType IS NULL OR p.videoType = :videoType) " +
            "AND (:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<VideoProject> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("status") String status,
            @Param("videoType") String videoType,
            @Param("search") String search,
            Pageable pageable);

    /**
     * Find recent projects.
     */
    @Query("SELECT p FROM VideoProject p WHERE p.organization.id = :orgId ORDER BY p.createdAt DESC")
    List<VideoProject> findRecentByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find projects by source article.
     */
    List<VideoProject> findBySourceArticleId(UUID articleId);

    /**
     * Count projects by status.
     */
    @Query("SELECT p.status as status, COUNT(p) as count FROM VideoProject p " +
            "WHERE p.organization.id = :orgId GROUP BY p.status")
    List<Object[]> countByStatusForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Get statistics for organization.
     */
    @Query("SELECT COUNT(p) as totalProjects, " +
            "SUM(CASE WHEN p.status = 'READY' THEN 1 ELSE 0 END) as readyProjects, " +
            "SUM(CASE WHEN p.status = 'PUBLISHED' THEN 1 ELSE 0 END) as publishedProjects, " +
            "SUM(COALESCE(p.outputDurationSeconds, 0)) as totalDurationSeconds " +
            "FROM VideoProject p WHERE p.organization.id = :orgId")
    Object[] getStatsForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Find projects currently generating.
     */
    @Query("SELECT p FROM VideoProject p WHERE p.status = 'GENERATING' " +
            "AND p.generationStartedAt < :threshold ORDER BY p.generationStartedAt ASC")
    List<VideoProject> findStuckGenerating(@Param("threshold") Instant threshold);

    /**
     * Search projects by title.
     */
    @Query("SELECT p FROM VideoProject p WHERE p.organization.id = :orgId " +
            "AND LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY p.createdAt DESC")
    List<VideoProject> searchByTitle(@Param("orgId") UUID organizationId, @Param("search") String search);

    /**
     * Count total videos for organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Count ready videos for organization.
     */
    @Query("SELECT COUNT(p) FROM VideoProject p WHERE p.organization.id = :orgId AND p.status = 'READY'")
    long countReadyByOrganizationId(@Param("orgId") UUID organizationId);
}
