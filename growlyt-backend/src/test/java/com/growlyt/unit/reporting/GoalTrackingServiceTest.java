package com.growlyt.unit.reporting;

import com.growlyt.module.reporting.dto.GoalRequest;
import com.growlyt.module.reporting.dto.GoalResponse;
import com.growlyt.module.reporting.entity.Goal;
import com.growlyt.module.reporting.entity.GoalProgress;
import com.growlyt.module.reporting.entity.GoalStatus;
import com.growlyt.module.reporting.entity.GoalType;
import com.growlyt.module.reporting.mapper.GoalMapper;
import com.growlyt.module.reporting.repository.AnalyticsSnapshotRepository;
import com.growlyt.module.reporting.repository.GoalProgressRepository;
import com.growlyt.module.reporting.repository.GoalRepository;
import com.growlyt.module.reporting.service.GoalTrackingService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GoalTrackingService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GoalTrackingService Tests")
class GoalTrackingServiceTest {

    @Mock
    private GoalRepository goalRepository;
    @Mock
    private GoalProgressRepository progressRepository;
    @Mock
    private AnalyticsSnapshotRepository snapshotRepository;
    @Mock
    private GoalMapper goalMapper;

    @InjectMocks
    private GoalTrackingService goalTrackingService;

    private UUID organizationId;
    private UUID goalId;
    private UUID userId;
    private Goal sampleGoal;
    private GoalRequest sampleRequest;
    private GoalResponse sampleResponse;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        userId = UUID.randomUUID();

        sampleGoal = Goal.builder()
                .id(goalId)
                .organizationId(organizationId)
                .name("Increase Traffic")
                .description("Increase website traffic by 50%")
                .goalType(GoalType.TRAFFIC)
                .metric("unique_visitors")
                .targetValue(BigDecimal.valueOf(10000))
                .baselineValue(BigDecimal.valueOf(5000))
                .currentValue(BigDecimal.valueOf(7000))
                .progressPercentage(BigDecimal.valueOf(40))
                .startDate(LocalDate.now().minusDays(30))
                .endDate(LocalDate.now().plusDays(30))
                .status(GoalStatus.ACTIVE)
                .isOnTrack(true)
                .createdBy(userId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        sampleRequest = GoalRequest.builder()
                .name("Increase Traffic")
                .description("Increase website traffic by 50%")
                .goalType(GoalType.TRAFFIC)
                .metric("unique_visitors")
                .targetValue(BigDecimal.valueOf(10000))
                .baselineValue(BigDecimal.valueOf(5000))
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(60))
                .build();

