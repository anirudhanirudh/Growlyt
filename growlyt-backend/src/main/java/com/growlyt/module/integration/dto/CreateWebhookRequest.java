package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating a webhook.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create webhook request")
public class CreateWebhookRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    @Schema(description = "Webhook name", required = true)
    private String name;

    @NotBlank(message = "URL is required")
    @URL(message = "Invalid URL format")
    @Size(max = 2000, message = "URL must be at most 2000 characters")
    @Schema(description = "Endpoint URL", required = true)
    private String url;

    @NotEmpty(message = "At least one event is required")
    @Schema(description = "Events to subscribe to", required = true)
    private List<String> events;

    @Schema(description = "Custom headers to send with requests")
    private Map<String, String> headers;

    @Schema(description = "Secret for signature verification (auto-generated if not provided)")
    private String secret;

    @Schema(description = "Number of retry attempts")
    @Builder.Default
    private Integer retryCount = 3;

    @Schema(description = "Timeout in seconds")
    @Builder.Default
    private Integer timeoutSeconds = 30;
}
