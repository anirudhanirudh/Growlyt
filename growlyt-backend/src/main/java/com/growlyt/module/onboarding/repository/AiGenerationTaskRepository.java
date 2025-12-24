package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.AiGenerationTask;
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
 * Repository for AiGenerationTask entities.
 */
@Repository
public interface AiGenerationTaskRepository extends JpaRepository<AiGenerationTask, UUID> {

    /**
     * Find tasks for an organization.
     */
    @Query("SELECT t FROM AiGenerationTask t WHERE t.organization.id = :organizationId ORDER BY t.createdAt DESC")
    List<AiGenerationTask> findByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find pending tasks.
     */
    @Query("SELECT t FROM AiGenerationTask t WHERE t.status = 'PENDING' AND t.expiresAt > :now ORDER BY t.createdAt")
    List<AiGenerationTask> findPendingTasks(@Param("now") Instant now);

    /**
     * Find processing tasks.
     */
    @Query("SELECT t FROM AiGenerationTask t WHERE t.status = 'PROCESSING' ORDER BY t.startedAt")
    List<AiGenerationTask> findProcessingTasks();

    /**
     * Find task by ID and organization.
     */
    @Query("SELECT t FROM AiGenerationTask t WHERE t.id = :id AND t.organization.id = :organizationId")
    Optional<AiGenerationTask> findByIdAndOrganizationId(@Param("id") UUID id, @Param("organizationId") UUID organizationId);

    /**
     * Find active tasks for an organization.
     */
    @Query("SELECT t FROM AiGenerationTask t WHERE t.organization.id = :organizationId AND t.status IN ('PENDING', 'PROCESSING') AND t.expiresAt > :now")
    List<AiGenerationTask> findActiveByOrganizationId(@Param("organizationId") UUID organizationId, @Param("now") Instant now);

    /**
     * Find tasks by type for an organization.
     */
    @Query("SELECT t FROM AiGenerationTask t WHERE t.organization.id = :organizationId AND t.taskType = :taskType ORDER BY t.createdAt DESC")
    List<AiGenerationTask> findByOrganizationIdAndTaskType(@Param("organizationId") UUID organizationId, @Param("taskType") String taskType);

    /**
     * Count pending tasks.
     */
    @Query("SELECT COUNT(t) FROM AiGenerationTask t WHERE t.status = 'PENDING'")
    long countPending();

    /**
     * Count processing tasks.
     */
    @Query("SELECT COUNT(t) FROM AiGenerationTask t WHERE t.status = 'PROCESSING'")
    long countProcessing();

    /**
     * Delete expired tasks.
     */
    @Modifying
    @Query("DELETE FROM AiGenerationTask t WHERE t.expiresAt < :now")
    void deleteExpiredTasks(@Param("now") Instant now);

    /**
     * Update stuck processing tasks to failed.
     */
    @Modifying
    @Query("UPDATE AiGenerationTask t SET t.status = 'FAILED', t.errorMessage = 'Task timed out' WHERE t.status = 'PROCESSING' AND t.startedAt < :timeout")
    void failStuckTasks(@Param("timeout") Instant timeout);
}