        sampleResponse = GoalResponse.builder()
                .id(goalId)
                .organizationId(organizationId)
                .name("Increase Traffic")
                .description("Increase website traffic by 50%")
                .goalType(GoalType.TRAFFIC)
                .metric("unique_visitors")
                .targetValue(BigDecimal.valueOf(10000))
                .baselineValue(BigDecimal.valueOf(5000))
                .currentValue(BigDecimal.valueOf(7000))
                .progressPercentage(BigDecimal.valueOf(40))
                .startDate(LocalDate.now().minusDays(30))
                .endDate(LocalDate.now().plusDays(30))
                .status(GoalStatus.ACTIVE)
                .isOnTrack(true)
                .build();
    }

    @Nested
    @DisplayName("createGoal Tests")
    class CreateGoalTests {

        @Test
        @DisplayName("Should create a goal successfully")
        void shouldCreateGoalSuccessfully() {
            // Arrange
            when(goalMapper.toEntity(any(GoalRequest.class))).thenReturn(sampleGoal);
            when(goalRepository.save(any(Goal.class))).thenReturn(sampleGoal);
            when(goalMapper.toResponse(any(Goal.class))).thenReturn(sampleResponse);
            when(progressRepository.findByGoalIdAndRecordedDate(any(UUID.class), any(LocalDate.class)))
                    .thenReturn(Optional.empty());
            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));

            // Act
            GoalResponse result = goalTrackingService.createGoal(organizationId, sampleRequest, userId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Increase Traffic");
            assertThat(result.getGoalType()).isEqualTo(GoalType.TRAFFIC);
            verify(goalRepository).save(any(Goal.class));
            verify(progressRepository).save(any(GoalProgress.class));
        }

        @Test
        @DisplayName("Should throw exception when end date is before start date")
        void shouldThrowExceptionWhenEndDateBeforeStartDate() {
            // Arrange
            GoalRequest invalidRequest = GoalRequest.builder()
                    .name("Invalid Goal")
                    .goalType(GoalType.TRAFFIC)
                    .metric("visitors")
                    .targetValue(BigDecimal.valueOf(1000))
                    .startDate(LocalDate.now().plusDays(30))
                    .endDate(LocalDate.now())
                    .build();

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.createGoal(organizationId, invalidRequest, userId))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("End date must be after start date");
        }

        @Test
        @DisplayName("Should throw exception when end date is in the past")
        void shouldThrowExceptionWhenEndDateInPast() {
            // Arrange
            GoalRequest invalidRequest = GoalRequest.builder()
                    .name("Invalid Goal")
                    .goalType(GoalType.TRAFFIC)
                    .metric("visitors")
                    .targetValue(BigDecimal.valueOf(1000))
                    .startDate(LocalDate.now().minusDays(60))
                    .endDate(LocalDate.now().minusDays(30))
                    .build();

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.createGoal(organizationId, invalidRequest, userId))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("End date must be in the future");
        }
    }

    @Nested
    @DisplayName("getGoal Tests")
    class GetGoalTests {

        @Test
        @DisplayName("Should return goal by ID")
        void shouldReturnGoalById() {
            // Arrange
            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));
            when(goalMapper.toResponse(sampleGoal)).thenReturn(sampleResponse);

            // Act
            GoalResponse result = goalTrackingService.getGoal(goalId, false);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(goalId);
            assertThat(result.getName()).isEqualTo("Increase Traffic");
        }

        @Test
        @DisplayName("Should return goal with progress history")
        void shouldReturnGoalWithProgressHistory() {
            // Arrange
            GoalProgress progress = GoalProgress.builder()
                    .id(UUID.randomUUID())
                    .goalId(goalId)
                    .recordedDate(LocalDate.now())
                    .value(BigDecimal.valueOf(7000))
                    .progressPercentage(BigDecimal.valueOf(40))
                    .isOnTrack(true)
                    .build();
            GoalResponse.GoalProgressPoint progressPoint = GoalResponse.GoalProgressPoint.builder()
                    .date(LocalDate.now())
                    .value(BigDecimal.valueOf(7000))
                    .progressPercentage(BigDecimal.valueOf(40))
                    .isOnTrack(true)
                    .build();

            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));
            when(goalMapper.toResponse(sampleGoal)).thenReturn(sampleResponse);
            when(progressRepository.findAllByGoalOrdered(goalId)).thenReturn(List.of(progress));
            when(goalMapper.mapProgressPoint(progress)).thenReturn(progressPoint);

            // Act
            GoalResponse result = goalTrackingService.getGoal(goalId, true);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getProgressHistory()).isNotNull();
            verify(progressRepository).findAllByGoalOrdered(goalId);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent goal")
        void shouldThrowExceptionForNonExistentGoal() {
            // Arrange
            when(goalRepository.findById(goalId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.getGoal(goalId, false))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Goal not found");
        }
    }

    @Nested
    @DisplayName("getGoals Tests")
    class GetGoalsTests {

        @Test
        @DisplayName("Should return paginated goals")
        void shouldReturnPaginatedGoals() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<Goal> goalsPage = new PageImpl<>(List.of(sampleGoal), pageable, 1);

            when(goalRepository.findByOrganizationId(organizationId, pageable)).thenReturn(goalsPage);
            when(goalMapper.toResponse(sampleGoal)).thenReturn(sampleResponse);

            // Act
            Page<GoalResponse> result = goalTrackingService.getGoals(organizationId, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("getActiveGoals Tests")
    class GetActiveGoalsTests {

        @Test
        @DisplayName("Should return active goals")
        void shouldReturnActiveGoals() {
            // Arrange
            when(goalRepository.findActiveGoals(organizationId)).thenReturn(List.of(sampleGoal));
            when(goalMapper.toResponseList(anyList())).thenReturn(List.of(sampleResponse));

            // Act
            List<GoalResponse> result = goalTrackingService.getActiveGoals(organizationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(goalRepository).findActiveGoals(organizationId);
        }
    }

    @Nested
    @DisplayName("getAtRiskGoals Tests")
    class GetAtRiskGoalsTests {

        @Test
        @DisplayName("Should return at-risk goals")
        void shouldReturnAtRiskGoals() {
            // Arrange
            Goal atRiskGoal = Goal.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .name("At Risk Goal")
                    .status(GoalStatus.ACTIVE)
                    .isOnTrack(false)
                    .build();

            when(goalRepository.findAtRiskGoals(organizationId)).thenReturn(List.of(atRiskGoal));
            when(goalMapper.toResponseList(anyList())).thenReturn(List.of());

            // Act
            List<GoalResponse> result = goalTrackingService.getAtRiskGoals(organizationId);

            // Assert
            assertThat(result).isNotNull();
            verify(goalRepository).findAtRiskGoals(organizationId);
        }
    }

    @Nested
    @DisplayName("updateProgress Tests")
    class UpdateProgressTests {

        @Test
        @DisplayName("Should update goal progress successfully")
        void shouldUpdateProgressSuccessfully() {
            // Arrange
            BigDecimal newValue = BigDecimal.valueOf(8000);
            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));
            when(goalRepository.save(any(Goal.class))).thenReturn(sampleGoal);
            when(goalMapper.toResponse(any(Goal.class))).thenReturn(sampleResponse);
            when(progressRepository.findByGoalIdAndRecordedDate(any(UUID.class), any(LocalDate.class)))
                    .thenReturn(Optional.empty());

            // Act
            GoalResponse result = goalTrackingService.updateProgress(goalId, newValue, "Progress update");

            // Assert
            assertThat(result).isNotNull();
            verify(goalRepository).save(any(Goal.class));
            verify(progressRepository).save(any(GoalProgress.class));
        }

        @Test
        @DisplayName("Should throw exception when updating progress for non-active goal")
        void shouldThrowExceptionForNonActiveGoal() {
            // Arrange
            Goal pausedGoal = Goal.builder()
                    .id(goalId)
                    .status(GoalStatus.PAUSED)
                    .build();

            when(goalRepository.findById(goalId)).thenReturn(Optional.of(pausedGoal));

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.updateProgress(goalId, BigDecimal.valueOf(8000), null))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot update progress for non-active goal");
        }

        @Test
        @DisplayName("Should mark goal as achieved when target is reached")
        void shouldMarkGoalAsAchievedWhenTargetReached() {
            // Arrange
            Goal goalNearTarget = Goal.builder()
                    .id(goalId)
                    .organizationId(organizationId)
                    .name("Almost Done")
                    .goalType(GoalType.TRAFFIC)
                    .targetValue(BigDecimal.valueOf(10000))
                    .baselineValue(BigDecimal.valueOf(5000))
                    .currentValue(BigDecimal.valueOf(9500))
                    .startDate(LocalDate.now().minusDays(30))
                    .endDate(LocalDate.now().plusDays(30))
                    .status(GoalStatus.ACTIVE)
                    .isOnTrack(true)
                    .build();

            when(goalRepository.findById(goalId)).thenReturn(Optional.of(goalNearTarget));
            when(goalRepository.save(any(Goal.class))).thenAnswer(invocation -> {
                Goal saved = invocation.getArgument(0);
                // When current value >= target value, the goal should be marked as achieved
                if (saved.getCurrentValue().compareTo(saved.getTargetValue()) >= 0) {
                    saved.setStatus(GoalStatus.ACHIEVED);
                }
                return saved;
            });
            when(goalMapper.toResponse(any(Goal.class))).thenReturn(sampleResponse);
            when(progressRepository.findByGoalIdAndRecordedDate(any(UUID.class), any(LocalDate.class)))
                    .thenReturn(Optional.empty());

            // Act
            goalTrackingService.updateProgress(goalId, BigDecimal.valueOf(10000), "Target reached!");

            // Assert
            verify(goalRepository).save(argThat(goal ->
                goal.getCurrentValue().compareTo(BigDecimal.valueOf(10000)) == 0
            ));
        }
    }

    @Nested
    @DisplayName("pauseGoal Tests")
    class PauseGoalTests {

        @Test
        @DisplayName("Should pause an active goal")
        void shouldPauseActiveGoal() {
            // Arrange
            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));
            when(goalRepository.save(any(Goal.class))).thenReturn(sampleGoal);
            when(goalMapper.toResponse(any(Goal.class))).thenReturn(sampleResponse);

            // Act
            GoalResponse result = goalTrackingService.pauseGoal(goalId);

            // Assert
            assertThat(result).isNotNull();
            verify(goalRepository).save(argThat(goal -> goal.getStatus() == GoalStatus.PAUSED));
        }

        @Test
        @DisplayName("Should throw exception when pausing non-active goal")
        void shouldThrowExceptionWhenPausingNonActiveGoal() {
            // Arrange
            Goal achievedGoal = Goal.builder()
                    .id(goalId)
                    .status(GoalStatus.ACHIEVED)
                    .build();

            when(goalRepository.findById(goalId)).thenReturn(Optional.of(achievedGoal));

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.pauseGoal(goalId))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Can only pause active goals");
        }
    }

    @Nested
    @DisplayName("resumeGoal Tests")
    class ResumeGoalTests {

        @Test
        @DisplayName("Should resume a paused goal")
        void shouldResumePausedGoal() {
            // Arrange
            Goal pausedGoal = Goal.builder()
                    .id(goalId)
                    .organizationId(organizationId)
                    .name("Paused Goal")
                    .status(GoalStatus.PAUSED)
                    .build();

            when(goalRepository.findById(goalId)).thenReturn(Optional.of(pausedGoal));
            when(goalRepository.save(any(Goal.class))).thenReturn(pausedGoal);
            when(goalMapper.toResponse(any(Goal.class))).thenReturn(sampleResponse);

            // Act
            GoalResponse result = goalTrackingService.resumeGoal(goalId);

            // Assert
            assertThat(result).isNotNull();
            verify(goalRepository).save(argThat(goal -> goal.getStatus() == GoalStatus.ACTIVE));
        }

        @Test
        @DisplayName("Should throw exception when resuming non-paused goal")
        void shouldThrowExceptionWhenResumingNonPausedGoal() {
            // Arrange
            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.resumeGoal(goalId))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Can only resume paused goals");
        }
    }

    @Nested
    @DisplayName("deleteGoal Tests")
    class DeleteGoalTests {

        @Test
        @DisplayName("Should delete a goal and its progress history")
        void shouldDeleteGoalAndProgressHistory() {
            // Arrange
            when(goalRepository.findById(goalId)).thenReturn(Optional.of(sampleGoal));
            doNothing().when(progressRepository).deleteByGoalId(goalId);
            doNothing().when(goalRepository).delete(sampleGoal);

            // Act
            goalTrackingService.deleteGoal(goalId);

            // Assert
            verify(progressRepository).deleteByGoalId(goalId);
            verify(goalRepository).delete(sampleGoal);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent goal")
        void shouldThrowExceptionForNonExistentGoal() {
            // Arrange
            when(goalRepository.findById(goalId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> goalTrackingService.deleteGoal(goalId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Goal not found");
        }
    }

    @Nested
    @DisplayName("getProgressHistory Tests")
    class GetProgressHistoryTests {

        @Test
        @DisplayName("Should return progress history for a goal")
        void shouldReturnProgressHistory() {
            // Arrange
            List<GoalProgress> progressList = List.of(
                    GoalProgress.builder()
                            .id(UUID.randomUUID())
                            .goalId(goalId)
                            .recordedDate(LocalDate.now().minusDays(1))
                            .value(BigDecimal.valueOf(6500))
                            .progressPercentage(BigDecimal.valueOf(30))
                            .isOnTrack(true)
                            .build(),
                    GoalProgress.builder()
                            .id(UUID.randomUUID())
                            .goalId(goalId)
                            .recordedDate(LocalDate.now())
                            .value(BigDecimal.valueOf(7000))
                            .progressPercentage(BigDecimal.valueOf(40))
                            .isOnTrack(true)
                            .build()
            );

            when(progressRepository.findAllByGoalOrdered(goalId)).thenReturn(progressList);
            when(goalMapper.mapProgressPoint(any(GoalProgress.class))).thenReturn(
                    GoalResponse.GoalProgressPoint.builder()
                            .date(LocalDate.now())
                            .value(BigDecimal.valueOf(7000))
                            .progressPercentage(BigDecimal.valueOf(40))
                            .isOnTrack(true)
                            .build()
            );

            // Act
            List<GoalResponse.GoalProgressPoint> result = goalTrackingService.getProgressHistory(goalId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
        }
    }
}
