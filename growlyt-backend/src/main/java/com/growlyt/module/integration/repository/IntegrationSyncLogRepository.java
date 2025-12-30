package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.IntegrationSyncLog;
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
 * Repository for IntegrationSyncLog entity.
 */
@Repository
public interface IntegrationSyncLogRepository extends JpaRepository<IntegrationSyncLog, UUID> {

    /**
     * Find sync logs for an integration.
     */
    Page<IntegrationSyncLog> findByIntegration_IdOrderByStartedAtDesc(UUID integrationId, Pageable pageable);

    /**
     * Find recent sync logs for an integration.
     */
    List<IntegrationSyncLog> findTop10ByIntegration_IdOrderByStartedAtDesc(UUID integrationId);

    /**
     * Find the last sync log for an integration.
     */
    Optional<IntegrationSyncLog> findTopByIntegration_IdOrderByStartedAtDesc(UUID integrationId);

    /**
     * Find sync logs by status.
     */
    List<IntegrationSyncLog> findByStatus(String status);

    /**
     * Find sync logs by integration and status.
     */
    List<IntegrationSyncLog> findByIntegration_IdAndStatus(UUID integrationId, String status);

    /**
     * Find sync logs in a date range.
     */
    @Query("SELECT s FROM IntegrationSyncLog s WHERE s.integration.id = :integrationId " +
           "AND s.startedAt BETWEEN :start AND :end ORDER BY s.startedAt DESC")
    List<IntegrationSyncLog> findByIntegrationAndDateRange(
            @Param("integrationId") UUID integrationId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    /**
     * Count successful syncs for an integration.
     */
    @Query("SELECT COUNT(s) FROM IntegrationSyncLog s WHERE s.integration.id = :integrationId AND s.status = 'completed'")
    long countSuccessfulSyncs(@Param("integrationId") UUID integrationId);

    /**
     * Get total records synced for an integration.
     */
    @Query("SELECT COALESCE(SUM(s.recordsProcessed), 0) FROM IntegrationSyncLog s WHERE s.integration.id = :integrationId AND s.status = 'completed'")
    long getTotalRecordsSynced(@Param("integrationId") UUID integrationId);
}
