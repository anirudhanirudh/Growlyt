package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.GoalProgress;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GoalProgressRepository extends JpaRepository<GoalProgress, UUID> {

    Optional<GoalProgress> findByGoalIdAndRecordedDate(UUID goalId, LocalDate recordedDate);

    @Query("SELECT p FROM GoalProgress p WHERE p.goalId = :goalId ORDER BY p.recordedDate DESC")
    List<GoalProgress> findRecentByGoal(@Param("goalId") UUID goalId, Pageable pageable);

    @Query("SELECT p FROM GoalProgress p WHERE p.goalId = :goalId AND p.recordedDate BETWEEN :startDate AND :endDate ORDER BY p.recordedDate ASC")
    List<GoalProgress> findByGoalAndDateRange(
            @Param("goalId") UUID goalId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT p FROM GoalProgress p WHERE p.goalId = :goalId ORDER BY p.recordedDate ASC")
    List<GoalProgress> findAllByGoalOrdered(@Param("goalId") UUID goalId);

    void deleteByGoalId(UUID goalId);
}
