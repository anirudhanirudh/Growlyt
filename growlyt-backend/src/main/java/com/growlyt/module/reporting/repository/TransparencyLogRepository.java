package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.ActionType;
import com.growlyt.module.reporting.entity.OutcomeStatus;
import com.growlyt.module.reporting.entity.TransparencyLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransparencyLogRepository extends JpaRepository<TransparencyLog, UUID> {

    Page<TransparencyLog> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<TransparencyLog> findByOrganizationIdAndActionType(
            UUID organizationId, ActionType actionType, Pageable pageable);

    Page<TransparencyLog> findByOrganizationIdAndOutcomeStatus(
            UUID organizationId, OutcomeStatus status, Pageable pageable);

    @Query("SELECT t FROM TransparencyLog t WHERE t.organizationId = :orgId AND t.performedAt BETWEEN :startDate AND :endDate ORDER BY t.performedAt DESC")
    Page<TransparencyLog> findByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            Pageable pageable);

    @Query("SELECT t FROM TransparencyLog t WHERE t.relatedEntityType = :entityType AND t.relatedEntityId = :entityId ORDER BY t.performedAt DESC")
    List<TransparencyLog> findByRelatedEntity(
            @Param("entityType") String entityType,
            @Param("entityId") UUID entityId);

    @Query("SELECT t FROM TransparencyLog t WHERE t.organizationId = :orgId AND t.outcomeStatus = 'PENDING' AND t.performedAt < :before")
    List<TransparencyLog> findPendingOutcomes(
            @Param("orgId") UUID organizationId,
            @Param("before") Instant before);

    @Query("SELECT t.actionType, COUNT(t) FROM TransparencyLog t WHERE t.organizationId = :orgId AND t.performedAt >= :since GROUP BY t.actionType")
    List<Object[]> countByActionTypeSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT t.outcomeStatus, COUNT(t) FROM TransparencyLog t WHERE t.organizationId = :orgId AND t.performedAt >= :since GROUP BY t.outcomeStatus")
    List<Object[]> countByOutcomeStatusSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(t) FROM TransparencyLog t WHERE t.organizationId = :orgId AND t.outcomeStatus = :status")
    long countByOrganizationAndStatus(@Param("orgId") UUID organizationId, @Param("status") OutcomeStatus status);

    void deleteByOrganizationIdAndPerformedAtBefore(UUID organizationId, Instant before);
}
