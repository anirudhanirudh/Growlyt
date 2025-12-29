package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing user feedback for AI learning and improvement.
 */
@Entity
@Table(name = "assistant_feedback")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "message_id")
    private UUID messageId;

    @Column(name = "feedback_type", length = 30, nullable = false)
    private String feedbackType; // helpful, not_helpful, incorrect, suggestion

    @Column(name = "rating")
    private Integer rating; // 1-5

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "correction", columnDefinition = "TEXT")
    private String correction;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "context_updates", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> contextUpdates = List.of();

    @Column(name = "is_processed")
    @Builder.Default
    private Boolean isProcessed = false;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if this is positive feedback.
     */
    public boolean isPositive() {
        return "helpful".equals(feedbackType);
    }

    /**
     * Check if this is negative feedback.
     */
    public boolean isNegative() {
        return "not_helpful".equals(feedbackType) || "incorrect".equals(feedbackType);
    }

    /**
     * Check if this feedback includes a correction.
     */
    public boolean hasCorrection() {
        return correction != null && !correction.isBlank();
    }

    /**
     * Mark this feedback as processed.
     */
    public void markProcessed() {
        this.isProcessed = true;
        this.processedAt = Instant.now();
    }
}
