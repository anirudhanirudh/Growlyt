package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for updating assistant preferences.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Assistant preferences update request")
public class PreferencesRequest {

    @Pattern(regexp = "^(concise|balanced|detailed)$", message = "Response style must be concise, balanced, or detailed")
    @Schema(description = "Response style", example = "balanced")
    private String responseStyle;

    @Pattern(regexp = "^(casual|professional|formal)$", message = "Tone must be casual, professional, or formal")
    @Schema(description = "Response tone", example = "professional")
    private String tone;

    @Schema(description = "Auto-confirm low-risk actions")
    private Boolean autoConfirmLowRisk;

    @Schema(description = "Show reasoning behind recommendations")
    private Boolean showReasoning;

    @Schema(description = "Show token usage")
    private Boolean showTokenUsage;

    @Schema(description = "Preferred metrics to show first")
    private List<String> preferredMetrics;

    @Schema(description = "Notification triggers")
    private List<String> notificationTriggers;

    @Schema(description = "Default date range for queries")
    private String defaultDateRange;

    @Schema(description = "Language preference")
    private String language;
}
