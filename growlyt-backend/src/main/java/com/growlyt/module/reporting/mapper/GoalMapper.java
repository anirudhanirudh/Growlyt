package com.growlyt.module.reporting.mapper;

import com.growlyt.module.reporting.dto.GoalRequest;
import com.growlyt.module.reporting.dto.GoalResponse;
import com.growlyt.module.reporting.entity.Goal;
import com.growlyt.module.reporting.entity.GoalProgress;
import org.mapstruct.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GoalMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentValue", ignore = true)
    @Mapping(target = "progressPercentage", ignore = true)
    @Mapping(target = "isOnTrack", ignore = true)
    @Mapping(target = "projectedCompletionDate", ignore = true)
    @Mapping(target = "achievedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Goal toEntity(GoalRequest request);

    @Mapping(target = "daysRemaining", expression = "java(calculateDaysRemaining(goal))")
    @Mapping(target = "requiredDailyProgress", expression = "java(calculateRequiredDailyProgress(goal))")
    @Mapping(target = "progressHistory", ignore = true)
    GoalResponse toResponse(Goal goal);

    List<GoalResponse> toResponseList(List<Goal> goals);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentValue", ignore = true)
    @Mapping(target = "progressPercentage", ignore = true)
    @Mapping(target = "isOnTrack", ignore = true)
    @Mapping(target = "projectedCompletionDate", ignore = true)
    @Mapping(target = "achievedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateEntity(@MappingTarget Goal goal, GoalRequest request);

    default Integer calculateDaysRemaining(Goal goal) {
        if (goal.getEndDate() == null) {
            return null;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), goal.getEndDate());
        return (int) Math.max(0, days);
    }

    default java.math.BigDecimal calculateRequiredDailyProgress(Goal goal) {
        if (goal.getTargetValue() == null || goal.getCurrentValue() == null || goal.getEndDate() == null) {
            return null;
        }
        Integer daysRemaining = calculateDaysRemaining(goal);
        if (daysRemaining == null || daysRemaining <= 0) {
            return null;
        }
        java.math.BigDecimal remaining = goal.getTargetValue().subtract(goal.getCurrentValue());
        if (remaining.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return java.math.BigDecimal.ZERO;
        }
        return remaining.divide(java.math.BigDecimal.valueOf(daysRemaining), 2, java.math.RoundingMode.HALF_UP);
    }

    GoalResponse.GoalProgressPoint toProgressPoint(GoalProgress progress);

    default GoalResponse.GoalProgressPoint mapProgressPoint(GoalProgress progress) {
        return GoalResponse.GoalProgressPoint.builder()
                .date(progress.getRecordedDate())
                .value(progress.getValue())
                .progressPercentage(progress.getProgressPercentage())
                .wasOnTrack(progress.getIsOnTrack())
                .build();
    }
}
