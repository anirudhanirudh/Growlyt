package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.FormType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Create capture form request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create capture form request")
public class CreateCaptureFormRequest {

    @NotBlank(message = "Form name is required")
    @Schema(description = "Form name", required = true)
    private String name;

    @Schema(description = "Form type")
    private FormType formType;

    @Schema(description = "Form description")
    private String description;

    @Schema(description = "Website ID to associate form with")
    private UUID websiteId;

    @NotNull(message = "Fields are required")
    @Schema(description = "Form fields definition", required = true)
    private List<Map<String, Object>> fields;

    @Schema(description = "Submit button text")
    private String submitButtonText;

    @Schema(description = "Form settings")
    private Map<String, Object> settings;

    @Schema(description = "Form styling")
    private Map<String, Object> styling;

    @Schema(description = "Lead magnet URL to deliver after submission")
    private String leadMagnetUrl;

    @Schema(description = "Auto-assign leads to user ID")
    private UUID autoAssignTo;

    @Schema(description = "Nurture sequence ID to auto-enroll leads")
    private UUID nurtureSequenceId;

    @Schema(description = "Tags to add to leads")
    private List<String> tagsToAdd;

    @Schema(description = "Email addresses to notify on submission")
    private List<String> notifyEmails;

    @Schema(description = "Slack webhook URL for notifications")
    private String notifySlackWebhook;
}
