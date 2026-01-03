package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AutopilotExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for AutopilotExecution entity.
 */
@Repository
public interface AutopilotExecutionRepository extends JpaRepository<AutopilotExecution, UUID> {

    Page<AutopilotExecution> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    List<AutopilotExecution> findByAutopilotConfig_IdOrderByCreatedAtDesc(UUID configId);

    @Query("SELECT ae FROM AutopilotExecution ae WHERE ae.organization.id = :orgId " +
           "AND ae.status = :status ORDER BY ae.createdAt DESC")
    List<AutopilotExecution> findByOrganizationAndStatus(UUID orgId, AutopilotExecution.Status status);

    @Query("SELECT COUNT(ae) FROM AutopilotExecution ae WHERE ae.autopilotConfig.id = :configId " +
           "AND ae.createdAt >= :since AND ae.status = 'COMPLETED'")
    long countCompletedSince(UUID configId, Instant since);

    @Query("SELECT ae FROM AutopilotExecution ae WHERE ae.organization.id = :orgId " +
           "AND ae.createdAt >= :since ORDER BY ae.createdAt DESC")
    List<AutopilotExecution> findRecentByOrganization(UUID orgId, Instant since);

    @Query("SELECT SUM(ae.tokensUsed) FROM AutopilotExecution ae WHERE ae.autopilotConfig.id = :configId " +
           "AND ae.createdAt >= :since")
    Long sumTokensUsedSince(UUID configId, Instant since);
}
