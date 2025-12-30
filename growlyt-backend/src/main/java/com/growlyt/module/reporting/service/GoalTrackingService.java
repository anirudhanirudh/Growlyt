package com.growlyt.module.reporting.service;

import com.growlyt.module.reporting.dto.GoalRequest;
import com.growlyt.module.reporting.dto.GoalResponse;
import com.growlyt.module.reporting.entity.*;
import com.growlyt.module.reporting.mapper.GoalMapper;
import com.growlyt.module.reporting.repository.AnalyticsSnapshotRepository;
import com.growlyt.module.reporting.repository.GoalProgressRepository;
import com.growlyt.module.reporting.repository.GoalRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing business goals and tracking progress.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoalTrackingService {

    private final GoalRepository goalRepository;
    private final GoalProgressRepository progressRepository;
    private final AnalyticsSnapshotRepository snapshotRepository;
    private final GoalMapper goalMapper;

    /**
     * Create a new goal.
     */
    @Transactional
    public GoalResponse createGoal(UUID organizationId, GoalRequest request, UUID userId) {
        validateGoalDates(request.getStartDate(), request.getEndDate());

        Goal goal = goalMapper.toEntity(request);
        goal.setOrganizationId(organizationId);
        goal.setCreatedBy(userId);
        goal.setStatus(GoalStatus.ACTIVE);
        goal.setCurrentValue(request.getBaselineValue() != null ? request.getBaselineValue() : BigDecimal.ZERO);
        goal.setIsOnTrack(true);

        // Calculate initial progress
        goal.calculateProgress();

        Goal saved = goalRepository.save(goal);

        // Record initial progress
        recordProgress(saved.getId(), saved.getCurrentValue(), "Goal created");

        log.info("Created goal {} for organization {}", saved.getId(), organizationId);
        return goalMapper.toResponse(saved);
    }

    /**
     * Get a goal by ID.
     */
    @Transactional(readOnly = true)
    public GoalResponse getGoal(UUID goalId, boolean includeHistory) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + goalId));

        GoalResponse response = goalMapper.toResponse(goal);

        if (includeHistory) {
            List<GoalProgress> history = progressRepository.findAllByGoalOrdered(goalId);
            response.setProgressHistory(history.stream()
                    .map(goalMapper::mapProgressPoint)
                    .collect(Collectors.toList()));
        }

        return response;
    }

    /**
     * Get all goals for an organization.
     */
    @Transactional(readOnly = true)
    public Page<GoalResponse> getGoals(UUID organizationId, Pageable pageable) {
        Page<Goal> goals = goalRepository.findByOrganizationId(organizationId, pageable);
        return goals.map(goalMapper::toResponse);
    }

    /**
     * Get goals by status.
     */
    @Transactional(readOnly = true)
    public Page<GoalResponse> getGoalsByStatus(UUID organizationId, List<GoalStatus> statuses, Pageable pageable) {
        Page<Goal> goals = goalRepository.findByOrganizationIdAndStatusIn(organizationId, statuses, pageable);
        return goals.map(goalMapper::toResponse);
    }

    /**
     * Get active goals for an organization.
     */
    @Transactional(readOnly = true)
    public List<GoalResponse> getActiveGoals(UUID organizationId) {
        List<Goal> goals = goalRepository.findActiveGoals(organizationId);
        return goalMapper.toResponseList(goals);
    }

    /**
     * Get at-risk goals for an organization.
     */
    @Transactional(readOnly = true)
    public List<GoalResponse> getAtRiskGoals(UUID organizationId) {
        List<Goal> goals = goalRepository.findAtRiskGoals(organizationId);
        return goalMapper.toResponseList(goals);
    }

    /**
     * Update a goal.
     */
    @Transactional
    public GoalResponse updateGoal(UUID goalId, GoalRequest request) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + goalId));

        if (request.getStartDate() != null && request.getEndDate() != null) {
            validateGoalDates(request.getStartDate(), request.getEndDate());
        }

        goalMapper.updateEntity(goal, request);
        goal.calculateProgress();
        updateOnTrackStatus(goal);

        Goal saved = goalRepository.save(goal);
        log.info("Updated goal {}", goalId);

        return goalMapper.toResponse(saved);
    }

    /**
     * Update goal progress with a new value.
     */
    @Transactional
    public GoalResponse updateProgress(UUID goalId, BigDecimal newValue, String notes) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + goalId));

        if (goal.getStatus() != GoalStatus.ACTIVE) {
            throw new IllegalStateException("Cannot update progress for non-active goal");
        }

        goal.setCurrentValue(newValue);
        goal.calculateProgress();
        updateOnTrackStatus(goal);

        // Check if goal is achieved
        if (goal.isAchieved()) {
            goal.setStatus(GoalStatus.ACHIEVED);
            goal.setAchievedAt(Instant.now());
            log.info("Goal {} achieved!", goalId);
        }

        Goal saved = goalRepository.save(goal);

        // Record progress
        recordProgress(goalId, newValue, notes);

        return goalMapper.toResponse(saved);
    }

    /**
     * Pause a goal.
     */
    @Transactional
    public GoalResponse pauseGoal(UUID goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + goalId));

        if (goal.getStatus() != GoalStatus.ACTIVE) {
            throw new IllegalStateException("Can only pause active goals");
        }

        goal.setStatus(GoalStatus.PAUSED);
        Goal saved = goalRepository.save(goal);

        log.info("Paused goal {}", goalId);
        return goalMapper.toResponse(saved);
    }

    /**
     * Resume a paused goal.
     */
    @Transactional
    public GoalResponse resumeGoal(UUID goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + goalId));

        if (goal.getStatus() != GoalStatus.PAUSED) {
            throw new IllegalStateException("Can only resume paused goals");
        }

        goal.setStatus(GoalStatus.ACTIVE);
        Goal saved = goalRepository.save(goal);

        log.info("Resumed goal {}", goalId);
        return goalMapper.toResponse(saved);
    }

    /**
     * Delete a goal.
     */
    @Transactional
    public void deleteGoal(UUID goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + goalId));

        // Delete progress history first
        progressRepository.deleteByGoalId(goalId);
        goalRepository.delete(goal);

        log.info("Deleted goal {}", goalId);
    }

    /**
     * Get progress history for a goal.
     */
    @Transactional(readOnly = true)
    public List<GoalResponse.GoalProgressPoint> getProgressHistory(UUID goalId) {
        List<GoalProgress> history = progressRepository.findAllByGoalOrdered(goalId);
        return history.stream()
                .map(goalMapper::mapProgressPoint)
                .collect(Collectors.toList());
    }

    /**
     * Scheduled job to update goal progress from metrics (runs daily at 3 AM).
     */
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void updateGoalProgressFromMetrics() {
        log.info("Starting scheduled goal progress update");

        LocalDate today = LocalDate.now();
        List<Goal> activeGoals = goalRepository.findByOrganizationIdAndStatus(null, GoalStatus.ACTIVE);

        // This is a simplified implementation
        // In production, this would query actual metrics based on goal type
        for (Goal goal : activeGoals) {
            try {
                BigDecimal newValue = fetchMetricValue(goal);
                if (newValue != null) {
                    goal.setCurrentValue(newValue);
                    goal.calculateProgress();
                    updateOnTrackStatus(goal);

                    if (goal.isAchieved()) {
                        goal.setStatus(GoalStatus.ACHIEVED);
                        goal.setAchievedAt(Instant.now());
                    }

                    goalRepository.save(goal);
                    recordProgress(goal.getId(), newValue, "Auto-updated from metrics");
                }
            } catch (Exception e) {
                log.error("Failed to update progress for goal {}: {}", goal.getId(), e.getMessage());
            }
        }

        // Mark expired goals as missed
        int expiredCount = goalRepository.markExpiredGoalsAsMissed(today);
        if (expiredCount > 0) {
            log.info("Marked {} expired goals as missed", expiredCount);
        }

        log.info("Completed scheduled goal progress update");
    }

    /**
     * Fetch current metric value for a goal based on its type.
     */
    private BigDecimal fetchMetricValue(Goal goal) {
        UUID orgId = goal.getOrganizationId();
        LocalDate today = LocalDate.now();

        // Get latest snapshot
        Optional<AnalyticsSnapshot> latestOpt = snapshotRepository.findByOrganizationIdAndSnapshotDate(
                orgId, today.minusDays(1));

        if (latestOpt.isEmpty()) {
            return null;
        }

        AnalyticsSnapshot latest = latestOpt.get();

        // Map goal metric to snapshot field
        switch (goal.getGoalType()) {
            case TRAFFIC:
                if ("unique_visitors".equals(goal.getMetric())) {
                    return BigDecimal.valueOf(latest.getUniqueVisitors() != null ? latest.getUniqueVisitors() : 0);
                } else if ("page_views".equals(goal.getMetric())) {
                    return BigDecimal.valueOf(latest.getPageViews() != null ? latest.getPageViews() : 0);
                }
                return BigDecimal.valueOf(latest.getTotalVisitors() != null ? latest.getTotalVisitors() : 0);

            case KEYWORDS:
                if ("top_3".equals(goal.getMetric())) {
                    return BigDecimal.valueOf(latest.getTop3Keywords() != null ? latest.getTop3Keywords() : 0);
                } else if ("top_10".equals(goal.getMetric())) {
                    return BigDecimal.valueOf(latest.getTop10Keywords() != null ? latest.getTop10Keywords() : 0);
                }
                return BigDecimal.valueOf(latest.getTotalKeywords() != null ? latest.getTotalKeywords() : 0);

            case LEADS:
                if ("conversion_rate".equals(goal.getMetric())) {
                    return latest.getLeadConversionRate() != null ? latest.getLeadConversionRate() : BigDecimal.ZERO;
                }
                return BigDecimal.valueOf(latest.getTotalLeads() != null ? latest.getTotalLeads() : 0);

            case CONTENT:
                return BigDecimal.valueOf(latest.getTotalArticles() != null ? latest.getTotalArticles() : 0);

            case ENGAGEMENT:
                return BigDecimal.valueOf(latest.getSocialEngagements() != null ? latest.getSocialEngagements() : 0);

            default:
                return null;
        }
    }

    /**
     * Record a progress point for a goal.
     */
    private void recordProgress(UUID goalId, BigDecimal value, String notes) {
        LocalDate today = LocalDate.now();

        // Check if we already have a record for today
        Optional<GoalProgress> existing = progressRepository.findByGoalIdAndRecordedDate(goalId, today);

        if (existing.isPresent()) {
            GoalProgress progress = existing.get();
            progress.setValue(value);
            progress.setNotes(notes);
            progressRepository.save(progress);
        } else {
            Goal goal = goalRepository.findById(goalId).orElse(null);
            if (goal != null) {
                GoalProgress progress = GoalProgress.builder()
                        .goalId(goalId)
                        .recordedDate(today)
                        .value(value)
                        .progressPercentage(goal.getProgressPercentage())
                        .isOnTrack(goal.getIsOnTrack())
                        .notes(notes)
                        .build();
                progressRepository.save(progress);
            }
        }
    }

    /**
     * Update the on-track status of a goal.
     */
    private void updateOnTrackStatus(Goal goal) {
        if (goal.getStatus() != GoalStatus.ACTIVE) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate startDate = goal.getStartDate();
        LocalDate endDate = goal.getEndDate();

        if (today.isBefore(startDate)) {
            goal.setIsOnTrack(true);
            return;
        }

        if (today.isAfter(endDate)) {
            goal.setIsOnTrack(goal.isAchieved());
            return;
        }

        // Calculate expected progress
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate);
        long elapsedDays = ChronoUnit.DAYS.between(startDate, today);

        if (totalDays <= 0) {
            goal.setIsOnTrack(true);
            return;
        }

        BigDecimal totalGrowth = goal.getTargetValue().subtract(goal.getBaselineValue());
        BigDecimal expectedProgress = BigDecimal.valueOf(elapsedDays)
                .divide(BigDecimal.valueOf(totalDays), 4, RoundingMode.HALF_UP)
                .multiply(totalGrowth)
                .add(goal.getBaselineValue());

        BigDecimal actualProgress = goal.getCurrentValue();

        // On track if actual is at least 80% of expected
        BigDecimal threshold = expectedProgress.multiply(BigDecimal.valueOf(0.8));
        goal.setIsOnTrack(actualProgress.compareTo(threshold) >= 0);

        // Calculate projected completion date
        if (actualProgress.compareTo(goal.getBaselineValue()) > 0 && elapsedDays > 0) {
            BigDecimal dailyProgress = actualProgress.subtract(goal.getBaselineValue())
                    .divide(BigDecimal.valueOf(elapsedDays), 4, RoundingMode.HALF_UP);

            if (dailyProgress.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal remainingProgress = goal.getTargetValue().subtract(actualProgress);
                long daysToComplete = remainingProgress.divide(dailyProgress, 0, RoundingMode.CEILING).longValue();
                goal.setProjectedCompletionDate(today.plusDays(daysToComplete));
            }
        }
    }

    /**
     * Validate goal date range.
     */
    private void validateGoalDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        if (endDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("End date must be in the future");
        }
    }
}
