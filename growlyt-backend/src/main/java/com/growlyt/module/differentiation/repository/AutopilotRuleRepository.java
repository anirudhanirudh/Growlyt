package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AutopilotRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for AutopilotRule entity.
 */
@Repository
public interface AutopilotRuleRepository extends JpaRepository<AutopilotRule, UUID> {

    List<AutopilotRule> findByAutopilotConfig_IdOrderByPriorityAsc(UUID autopilotConfigId);

    List<AutopilotRule> findByAutopilotConfig_IdAndIsEnabledTrueOrderByPriorityAsc(UUID autopilotConfigId);

    @Query("SELECT ar FROM AutopilotRule ar WHERE ar.autopilotConfig.id = :configId " +
           "AND ar.isEnabled = true AND ar.conditionType = :conditionType ORDER BY ar.priority ASC")
    List<AutopilotRule> findByConfigAndConditionType(UUID configId, AutopilotRule.ConditionType conditionType);

    long countByAutopilotConfig_Id(UUID autopilotConfigId);
}
