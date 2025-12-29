package com.growlyt.module.assistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for a context entry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Context entry details")
public class ContextResponse {

    @Schema(description = "Context ID")
    private UUID id;

    @Schema(description = "Context type")
    private String contextType;

    @Schema(description = "Context key")
    private String contextKey;

    @Schema(description = "Context value")
    private String contextValue;

    @Schema(description = "Confidence score (0-1)")
    private BigDecimal confidence;

    @Schema(description = "Source of context")
    private String source;

    @Schema(description = "Whether context is active")
    private Boolean isActive;

    @Schema(description = "Expiration timestamp")
    private Instant expiresAt;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}
