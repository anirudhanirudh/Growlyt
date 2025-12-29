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
 * Response DTO for a chat message from the AI assistant.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chat response from AI assistant")
public class ChatResponse {

    @Schema(description = "Conversation ID")
    private UUID conversationId;

    @Schema(description = "Message ID")
    private UUID messageId;

    @Schema(description = "Response content")
    private ResponseContent response;

    @Schema(description = "Pending action if any")
    private PendingAction pendingAction;

    @Schema(description = "Tokens used for this response")
    private Integer tokensUsed;

    @Schema(description = "Response time in milliseconds")
    private Integer responseTimeMs;

    @Schema(description = "Model used for generation")
    private String modelUsed;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    /**
     * Response content wrapper.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Response content details")
    public static class ResponseContent {

        @Schema(description = "Text content")
        private String content;

        @Schema(description = "Content type", example = "text")
        private String contentType;

        @Schema(description = "Chart data if any")
        private List<ChartData> charts;

        @Schema(description = "Table data if any")
        private TableData table;

        @Schema(description = "Suggested actions")
        private List<SuggestedAction> suggestedActions;

        @Schema(description = "Additional metadata")
        private Map<String, Object> metadata;
    }

    /**
     * Chart data for visualization.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Chart data for visualization")
    public static class ChartData {

        @Schema(description = "Chart type", example = "line")
        private String type;

        @Schema(description = "Chart title")
        private String title;

        @Schema(description = "Chart data")
        private Map<String, Object> data;
    }

    /**
     * Table data for display.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Table data for display")
    public static class TableData {

        @Schema(description = "Table headers")
        private List<String> headers;

        @Schema(description = "Table rows")
        private List<List<String>> rows;
    }

    /**
     * Suggested action button.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Suggested action")
    public static class SuggestedAction {

        @Schema(description = "Action label")
        private String label;

        @Schema(description = "Action identifier")
        private String action;

        @Schema(description = "Action parameters")
        private Map<String, Object> params;
    }

    /**
     * Pending action requiring confirmation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Pending action requiring confirmation")
    public static class PendingAction {

        @Schema(description = "Action ID")
        private UUID id;

        @Schema(description = "Action type")
        private String type;

        @Schema(description = "Action name")
        private String name;

        @Schema(description = "Action description")
        private String description;

        @Schema(description = "Action parameters")
        private Map<String, Object> parameters;

        @Schema(description = "Risk level")
        private String riskLevel;

        @Schema(description = "Whether confirmation is required")
        private Boolean requiresConfirmation;
    }
}
