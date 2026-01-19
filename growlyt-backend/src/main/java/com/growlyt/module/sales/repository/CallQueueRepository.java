package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.CallQueue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CallQueue entity.
 */
@Repository
public interface CallQueueRepository extends JpaRepository<CallQueue, UUID> {

    Page<CallQueue> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<CallQueue> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT q FROM CallQueue q WHERE q.organization.id = :orgId AND q.status = 'PENDING' " +
            "AND (q.scheduledAt IS NULL OR q.scheduledAt <= :now) " +
            "AND (q.nextAttemptAt IS NULL OR q.nextAttemptAt <= :now) " +
            "ORDER BY q.priority DESC, q.createdAt ASC")
    List<CallQueue> findQueueItemsReadyToProcess(
            @Param("orgId") UUID organizationId,
            @Param("now") Instant now,
            Pageable pageable);

    @Query("SELECT q FROM CallQueue q WHERE q.organization.id = :orgId " +
            "AND q.status IN ('PENDING', 'IN_PROGRESS') " +
            "ORDER BY q.priority DESC, q.scheduledAt ASC NULLS LAST")
    Page<CallQueue> findActiveQueue(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT COUNT(q) FROM CallQueue q WHERE q.organization.id = :orgId " +
            "AND q.status IN ('PENDING', 'IN_PROGRESS')")
    long countActiveQueueItems(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(q) FROM CallQueue q WHERE q.organization.id = :orgId " +
            "AND q.status = 'IN_PROGRESS'")
    long countInProgressItems(@Param("orgId") UUID organizationId);

    Optional<CallQueue> findBySalesLeadIdAndStatus(UUID salesLeadId, String status);

    @Query("SELECT CASE WHEN COUNT(q) > 0 THEN true ELSE false END FROM CallQueue q " +
            "WHERE q.salesLead.id = :leadId AND q.status IN ('PENDING', 'IN_PROGRESS')")
    boolean isLeadInActiveQueue(@Param("leadId") UUID salesLeadId);

    Page<CallQueue> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    @Query("SELECT q FROM CallQueue q WHERE q.organization.id = :orgId " +
            "AND q.status = 'PENDING' ORDER BY q.priority DESC, q.createdAt ASC")
    List<CallQueue> findPendingByOrganizationId(@Param("orgId") UUID organizationId);
}
