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
 * Response DTO for Integration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Integration response")
public class IntegrationResponse {

    @Schema(description = "Integration ID")
    private UUID id;

    @Schema(description = "Integration type (crm, email, payment, etc.)")
    private String integrationType;

    @Schema(description = "Provider name (hubspot, salesforce, etc.)")
    private String provider;

    @Schema(description = "Custom name for the integration")
    private String name;

    @Schema(description = "Connection status")
    private String status;

    @Schema(description = "Sync configuration")
    private Map<String, Object> syncConfig;

    @Schema(description = "Integration configuration")
    private Map<String, Object> config;

    @Schema(description = "Last sync timestamp")
    private Instant lastSyncAt;

    @Schema(description = "Last sync status")
    private String lastSyncStatus;

    @Schema(description = "Last sync error message")
    private String lastSyncError;

    @Schema(description = "Additional metadata")
    private Map<String, Object> metadata;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;

    @Schema(description = "Last update timestamp")
    private Instant updatedAt;

    @Schema(description = "Connected by user ID")
    private UUID connectedBy;
}
