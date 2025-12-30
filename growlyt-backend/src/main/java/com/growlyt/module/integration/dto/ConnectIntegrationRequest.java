package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for connecting an integration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Connect integration request")
public class ConnectIntegrationRequest {

    @NotBlank(message = "Provider is required")
    @Schema(description = "Integration provider (hubspot, stripe, etc.)", required = true)
    private String provider;

    @Schema(description = "Redirect URL for OAuth flow")
    private String redirectUrl;

    @Schema(description = "Credentials for API key auth")
    private Map<String, String> credentials;

    @Schema(description = "Custom name for the integration")
    private String name;
}
