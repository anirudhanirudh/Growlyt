package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for a message.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Message details")
public class MessageResponse {

    @Schema(description = "Message ID")
    private UUID id;

    @Schema(description = "Message role (user, assistant, system)")
    private String role;

    @Schema(description = "Message content")
    private String content;

    @Schema(description = "Content type (text, chart, table, action_request, action_result)")
    private String contentType;

    @Schema(description = "Rich content metadata (charts, tables, actions)")
    private Map<String, Object> metadata;

    @Schema(description = "Tokens used")
    private Integer tokensUsed;

    @Schema(description = "Model used")
    private String modelUsed;

    @Schema(description = "Response time in milliseconds")
    private Integer responseTimeMs;

    @Schema(description = "Feedback rating (1-5)")
    private Integer feedbackRating;

    @Schema(description = "Feedback type")
    private String feedbackType;

    @Schema(description = "Created timestamp")
    private Instant createdAt;
}
