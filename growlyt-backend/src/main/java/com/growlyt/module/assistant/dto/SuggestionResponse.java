package com.growlyt.module.assistant.dto;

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
 * Response DTO for a suggestion.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI suggestion details")
public class SuggestionResponse {

    @Schema(description = "Suggestion ID")
    private UUID id;

    @Schema(description = "Suggestion type (insight, recommendation, alert, reminder)")
    private String type;

    @Schema(description = "Suggestion category (seo, content, leads, traffic, competitor)")
    private String category;

    @Schema(description = "Suggestion title")
    private String title;

    @Schema(description = "Suggestion content")
    private String content;

    @Schema(description = "Priority (0-100)")
    private Integer priority;

    @Schema(description = "Trigger type that caused this suggestion")
    private String triggerType;

    @Schema(description = "Suggested actions")
    private List<SuggestedAction> suggestedActions;

    @Schema(description = "Suggestion status")
    private String status;

    @Schema(description = "Related entity type")
    private String relatedEntityType;

    @Schema(description = "Related entity ID")
    private UUID relatedEntityId;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    /**
     * Suggested action for the user.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuggestedAction {

        @Schema(description = "Action label")
        private String label;

        @Schema(description = "Action identifier")
        private String action;

        @Schema(description = "Action parameters")
        private Map<String, Object> params;
    }
}
