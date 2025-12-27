package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.TriggerType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Create nurture sequence request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create nurture sequence request")
public class CreateNurtureSequenceRequest {

    @NotBlank(message = "Sequence name is required")
    @Schema(description = "Sequence name", required = true)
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
}
