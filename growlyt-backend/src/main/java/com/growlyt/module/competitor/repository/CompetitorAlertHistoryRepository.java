package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.AlertType;
import com.growlyt.module.competitor.entity.CompetitorAlertHistory;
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
 * Repository for CompetitorAlertHistory entity operations.
 */
@Repository
public interface CompetitorAlertHistoryRepository extends JpaRepository<CompetitorAlertHistory, UUID> {

    /**
     * Find alerts by organization with pagination.
     */
    Page<CompetitorAlertHistory> findByOrganizationIdOrderByTriggeredAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find unread alerts.
     */
    List<CompetitorAlertHistory> findByOrganizationIdAndIsReadFalseOrderByTriggeredAtDesc(UUID organizationId);

    /**
     * Find alerts by competitor.
     */
    List<CompetitorAlertHistory> findByCompetitorIdOrderByTriggeredAtDesc(UUID competitorId);

    /**
     * Find alerts by type.
     */
    List<CompetitorAlertHistory> findByOrganizationIdAndAlertTypeOrderByTriggeredAtDesc(
        UUID organizationId, AlertType alertType
    );

    /**
     * Find recent alerts.
     */
    @Query("SELECT a FROM CompetitorAlertHistory a WHERE a.organization.id = :orgId " +
           "AND a.triggeredAt >= :since ORDER BY a.triggeredAt DESC")
    List<CompetitorAlertHistory> findRecentAlerts(
        @Param("orgId") UUID organizationId,
        @Param("since") Instant since
    );

    /**
     * Count unread alerts.
     */
    long countByOrganizationIdAndIsReadFalse(UUID organizationId);

    /**
     * Find similar alert (for deduplication).
     */
    @Query("SELECT a FROM CompetitorAlertHistory a WHERE a.organization.id = :orgId " +
           "AND a.competitor.id = :competitorId AND a.alertType = :alertType " +
           "AND a.triggeredAt >= :since ORDER BY a.triggeredAt DESC")
    List<CompetitorAlertHistory> findSimilarAlerts(
        @Param("orgId") UUID organizationId,
        @Param("competitorId") UUID competitorId,
        @Param("alertType") AlertType alertType,
        @Param("since") Instant since
    );

    /**
     * Mark alerts as read for organization.
     */
    @Query("UPDATE CompetitorAlertHistory a SET a.isRead = true, a.readAt = :now " +
           "WHERE a.organization.id = :orgId AND a.isRead = false")
    void markAllAsRead(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Delete old alerts.
     */
    @Query("DELETE FROM CompetitorAlertHistory a WHERE a.triggeredAt < :cutoff")
    void deleteOlderThan(@Param("cutoff") Instant cutoff);

    /**
     * Find by organization ID.
     */
    List<CompetitorAlertHistory> findByOrganizationId(UUID organizationId);
}
