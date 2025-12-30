package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for OAuth connection initiation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "OAuth connect response")
public class OAuthConnectResponse {

    @Schema(description = "Authorization URL to redirect user")
    private String authorizationUrl;

    @Schema(description = "State parameter for CSRF protection")
    private String state;
}
