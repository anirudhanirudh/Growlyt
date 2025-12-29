package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for updating a webhook.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update webhook request")
public class UpdateWebhookRequest {

    @Size(max = 100, message = "Name must be at most 100 characters")
    @Schema(description = "Webhook name")
    private String name;

    @URL(message = "Invalid URL format")
    @Size(max = 2000, message = "URL must be at most 2000 characters")
    @Schema(description = "Endpoint URL")
    private String url;

    @Schema(description = "Events to subscribe to")
    private List<String> events;

    @Schema(description = "Custom headers to send with requests")
    private Map<String, String> headers;

    @Schema(description = "Whether webhook is active")
    private Boolean isActive;

    @Schema(description = "Number of retry attempts")
    private Integer retryCount;

    @Schema(description = "Timeout in seconds")
    private Integer timeoutSeconds;
}
