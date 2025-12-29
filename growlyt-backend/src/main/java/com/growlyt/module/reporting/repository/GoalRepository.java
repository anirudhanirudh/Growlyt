package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.Goal;
import com.growlyt.module.reporting.entity.GoalStatus;
import com.growlyt.module.reporting.entity.GoalType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface GoalRepository extends JpaRepository<Goal, UUID> {

    Page<Goal> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<Goal> findByOrganizationIdAndStatus(UUID organizationId, GoalStatus status);

    List<Goal> findByOrganizationIdAndGoalType(UUID organizationId, GoalType goalType);

    Page<Goal> findByOrganizationIdAndStatusIn(UUID organizationId, List<GoalStatus> statuses, Pageable pageable);

    @Query("SELECT g FROM Goal g WHERE g.organizationId = :orgId AND g.status = 'ACTIVE' ORDER BY g.endDate ASC")
    List<Goal> findActiveGoals(@Param("orgId") UUID organizationId);

    @Query("SELECT g FROM Goal g WHERE g.status = 'ACTIVE' AND g.endDate <= :date")
    List<Goal> findExpiredActiveGoals(@Param("date") LocalDate date);

    @Query("SELECT g FROM Goal g WHERE g.organizationId = :orgId AND g.status = 'ACTIVE' AND g.isOnTrack = false")
    List<Goal> findAtRiskGoals(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(g) FROM Goal g WHERE g.organizationId = :orgId AND g.status = 'ACTIVE'")
    long countActiveGoals(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(g) FROM Goal g WHERE g.organizationId = :orgId AND g.status = 'ACTIVE' AND g.isOnTrack = true")
    long countOnTrackGoals(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(g) FROM Goal g WHERE g.organizationId = :orgId AND g.status = 'ACHIEVED'")
    long countAchievedGoals(@Param("orgId") UUID organizationId);

    @Modifying
    @Query("UPDATE Goal g SET g.status = 'MISSED' WHERE g.status = 'ACTIVE' AND g.endDate < :date")
    int markExpiredGoalsAsMissed(@Param("date") LocalDate date);
}
