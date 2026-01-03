package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.AgencyAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for AgencyAuditLog entities.
 */
@Repository
public interface AgencyAuditLogRepository extends JpaRepository<AgencyAuditLog, UUID> {

    /**
     * Find audit logs for an agency.
     */
    Page<AgencyAuditLog> findByAgencyIdOrderByCreatedAtDesc(UUID agencyId, Pageable pageable);

    /**
     * Find audit logs for a client.
     */
    Page<AgencyAuditLog> findByClientIdOrderByCreatedAtDesc(UUID clientId, Pageable pageable);

    /**
     * Find audit logs by action.
     */
    Page<AgencyAuditLog> findByAgencyIdAndActionOrderByCreatedAtDesc(UUID agencyId, String action, Pageable pageable);

    /**
     * Find audit logs by user.
     */
    Page<AgencyAuditLog> findByAgencyIdAndUserIdOrderByCreatedAtDesc(UUID agencyId, UUID userId, Pageable pageable);

    /**
     * Find audit logs with impersonation context.
     */
    @Query("SELECT a FROM AgencyAuditLog a WHERE a.agency.id = :agencyId AND a.impersonationContext IS NOT NULL " +
           "ORDER BY a.createdAt DESC")
    Page<AgencyAuditLog> findImpersonationLogs(@Param("agencyId") UUID agencyId, Pageable pageable);

    /**
     * Find audit logs in date range.
     */
    @Query("SELECT a FROM AgencyAuditLog a WHERE a.agency.id = :agencyId AND " +
           "a.createdAt BETWEEN :start AND :end ORDER BY a.createdAt DESC")
    List<AgencyAuditLog> findByAgencyIdAndDateRange(@Param("agencyId") UUID agencyId,
                                                     @Param("start") Instant start,
                                                     @Param("end") Instant end);

    /**
     * Count actions by type for agency.
     */
    @Query("SELECT a.action, COUNT(a) FROM AgencyAuditLog a WHERE a.agency.id = :agencyId " +
           "AND a.createdAt > :since GROUP BY a.action")
    List<Object[]> countActionsByType(@Param("agencyId") UUID agencyId, @Param("since") Instant since);

    /**
     * Find recent impersonation logs for client.
     */
    @Query("SELECT a FROM AgencyAuditLog a WHERE a.client.id = :clientId AND " +
           "a.action IN ('IMPERSONATION_STARTED', 'IMPERSONATION_ENDED') ORDER BY a.createdAt DESC")
    List<AgencyAuditLog> findRecentImpersonationsForClient(@Param("clientId") UUID clientId, Pageable pageable);
}
