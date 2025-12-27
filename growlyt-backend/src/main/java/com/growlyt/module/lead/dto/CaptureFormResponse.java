package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.CaptureForm;
import com.growlyt.module.lead.entity.FormType;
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
 * Capture form response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Capture form response")
public class CaptureFormResponse {

    @Schema(description = "Form ID")
    private UUID id;

    @Schema(description = "Organization ID")
    private UUID organizationId;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Form name")
    private String name;

    @Schema(description = "Form type")
    private FormType formType;

    @Schema(description = "Form description")
    private String description;

    @Schema(description = "Form fields definition")
    private List<Map<String, Object>> fields;

    @Schema(description = "Submit button text")
    private String submitButtonText;

    @Schema(description = "Form settings")
    private Map<String, Object> settings;

    @Schema(description = "Form styling")
    private Map<String, Object> styling;

    @Schema(description = "Lead magnet URL")
    private String leadMagnetUrl;

    @Schema(description = "Auto-assign to user ID")
    private UUID autoAssignTo;

    @Schema(description = "Nurture sequence ID to enroll leads")
    private UUID nurtureSequenceId;

    @Schema(description = "Tags to add to leads")
    private List<String> tagsToAdd;

    @Schema(description = "Notification emails")
    private List<String> notifyEmails;

    @Schema(description = "Is form active")
    private Boolean isActive;

    @Schema(description = "Total submission count")
    private Integer submissionCount;

    @Schema(description = "Embed code options")
    private EmbedCode embedCode;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmbedCode {
        private String iframe;
        private String script;
        private String directUrl;
    }

    /**
     * Create from entity.
     */
    public static CaptureFormResponse from(CaptureForm form, String baseUrl) {
        String formId = form.getId().toString();

        return CaptureFormResponse.builder()
                .id(form.getId())
                .organizationId(form.getOrganizationId())
                .websiteId(form.getWebsiteId())
                .name(form.getName())
                .formType(form.getFormType())
                .description(form.getDescription())
                .fields(form.getFields())
                .submitButtonText(form.getSubmitButtonText())
                .settings(form.getSettings())
                .styling(form.getStyling())
                .leadMagnetUrl(form.getLeadMagnetUrl())
                .autoAssignTo(form.getAutoAssignTo())
                .nurtureSequenceId(form.getNurtureSequenceId())
                .tagsToAdd(form.getTagsToAdd())
                .notifyEmails(form.getNotifyEmails())
                .isActive(form.getIsActive())
                .submissionCount(form.getSubmissionCount())
                .embedCode(EmbedCode.builder()
                        .iframe("<iframe src=\"" + baseUrl + "/forms/" + formId + "\" width=\"100%\" height=\"500\" frameborder=\"0\"></iframe>")
                        .script("<script src=\"" + baseUrl + "/forms/" + formId + "/embed.js\" async></script><div id=\"growlyt-form-" + formId + "\"></div>")
                        .directUrl(baseUrl + "/forms/" + formId)
                        .build())
                .createdAt(form.getCreatedAt())
                .updatedAt(form.getUpdatedAt())
                .build();
    }
}
