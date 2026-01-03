package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for creating an autopilot rule.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAutopilotRuleRequest {

    @NotBlank(message = "Rule name is required")
    private String name;

    private String description;

    @NotBlank(message = "Condition type is required")
    private String conditionType;

    @NotNull(message = "Condition config is required")
    private Map<String, Object> conditionConfig;

    @NotBlank(message = "Action type is required")
    private String actionType;

    @NotNull(message = "Action config is required")
    private Map<String, Object> actionConfig;

    private Integer priority;

    private Boolean isEnabled;
}
