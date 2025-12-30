package com.growlyt.module.assistant.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing business context memory learned over time.
 */
@Entity
@Table(name = "assistant_context")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantContext {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "context_type", length = 50, nullable = false)
    private String contextType; // business_info, preference, decision, outcome

    @Column(name = "context_key", nullable = false)
    private String contextKey;

    @Column(name = "context_value", columnDefinition = "TEXT", nullable = false)
    private String contextValue;

    @Column(name = "confidence", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal confidence = BigDecimal.ONE;

    @Column(name = "source", length = 50, nullable = false)
    private String source; // user_stated, inferred, feedback

    @Column(name = "related_conversation_id")
    private UUID relatedConversationId;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Check if this context entry is still valid (not expired).
     */
    public boolean isValid() {
        if (!isActive) return false;
        if (expiresAt == null) return true;
        return Instant.now().isBefore(expiresAt);
    }

    /**
     * Check if this is business info context.
     */
    public boolean isBusinessInfo() {
        return "business_info".equals(contextType);
    }

    /**
     * Check if this is a preference context.
     */
    public boolean isPreference() {
        return "preference".equals(contextType);
    }

    /**
     * Check if this context was user stated.
     */
    public boolean isUserStated() {
        return "user_stated".equals(source);
    }

    /**
     * Check if this context was inferred.
     */
    public boolean isInferred() {
        return "inferred".equals(source);
    }
}
