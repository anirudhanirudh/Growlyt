package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.NurtureSequence;
import com.growlyt.module.lead.entity.TriggerType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Nurture sequence response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Nurture sequence response")
public class NurtureSequenceResponse {

    @Schema(description = "Sequence ID")
    private UUID id;

    @Schema(description = "Organization ID")
    private UUID organizationId;

    @Schema(description = "Sequence name")
    private String name;

    @Schema(description = "Sequence description")
    private String description;

    @Schema(description = "Sequence goal")
    private String goal;

    @Schema(description = "Trigger type")
    private TriggerType triggerType;

    @Schema(description = "Trigger conditions")
    private Map<String, Object> triggerConditions;

    @Schema(description = "Send window settings")
    private Map<String, Object> sendWindow;

    @Schema(description = "Timezone for send window")
    private String timezone;

    @Schema(description = "Exit conditions")
    private List<Map<String, Object>> exitConditions;

    @Schema(description = "From name for emails")
    private String fromName;

    @Schema(description = "From email address")
    private String fromEmail;

    @Schema(description = "Reply-to email address")
    private String replyToEmail;

    @Schema(description = "Is sequence active")
    private Boolean isActive;

    @Schema(description = "Number of steps")
    private Integer stepCount;

    @Schema(description = "Total enrolled count")
    private Integer enrolledCount;

    @Schema(description = "Total completed count")
    private Integer completedCount;

    @Schema(description = "Sequence steps")
    private List<NurtureStepResponse> steps;

    @Schema(description = "Sequence analytics")
    private SequenceAnalytics analytics;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SequenceAnalytics {
        private Integer activeEnrollments;
        private Integer pausedEnrollments;
        private Integer completedEnrollments;
        private Integer emailsSent;
        private Double openRate;
        private Double clickRate;
        private Double completionRate;
    }

    /**
     * Create from entity.
     */
    public static NurtureSequenceResponse from(NurtureSequence sequence) {
        return NurtureSequenceResponse.builder()
                .id(sequence.getId())
                .organizationId(sequence.getOrganizationId())
                .name(sequence.getName())
                .description(sequence.getDescription())
                .goal(sequence.getGoal())
                .triggerType(sequence.getTriggerType())
                .triggerConditions(sequence.getTriggerConditions())
                .sendWindow(sequence.getSendWindow())
                .timezone(sequence.getTimezone())
                .exitConditions(sequence.getExitConditions())
                .fromName(sequence.getFromName())
                .fromEmail(sequence.getFromEmail())
                .replyToEmail(sequence.getReplyToEmail())
                .isActive(sequence.getIsActive())
                .stepCount(sequence.getStepCount())
                .enrolledCount(sequence.getEnrolledCount())
                .completedCount(sequence.getCompletedCount())
                .createdAt(sequence.getCreatedAt())
                .updatedAt(sequence.getUpdatedAt())
                .build();
    }
}
