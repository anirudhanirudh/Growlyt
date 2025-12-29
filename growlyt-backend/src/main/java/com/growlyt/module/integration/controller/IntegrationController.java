package com.growlyt.module.integration.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.service.IntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for integration management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/integrations")
@RequiredArgsConstructor
@Tag(name = "Integrations", description = "Integration management APIs")
public class IntegrationController {

    private final IntegrationService integrationService;

    /**
     * Get available integrations catalog.
     */
    @GetMapping
    @Operation(summary = "Get integration catalog", description = "Get available integrations with connection status")
    public ResponseEntity<ApiResponse<IntegrationCatalogResponse>> getCatalog(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        IntegrationCatalogResponse response = integrationService.getCatalog(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get connected integrations.
     */
    @GetMapping("/connected")
    @Operation(summary = "Get connected integrations", description = "Get list of connected integrations")
    public ResponseEntity<ApiResponse<List<IntegrationResponse>>> getConnectedIntegrations(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<IntegrationResponse> response = integrationService.getConnectedIntegrations(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get integration by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get integration", description = "Get integration details by ID")
    public ResponseEntity<ApiResponse<IntegrationResponse>> getIntegration(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        IntegrationResponse response = integrationService.getIntegration(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Initiate OAuth connection.
     */
    @PostMapping("/{type}/connect")
    @Operation(summary = "Connect integration (OAuth)", description = "Initiate OAuth flow to connect an integration")
    public ResponseEntity<ApiResponse<OAuthConnectResponse>> initiateOAuthConnect(
            @PathVariable String type,
            @RequestParam UUID organizationId,
            @Valid @RequestBody ConnectIntegrationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        request.setProvider(type);
        OAuthConnectResponse response = integrationService.initiateOAuthConnect(organizationId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Complete OAuth callback.
     */
    @GetMapping("/{type}/callback")
    @Operation(summary = "OAuth callback", description = "Complete OAuth flow after authorization")
    public ResponseEntity<ApiResponse<IntegrationResponse>> completeOAuthCallback(
            @PathVariable String type,
            @RequestParam UUID organizationId,
            @RequestParam String code,
            @RequestParam String state,
            @AuthenticationPrincipal UserPrincipal principal) {
        IntegrationResponse response = integrationService.completeOAuthConnect(
                organizationId, type, code, state, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Integration connected successfully"));
    }

    /**
     * Connect with API key.
     */
    @PostMapping("/{type}/connect-api-key")
    @Operation(summary = "Connect integration (API Key)", description = "Connect an integration using API key")
    public ResponseEntity<ApiResponse<IntegrationResponse>> connectWithApiKey(
            @PathVariable String type,
            @RequestParam UUID organizationId,
            @Valid @RequestBody ConnectIntegrationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        request.setProvider(type);
        IntegrationResponse response = integrationService.connectWithApiKey(organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Integration connected successfully"));
    }

    /**
     * Disconnect integration.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Disconnect integration", description = "Disconnect and remove an integration")
    public ResponseEntity<ApiResponse<Void>> disconnect(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        integrationService.disconnect(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Integration disconnected successfully"));
    }

    /**
     * Update integration configuration.
     */
    @PutMapping("/{id}/config")
    @Operation(summary = "Update integration config", description = "Update integration sync and configuration settings")
    public ResponseEntity<ApiResponse<IntegrationResponse>> updateConfig(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @Valid @RequestBody UpdateIntegrationConfigRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        IntegrationResponse response = integrationService.updateConfig(id, request, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Configuration updated successfully"));
    }

    /**
     * Trigger sync.
     */
    @PostMapping("/{id}/sync")
    @Operation(summary = "Trigger sync", description = "Manually trigger a sync for an integration")
    public ResponseEntity<ApiResponse<SyncStatusResponse>> triggerSync(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @Valid @RequestBody(required = false) TriggerSyncRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (request == null) {
            request = TriggerSyncRequest.builder().build();
        }
        SyncStatusResponse response = integrationService.triggerSync(id, request, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Sync started"));
    }

    /**
     * Get sync status.
     */
    @GetMapping("/{id}/status")
    @Operation(summary = "Get sync status", description = "Get the status of the last sync operation")
    public ResponseEntity<ApiResponse<SyncStatusResponse>> getSyncStatus(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        SyncStatusResponse response = integrationService.getSyncStatus(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
