package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Create nurture step request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create nurture step request")
public class CreateNurtureStepRequest {

    @NotNull(message = "Step type is required")
    @Schema(description = "Step type", required = true)
    private StepType stepType;

    @Schema(description = "Step name")
    private String name;

    @Schema(description = "Position to insert step (null for end)")
    private Integer position;

    @Schema(description = "Delay in days")
    private Integer delayDays;

    @Schema(description = "Delay in hours")
    private Integer delayHours;

    // Email step fields
    @Schema(description = "Email template ID")
    private UUID emailTemplateId;

    @Schema(description = "Email subject (overrides template)")
    private String emailSubject;

    @Schema(description = "Email preview text")
    private String emailPreviewText;

    @Schema(description = "Email content (overrides template)")
    private String emailContent;

    // Condition step fields
    @Schema(description = "Condition type")
    private ConditionType conditionType;

    @Schema(description = "Condition configuration")
    private Map<String, Object> conditionConfig;

    @Schema(description = "Step to go to if condition is true")
    private Integer trueNextStep;

    @Schema(description = "Step to go to if condition is false")
    private Integer falseNextStep;

    // Action step fields
    @Schema(description = "Action type")
    private ActionType actionType;

    @Schema(description = "Action configuration")
    private Map<String, Object> actionConfig;
}
