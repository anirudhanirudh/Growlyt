package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for Webhook.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Webhook response")
public class WebhookResponse {

    @Schema(description = "Webhook ID")
    private UUID id;

    @Schema(description = "Webhook name")
    private String name;

    @Schema(description = "Endpoint URL")
    private String url;

    @Schema(description = "Secret (only on creation)")
    private String secret;

    @Schema(description = "Subscribed events")
    private List<String> events;

    @Schema(description = "Custom headers")
    private Map<String, String> headers;

    @Schema(description = "Whether active")
    private Boolean isActive;

    @Schema(description = "Retry count")
    private Integer retryCount;

    @Schema(description = "Timeout in seconds")
    private Integer timeoutSeconds;

    @Schema(description = "Consecutive failures count")
    private Integer consecutiveFailures;

    @Schema(description = "Last triggered timestamp")
    private Instant lastTriggeredAt;

    @Schema(description = "Last successful delivery timestamp")
    private Instant lastSuccessAt;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;

    @Schema(description = "Last update timestamp")
    private Instant updatedAt;

    @Schema(description = "Created by user ID")
    private UUID createdBy;

    @Schema(description = "Status message")
    private String message;
}
