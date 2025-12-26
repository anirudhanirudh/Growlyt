package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.GenerationStatus;
import com.growlyt.module.website.entity.WebsiteGenerationTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for WebsiteGenerationTask entity operations.
 */
@Repository
public interface WebsiteGenerationTaskRepository extends JpaRepository<WebsiteGenerationTask, UUID> {

    /**
     * Find task by ID and organization.
     */
    Optional<WebsiteGenerationTask> findByIdAndOrganization_Id(UUID id, UUID organizationId);

    /**
     * Find tasks for a website.
     */
    List<WebsiteGenerationTask> findByWebsite_IdOrderByCreatedAtDesc(UUID websiteId);

    /**
     * Find active tasks for a website.
     */
    @Query("SELECT t FROM WebsiteGenerationTask t WHERE t.website.id = :websiteId " +
           "AND t.status IN ('PENDING', 'QUEUED', 'IN_PROGRESS') ORDER BY t.createdAt DESC")
    List<WebsiteGenerationTask> findActiveTasksForWebsite(@Param("websiteId") UUID websiteId);

    /**
     * Find pending and queued tasks for processing.
     */
    @Query("SELECT t FROM WebsiteGenerationTask t WHERE t.status IN ('PENDING', 'QUEUED') " +
           "AND t.expiresAt > :now ORDER BY t.createdAt ASC")
    List<WebsiteGenerationTask> findPendingTasks(@Param("now") Instant now);

    /**
     * Find stale in-progress tasks.
     */
    @Query("SELECT t FROM WebsiteGenerationTask t WHERE t.status = 'IN_PROGRESS' " +
           "AND t.startedAt < :cutoff")
    List<WebsiteGenerationTask> findStaleTasks(@Param("cutoff") Instant cutoff);

    /**
     * Find expired tasks.
     */
    @Query("SELECT t FROM WebsiteGenerationTask t WHERE t.expiresAt < :now " +
           "AND t.status NOT IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    List<WebsiteGenerationTask> findExpiredTasks(@Param("now") Instant now);

    /**
     * Count active tasks for organization.
     */
    @Query("SELECT COUNT(t) FROM WebsiteGenerationTask t WHERE t.organization.id = :orgId " +
           "AND t.status IN ('PENDING', 'QUEUED', 'IN_PROGRESS')")
    long countActiveTasksForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Find the latest task for a website.
     */
    Optional<WebsiteGenerationTask> findFirstByWebsite_IdOrderByCreatedAtDesc(UUID websiteId);

    /**
     * Update task progress.
     */
    @Modifying
    @Query("UPDATE WebsiteGenerationTask t SET t.progress = :progress, t.currentStep = :step " +
           "WHERE t.id = :taskId")
    void updateProgress(@Param("taskId") UUID taskId, @Param("progress") int progress, @Param("step") String step);

    /**
     * Cancel all pending tasks for a website.
     */
    @Modifying
    @Query("UPDATE WebsiteGenerationTask t SET t.status = 'CANCELLED', t.completedAt = :now " +
           "WHERE t.website.id = :websiteId AND t.status IN ('PENDING', 'QUEUED')")
    void cancelPendingTasksForWebsite(@Param("websiteId") UUID websiteId, @Param("now") Instant now);

    /**
     * Delete expired tasks older than a cutoff date.
     */
    @Modifying
    @Query("DELETE FROM WebsiteGenerationTask t WHERE t.expiresAt < :cutoff " +
           "AND t.status IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    void deleteExpiredTasks(@Param("cutoff") Instant cutoff);
}
