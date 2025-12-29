package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Request DTO for creating an API key.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create API key request")
public class CreateApiKeyRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    @Schema(description = "Key name", required = true)
    private String name;

    @Schema(description = "Scopes to grant (read, write, admin)")
    @Builder.Default
    private List<String> scopes = List.of("read");

    @Schema(description = "Rate limit per hour")
    @Builder.Default
    private Integer rateLimit = 1000;

    @Schema(description = "Expiration timestamp (null for no expiration)")
    private Instant expiresAt;

    @Schema(description = "Environment (live, test)")
    @Builder.Default
    private String environment = "live";
}
