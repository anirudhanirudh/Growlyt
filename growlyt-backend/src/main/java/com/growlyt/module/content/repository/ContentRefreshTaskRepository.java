package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.ContentRefreshTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContentRefreshTaskRepository extends JpaRepository<ContentRefreshTask, UUID> {

    // Find by organization
    Page<ContentRefreshTask> findByOrganizationIdOrderByPriorityDesc(UUID organizationId, Pageable pageable);

    // Find by ID and org
    Optional<ContentRefreshTask> findByIdAndOrganizationId(UUID id, UUID organizationId);

    // Find by status
    Page<ContentRefreshTask> findByOrganizationIdAndStatusOrderByPriorityDesc(UUID organizationId, String status, Pageable pageable);

    List<ContentRefreshTask> findByOrganizationIdAndStatusOrderByPriorityDesc(UUID organizationId, String status);

    // Find pending tasks
    @Query("SELECT t FROM ContentRefreshTask t WHERE t.organization.id = :orgId " +
           "AND t.status = 'PENDING' ORDER BY t.priority DESC, t.createdAt ASC")
    List<ContentRefreshTask> findPendingTasks(@Param("orgId") UUID organizationId);

    @Query("SELECT t FROM ContentRefreshTask t WHERE t.organization.id = :orgId " +
           "AND t.status = 'PENDING' ORDER BY t.priority DESC, t.createdAt ASC")
    Page<ContentRefreshTask> findPendingTasks(@Param("orgId") UUID organizationId, Pageable pageable);

    // Find high priority tasks
    @Query("SELECT t FROM ContentRefreshTask t WHERE t.organization.id = :orgId " +
           "AND t.status = 'PENDING' AND t.priority >= 80 ORDER BY t.priority DESC")
    List<ContentRefreshTask> findHighPriorityTasks(@Param("orgId") UUID organizationId);

    // Find by article
    List<ContentRefreshTask> findByArticleIdOrderByCreatedAtDesc(UUID articleId);

    Optional<ContentRefreshTask> findByArticleIdAndStatus(UUID articleId, String status);

    // Find by trigger type
    List<ContentRefreshTask> findByOrganizationIdAndTriggerTypeOrderByPriorityDesc(UUID organizationId, String triggerType);

    // Count
    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    @Query("SELECT COUNT(t) FROM ContentRefreshTask t WHERE t.organization.id = :orgId AND t.priority >= 80")
    long countHighPriority(@Param("orgId") UUID organizationId);

    // Stats
    @Query("SELECT t.triggerType, COUNT(t) FROM ContentRefreshTask t " +
           "WHERE t.organization.id = :orgId AND t.status = 'PENDING' " +
           "GROUP BY t.triggerType")
    List<Object[]> countByTriggerType(@Param("orgId") UUID organizationId);

    // Find by organization and status with pagination
    Page<ContentRefreshTask> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    // Find top priority tasks by organization
    @Query("SELECT t FROM ContentRefreshTask t WHERE t.organization.id = :orgId " +
           "AND t.status = 'PENDING' ORDER BY t.priority DESC, t.impactScore DESC")
    List<ContentRefreshTask> findTopPriorityByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    default List<ContentRefreshTask> findTopPriorityByOrganizationId(UUID organizationId, int limit) {
        return findTopPriorityByOrganizationId(organizationId, PageRequest.of(0, limit));
    }
}
