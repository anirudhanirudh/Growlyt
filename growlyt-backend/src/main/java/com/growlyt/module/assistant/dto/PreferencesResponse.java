package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for assistant preferences.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Assistant preferences")
public class PreferencesResponse {

    @Schema(description = "Preferences ID")
    private UUID id;

    @Schema(description = "Response style (concise, balanced, detailed)")
    private String responseStyle;

    @Schema(description = "Response tone (casual, professional, formal)")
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

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}
