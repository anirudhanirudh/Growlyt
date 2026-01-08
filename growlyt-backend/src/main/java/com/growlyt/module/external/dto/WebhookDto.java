package com.growlyt.module.external.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for Custom Website Webhook API operations.
 */
public class WebhookDto {

    /**
     * Request DTO for configuring a webhook.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to configure webhook")
    public static class ConfigureRequest {

        @NotBlank(message = "Webhook URL is required")
        @URL(message = "Invalid webhook URL")
        @Schema(description = "Webhook endpoint URL", example = "https://mysite.com/api/growlyt-webhook")
        private String webhookUrl;

        @Schema(description = "Events to trigger webhook", example = "[\"content.publish\", \"content.update\", \"content.delete\"]")
        private List<String> events;

        @Schema(description = "Max retry attempts", example = "5")
        private Integer maxRetries;

        @Schema(description = "Retry interval in seconds", example = "60")
        private Integer retryIntervalSeconds;

        @Schema(description = "Custom headers to send with webhook")
        private Map<String, String> headers;
    }

    /**
     * Request DTO for updating webhook settings.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to update webhook settings")
    public static class UpdateRequest {

        @URL(message = "Invalid webhook URL")
        @Schema(description = "Webhook endpoint URL")
        private String webhookUrl;

        @Schema(description = "Whether webhook is active")
        private Boolean isActive;

        @Schema(description = "Events to trigger webhook")
        private List<String> events;

        @Schema(description = "Max retry attempts")
        private Integer maxRetries;

        @Schema(description = "Retry interval in seconds")
        private Integer retryIntervalSeconds;

        @Schema(description = "Custom headers")
        private Map<String, String> headers;
    }

    /**
     * Response DTO for webhook configuration.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Webhook configuration response")
    public static class Response {

        @Schema(description = "Webhook ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Site name")
        private String siteName;

        @Schema(description = "Webhook URL")
        private String webhookUrl;

        @Schema(description = "Webhook secret for signature verification")
        private String webhookSecret;

        @Schema(description = "Enabled events")
        private List<String> events;

        @Schema(description = "Max retries")
        private Integer maxRetries;

        @Schema(description = "Retry interval seconds")
        private Integer retryIntervalSeconds;

        @Schema(description = "Whether webhook is active")
        private Boolean isActive;

        @Schema(description = "Whether webhook is healthy")
        private Boolean isHealthy;

        @Schema(description = "Recent failure count")
        private Integer failureCount;

        @Schema(description = "Last successful delivery")
        private Instant lastSuccessAt;

        @Schema(description = "Last failed delivery")
        private Instant lastFailureAt;

        @Schema(description = "Custom headers")
        private Map<String, String> headers;

        @Schema(description = "Creation timestamp")
        private Instant createdAt;
    }

    /**
     * Test webhook request.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Test webhook request")
    public static class TestRequest {

        @Schema(description = "Event type to test", example = "content.publish")
        @Builder.Default
        private String eventType = "test";

        @Schema(description = "Test payload data")
        private Map<String, Object> testData;
    }

    /**
     * Test webhook response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Test webhook response")
    public static class TestResponse {

        @Schema(description = "Whether test was successful")
        private Boolean success;

        @Schema(description = "Response status code from webhook")
        private Integer statusCode;

        @Schema(description = "Response body from webhook")
        private String responseBody;

        @Schema(description = "Response time in milliseconds")
        private Integer responseTimeMs;

        @Schema(description = "Error message if failed")
        private String errorMessage;
    }

    /**
     * Delivery log response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Webhook delivery log")
    public static class DeliveryLogResponse {

        @Schema(description = "Delivery ID")
        private UUID id;

        @Schema(description = "Event type")
        private String eventType;

        @Schema(description = "Delivery status")
        private String status;

        @Schema(description = "Attempt count")
        private Integer attemptCount;

        @Schema(description = "Response status code")
        private Integer responseStatusCode;

        @Schema(description = "Response time ms")
        private Integer responseTimeMs;

        @Schema(description = "Error message if failed")
        private String errorMessage;

        @Schema(description = "Scheduled time")
        private Instant scheduledAt;

        @Schema(description = "Delivered time")
        private Instant deliveredAt;

        @Schema(description = "Next retry time")
        private Instant nextRetryAt;

        @Schema(description = "Created at")
        private Instant createdAt;
    }

    /**
     * Webhook summary.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Webhook summary")
    public static class Summary {

        @Schema(description = "Total webhooks")
        private Integer totalWebhooks;

        @Schema(description = "Active webhooks")
        private Integer activeWebhooks;

        @Schema(description = "Healthy webhooks")
        private Integer healthyWebhooks;

        @Schema(description = "Total deliveries")
        private Integer totalDeliveries;

        @Schema(description = "Failed deliveries")
        private Integer failedDeliveries;

        @Schema(description = "Webhooks list")
        private List<Response> webhooks;
    }

    /**
     * Webhook payload structure documentation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Standard webhook payload structure")
    public static class PayloadStructure {

        @Schema(description = "Event type", example = "content.publish")
        private String event;

        @Schema(description = "Timestamp", example = "2025-01-08T10:00:00Z")
        private String timestamp;

        @Schema(description = "Webhook ID")
        private String webhookId;

        @Schema(description = "HMAC-SHA256 signature")
        private String signature;

        @Schema(description = "Event data")
        private Object data;
    }
}
