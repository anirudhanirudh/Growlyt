package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for Webhook Delivery log.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Webhook delivery response")
public class WebhookDeliveryResponse {

    @Schema(description = "Delivery ID")
    private UUID id;

    @Schema(description = "Event type")
    private String eventType;

    @Schema(description = "Event ID")
    private String eventId;

    @Schema(description = "Delivery status")
    private String status;

    @Schema(description = "Attempt number")
    private Integer attemptNumber;

    @Schema(description = "HTTP response status code")
    private Integer responseStatusCode;

    @Schema(description = "Response time in ms")
    private Integer responseTimeMs;

    @Schema(description = "Error message if failed")
    private String errorMessage;

    @Schema(description = "Next retry timestamp")
    private Instant nextRetryAt;

    @Schema(description = "Delivered timestamp")
    private Instant deliveredAt;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;
}
