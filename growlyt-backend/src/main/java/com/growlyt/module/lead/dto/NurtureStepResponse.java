package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Nurture step response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Nurture step response")
public class NurtureStepResponse {

    @Schema(description = "Step ID")
    private UUID id;

    @Schema(description = "Sequence ID")
    private UUID sequenceId;

    @Schema(description = "Step number")
    private Integer stepNumber;

    @Schema(description = "Step type")
    private StepType stepType;

    @Schema(description = "Step name")
    private String name;

    @Schema(description = "Delay in days")
    private Integer delayDays;

    @Schema(description = "Delay in hours")
    private Integer delayHours;

    @Schema(description = "Total delay in hours")
    private Integer totalDelayHours;

    // Email step fields
    @Schema(description = "Email template ID")
    private UUID emailTemplateId;

    @Schema(description = "Email subject")
    private String emailSubject;

    @Schema(description = "Email preview text")
    private String emailPreviewText;

    @Schema(description = "Email content")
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

    @Schema(description = "Is step active")
    private Boolean isActive;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    /**
     * Create from entity.
     */
    public static NurtureStepResponse from(NurtureStep step) {
        return NurtureStepResponse.builder()
                .id(step.getId())
                .sequenceId(step.getSequenceId())
                .stepNumber(step.getStepNumber())
                .stepType(step.getStepType())
                .name(step.getName())
                .delayDays(step.getDelayDays())
                .delayHours(step.getDelayHours())
                .totalDelayHours(step.getTotalDelayHours())
                .emailTemplateId(step.getEmailTemplateId())
                .emailSubject(step.getEmailSubject())
                .emailPreviewText(step.getEmailPreviewText())
                .emailContent(step.getEmailContent())
                .conditionType(step.getConditionType())
                .conditionConfig(step.getConditionConfig())
                .trueNextStep(step.getTrueNextStep())
                .falseNextStep(step.getFalseNextStep())
                .actionType(step.getActionType())
                .actionConfig(step.getActionConfig())
                .isActive(step.getIsActive())
                .createdAt(step.getCreatedAt())
                .updatedAt(step.getUpdatedAt())
                .build();
    }
}
