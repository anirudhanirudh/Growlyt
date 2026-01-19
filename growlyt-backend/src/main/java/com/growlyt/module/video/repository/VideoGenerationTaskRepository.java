package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VideoGenerationTask;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VideoGenerationTaskRepository extends JpaRepository<VideoGenerationTask, UUID> {

    /**
     * Find tasks for entity.
     */
    List<VideoGenerationTask> findByEntityIdAndEntityTypeOrderByCreatedAtDesc(UUID entityId, String entityType);

    /**
     * Find latest task for entity.
     */
    @Query("SELECT t FROM VideoGenerationTask t WHERE t.entityId = :entityId AND t.entityType = :entityType " +
            "ORDER BY t.createdAt DESC")
    List<VideoGenerationTask> findLatestByEntity(
            @Param("entityId") UUID entityId,
            @Param("entityType") String entityType,
            Pageable pageable);

    /**
     * Find active tasks for organization.
     */
    @Query("SELECT t FROM VideoGenerationTask t WHERE t.organization.id = :orgId " +
            "AND t.status IN ('PENDING', 'QUEUED', 'PROCESSING') ORDER BY t.createdAt DESC")
    List<VideoGenerationTask> findActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find pending tasks for processing.
     */
    @Query("SELECT t FROM VideoGenerationTask t WHERE t.status = 'PENDING' " +
            "ORDER BY t.createdAt ASC")
    List<VideoGenerationTask> findPendingForProcessing(Pageable pageable);

    /**
     * Find stuck tasks.
     */
    @Query("SELECT t FROM VideoGenerationTask t WHERE t.status = 'PROCESSING' " +
            "AND t.startedAt < :threshold")
    List<VideoGenerationTask> findStuckProcessing(@Param("threshold") Instant threshold);

    /**
     * Find failed tasks that can be retried.
     */
    @Query("SELECT t FROM VideoGenerationTask t WHERE t.status = 'FAILED' " +
            "AND t.retryCount < t.maxRetries ORDER BY t.completedAt DESC")
    List<VideoGenerationTask> findRetryable(Pageable pageable);

    /**
     * Find by provider task ID.
     */
    Optional<VideoGenerationTask> findByProviderTaskId(String providerTaskId);

    /**
     * Count active tasks for organization.
     */
    @Query("SELECT COUNT(t) FROM VideoGenerationTask t WHERE t.organization.id = :orgId " +
            "AND t.status IN ('PENDING', 'QUEUED', 'PROCESSING')")
    long countActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find tasks by organization and type.
     */
    @Query("SELECT t FROM VideoGenerationTask t WHERE t.organization.id = :orgId " +
            "AND t.taskType = :taskType ORDER BY t.createdAt DESC")
    List<VideoGenerationTask> findByOrganizationIdAndTaskTypeOrderByCreatedAtDesc(
            @Param("orgId") UUID organizationId,
            @Param("taskType") String taskType);
}
