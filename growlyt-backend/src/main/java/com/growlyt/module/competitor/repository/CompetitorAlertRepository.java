package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.AlertType;
import com.growlyt.module.competitor.entity.CompetitorAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CompetitorAlert entity operations.
 */
@Repository
public interface CompetitorAlertRepository extends JpaRepository<CompetitorAlert, UUID> {

    /**
     * Find alerts by organization.
     */
    List<CompetitorAlert> findByOrganizationId(UUID organizationId);

    /**
     * Find enabled alerts by organization.
     */
    List<CompetitorAlert> findByOrganizationIdAndIsEnabledTrue(UUID organizationId);

    /**
     * Find alerts by organization and type.
     */
    List<CompetitorAlert> findByOrganizationIdAndAlertType(UUID organizationId, AlertType alertType);

    /**
     * Find alerts for a specific competitor or global.
     */
    @Query("SELECT a FROM CompetitorAlert a WHERE a.organization.id = :orgId " +
           "AND (a.competitor IS NULL OR a.competitor.id = :competitorId) " +
           "AND a.isEnabled = true")
    List<CompetitorAlert> findActiveAlertsForCompetitor(
        @Param("orgId") UUID organizationId,
        @Param("competitorId") UUID competitorId
    );

    /**
     * Find global alerts (applies to all competitors).
     */
    @Query("SELECT a FROM CompetitorAlert a WHERE a.organization.id = :orgId " +
           "AND a.competitor IS NULL AND a.isEnabled = true")
    List<CompetitorAlert> findGlobalAlerts(@Param("orgId") UUID organizationId);

    /**
     * Find alert by organization and type.
     */
    Optional<CompetitorAlert> findByOrganizationIdAndCompetitorIdAndAlertType(
        UUID organizationId, UUID competitorId, AlertType alertType
    );

    /**
     * Find alert config by organization and ID.
     */
    Optional<CompetitorAlert> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Delete alerts for a competitor.
     */
    void deleteByCompetitorId(UUID competitorId);
}
