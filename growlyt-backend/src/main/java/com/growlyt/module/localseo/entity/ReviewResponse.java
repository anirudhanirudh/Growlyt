package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Review response history entity.
 */
@Entity
@Table(name = "review_responses")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "review_id", nullable = false)
    private UUID reviewId;

    @Column(name = "response_type", nullable = false)
    private String responseType; // draft, published, updated

    @Column(name = "response_text", nullable = false, columnDefinition = "TEXT")
    private String responseText;

    @Column(name = "tone")
    private String tone; // professional, friendly, apologetic, empathetic

    @Column(name = "is_ai_generated")
    @Builder.Default
    private Boolean isAiGenerated = false;

    @Column(name = "ai_prompt_used", columnDefinition = "TEXT")
    private String aiPromptUsed;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "published_to_platform")
    @Builder.Default
    private Boolean publishedToPlatform = false;

    @Column(name = "platform_response_id")
    private String platformResponseId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "created_by")
    private UUID createdBy;
}
