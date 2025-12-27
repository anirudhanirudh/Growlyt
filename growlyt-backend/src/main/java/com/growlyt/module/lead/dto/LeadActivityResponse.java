package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.LeadActivity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Lead activity response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead activity response")
public class LeadActivityResponse {

    @Schema(description = "Activity ID")
    private UUID id;

    @Schema(description = "Lead ID")
    private UUID leadId;

    @Schema(description = "Activity type")
    private String activityType;

    @Schema(description = "Activity description")
    private String description;

    @Schema(description = "Activity data")
    private Map<String, Object> data;

    @Schema(description = "Page URL")
    private String pageUrl;

    @Schema(description = "Page title")
    private String pageTitle;

    @Schema(description = "Score impact")
    private Integer scoreDelta;

    @Schema(description = "Device type")
    private String deviceType;

    @Schema(description = "Activity timestamp")
    private Instant createdAt;

    /**
     * Create from LeadActivity entity.
     */
    public static LeadActivityResponse from(LeadActivity activity) {
        return LeadActivityResponse.builder()
                .id(activity.getId())
                .leadId(activity.getLeadId())
                .activityType(activity.getActivityType())
                .description(getActivityDescription(activity))
                .data(activity.getActivityData())
                .pageUrl(activity.getPageUrl())
                .pageTitle(activity.getPageTitle())
                .scoreDelta(activity.getScoreDelta())
                .deviceType(activity.getDeviceType())
                .createdAt(activity.getCreatedAt())
                .build();
    }

    private static String getActivityDescription(LeadActivity activity) {
        return switch (activity.getActivityType()) {
            case LeadActivity.TYPE_PAGE_VIEW -> "Viewed " + (activity.getPageTitle() != null ? activity.getPageTitle() : activity.getPageUrl());
            case LeadActivity.TYPE_FORM_SUBMIT -> "Submitted form";
            case LeadActivity.TYPE_EMAIL_OPEN -> "Opened email";
            case LeadActivity.TYPE_EMAIL_CLICK -> "Clicked email link";
            case LeadActivity.TYPE_DOWNLOAD -> "Downloaded content";
            case LeadActivity.TYPE_SCORE_CHANGE -> "Score changed by " + activity.getScoreDelta();
            case LeadActivity.TYPE_STATUS_CHANGE -> "Status changed";
            case LeadActivity.TYPE_TAG_ADDED -> "Tag added";
            case LeadActivity.TYPE_TAG_REMOVED -> "Tag removed";
            case LeadActivity.TYPE_NOTE_ADDED -> "Note added";
            case LeadActivity.TYPE_ASSIGNED -> "Assigned to team member";
            case LeadActivity.TYPE_NURTURE_ENROLLED -> "Enrolled in nurture sequence";
            case LeadActivity.TYPE_NURTURE_EXITED -> "Exited nurture sequence";
            default -> activity.getActivityType();
        };
    }
}
