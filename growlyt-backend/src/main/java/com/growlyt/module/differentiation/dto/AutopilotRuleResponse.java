package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for autopilot rule.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutopilotRuleResponse {

    private UUID id;
    private UUID autopilotConfigId;
    private String name;
    private String description;
    private String conditionType;
    private Map<String, Object> conditionConfig;
    private String actionType;
    private Map<String, Object> actionConfig;
    private Integer priority;
    private Boolean isEnabled;
    private Integer timesTriggered;
    private Instant lastTriggeredAt;
    private Instant createdAt;
}
