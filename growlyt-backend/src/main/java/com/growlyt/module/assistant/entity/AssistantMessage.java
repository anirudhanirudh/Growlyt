package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an individual message in an AI assistant conversation.
 */
@Entity
@Table(name = "assistant_messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "role", length = 20, nullable = false)
    private String role; // user, assistant, system

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "content_type", length = 30)
    @Builder.Default
    private String contentType = "text"; // text, chart, table, action_request, action_result

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column(name = "model_used", length = 100)
    private String modelUsed;

    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    @Column(name = "is_streaming_complete")
    @Builder.Default
    private Boolean isStreamingComplete = true;

    @Column(name = "parent_message_id")
    private UUID parentMessageId;

    @Column(name = "feedback_rating")
    private Integer feedbackRating;

    @Column(name = "feedback_type", length = 30)
    private String feedbackType;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if this is a user message.
     */
    public boolean isUserMessage() {
        return "user".equals(role);
    }

    /**
     * Check if this is an assistant message.
     */
    public boolean isAssistantMessage() {
        return "assistant".equals(role);
    }

    /**
     * Check if this is a system message.
     */
    public boolean isSystemMessage() {
        return "system".equals(role);
    }
}
