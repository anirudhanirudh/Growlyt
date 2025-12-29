package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for sending a chat message to the AI assistant.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chat message request")
public class ChatRequest {

    @Schema(description = "Conversation ID (null for new conversation)")
    private UUID conversationId;

    @NotBlank(message = "Message is required")
    @Size(max = 10000, message = "Message must be less than 10000 characters")
    @Schema(description = "User message content", example = "How is my SEO doing?")
    private String message;

    @Schema(description = "File attachments (not implemented yet)")
    private List<String> attachments;

    @Schema(description = "Whether to stream the response", defaultValue = "true")
    @Builder.Default
    private Boolean stream = true;

    @Schema(description = "Context override (for specific queries)")
    private String contextOverride;
}
