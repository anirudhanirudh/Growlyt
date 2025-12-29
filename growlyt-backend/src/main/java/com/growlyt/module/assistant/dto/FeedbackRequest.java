package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for submitting feedback.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Feedback submission request")
public class FeedbackRequest {

    @Schema(description = "Conversation ID")
    private UUID conversationId;

    @Schema(description = "Message ID")
    private UUID messageId;

    @NotBlank(message = "Feedback type is required")
    @Pattern(regexp = "^(helpful|not_helpful|incorrect|suggestion)$",
             message = "Feedback type must be helpful, not_helpful, incorrect, or suggestion")
    @Schema(description = "Feedback type", example = "helpful")
    private String feedbackType;

    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    @Schema(description = "Rating (1-5)")
    private Integer rating;

    @Schema(description = "Additional comment")
    private String comment;

    @Schema(description = "Correction if response was incorrect")
    private String correction;
}
