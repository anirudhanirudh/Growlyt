package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for API Key.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "API Key response")
public class ApiKeyResponse {

    @Schema(description = "API Key ID")
    private UUID id;

    @Schema(description = "Key name")
    private String name;

    @Schema(description = "Key prefix for identification")
    private String keyPrefix;

    @Schema(description = "Full key (only on creation)")
    private String key;

    @Schema(description = "Scopes granted")
    private List<String> scopes;

    @Schema(description = "Rate limit per hour")
    private Integer rateLimit;

    @Schema(description = "Last used timestamp")
    private Instant lastUsedAt;

    @Schema(description = "Total usage count")
    private Long usageCount;

    @Schema(description = "Expiration timestamp")
    private Instant expiresAt;

    @Schema(description = "Whether active")
    private Boolean isActive;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;

    @Schema(description = "Created by user ID")
    private UUID createdBy;

    @Schema(description = "Status message")
    private String message;
}
