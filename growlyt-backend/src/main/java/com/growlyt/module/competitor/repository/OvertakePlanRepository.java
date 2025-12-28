package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.OvertakePlan;
import com.growlyt.module.competitor.entity.OvertakePlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for OvertakePlan entity operations.
 */
@Repository
public interface OvertakePlanRepository extends JpaRepository<OvertakePlan, UUID> {

    /**
     * Find plans by organization.
     */
    List<OvertakePlan> findByOrganizationId(UUID organizationId);

    /**
     * Find active plans by organization.
     */
    List<OvertakePlan> findByOrganizationIdAndStatus(UUID organizationId, OvertakePlanStatus status);

    /**
     * Find plans by competitor.
     */
    List<OvertakePlan> findByCompetitorIdOrderByGeneratedAtDesc(UUID competitorId);

    /**
     * Find active plan for a competitor.
     */
    Optional<OvertakePlan> findByCompetitorIdAndStatus(UUID competitorId, OvertakePlanStatus status);

    /**
     * Find plan by ID and organization.
     */
    Optional<OvertakePlan> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find latest plan for competitor.
     */
    Optional<OvertakePlan> findFirstByCompetitorIdOrderByGeneratedAtDesc(UUID competitorId);

    /**
     * Count active plans.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, OvertakePlanStatus status);

    /**
     * Find plans needing progress update.
     */
    @Query(value = "SELECT * FROM overtake_plans WHERE status = 'ACTIVE' " +
           "AND (last_progress_update IS NULL OR last_progress_update < :threshold)", nativeQuery = true)
    List<OvertakePlan> findPlansNeedingUpdate(@Param("threshold") java.time.Instant threshold);

    /**
     * Find overdue plans (past target date but not completed).
     */
    @Query(value = "SELECT * FROM overtake_plans WHERE status = 'ACTIVE' " +
           "AND target_date < :today AND progress_percentage < 100", nativeQuery = true)
    List<OvertakePlan> findOverduePlans(@Param("today") java.time.LocalDate today);
}
