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
 * Response DTO for a conversation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Conversation details")
public class ConversationResponse {

    @Schema(description = "Conversation ID")
    private UUID id;

    @Schema(description = "Conversation title")
    private String title;

    @Schema(description = "Conversation summary")
    private String summary;

    @Schema(description = "Number of messages")
    private Integer messageCount;

    @Schema(description = "Last message timestamp")
    private Instant lastMessageAt;

    @Schema(description = "Whether conversation is pinned")
    private Boolean isPinned;

    @Schema(description = "Whether conversation is starred")
    private Boolean isStarred;

    @Schema(description = "Conversation status")
    private String status;

    @Schema(description = "Messages in conversation")
    private List<MessageResponse> messages;

    @Schema(description = "Pending actions")
    private List<ActionResponse> pendingActions;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}
