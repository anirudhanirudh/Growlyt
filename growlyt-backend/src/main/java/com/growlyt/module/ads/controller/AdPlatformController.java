package com.growlyt.module.ads.controller;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.entity.AdPlatformConnection;
import com.growlyt.module.ads.repository.AdPlatformConnectionRepository;
import com.growlyt.module.ads.scheduler.AdSyncScheduler;
import com.growlyt.module.ads.service.AdSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for ad platform connections and synchronization.
 * Handles OAuth flows, platform connections, and sync operations.
 */
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/ads/platforms")
@RequiredArgsConstructor
@Tag(name = "Ad Platforms", description = "Platform connection and sync management APIs")
public class AdPlatformController {

    private final AdPlatformConnectionRepository connectionRepository;
    private final AdSyncService syncService;
    private final AdSyncScheduler syncScheduler;

    // ========================================
    // Platform Connection Endpoints
    // ========================================

    @GetMapping
    @Operation(summary = "List connections", description = "Get all platform connections for an organization")
    public ResponseEntity<List<AdPlatformConnectionResponse>> listConnections(@PathVariable UUID orgId) {
        List<AdPlatformConnection> connections = connectionRepository.findByOrganizationId(orgId);
        List<AdPlatformConnectionResponse> responses = connections.stream()
            .map(this::mapToResponse)
            .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{connectionId}")
    @Operation(summary = "Get connection", description = "Get a specific platform connection")
    public ResponseEntity<AdPlatformConnectionResponse> getConnection(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        return ResponseEntity.ok(mapToResponse(connection));
    }

    @GetMapping("/available")
    @Operation(summary = "List available platforms", description = "Get all available ad platforms and their configuration status")
    public ResponseEntity<List<Map<String, Object>>> getAvailablePlatforms(@PathVariable UUID orgId) {
        return ResponseEntity.ok(syncService.getAvailablePlatforms());
    }

    // ========================================
    // OAuth Endpoints
    // ========================================

    @GetMapping("/{platform}/oauth/url")
    @Operation(summary = "Get OAuth URL", description = "Get the OAuth authorization URL for a platform")
    public ResponseEntity<OAuthUrlResponse> getOAuthUrl(
            @PathVariable UUID orgId,
            @PathVariable String platform) {
        OAuthUrlResponse response = syncService.getOAuthUrl(orgId, platform);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{platform}/oauth/callback")
    @Operation(summary = "OAuth callback", description = "Handle OAuth callback from ad platform")
    public ResponseEntity<OAuthCallbackResult> handleOAuthCallback(
            @PathVariable UUID orgId,
            @PathVariable String platform,
            @RequestParam String code,
            @RequestParam String state) {
        OAuthCallbackResult result = syncService.handleOAuthCallback(platform, code, state);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{connectionId}/disconnect")
    @Operation(summary = "Disconnect platform", description = "Disconnect a platform connection")
    public ResponseEntity<Void> disconnectPlatform(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        syncService.disconnectPlatform(connectionId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{connectionId}")
    @Operation(summary = "Delete connection", description = "Permanently delete a platform connection")
    public ResponseEntity<Void> deleteConnection(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        connectionRepository.delete(connection);
        return ResponseEntity.noContent().build();
    }

    // ========================================
    // Sync Endpoints
    // ========================================

    @GetMapping("/sync/status")
    @Operation(summary = "Get sync status", description = "Get sync status for all platform connections")
    public ResponseEntity<List<PlatformSyncStatus>> getSyncStatus(@PathVariable UUID orgId) {
        List<PlatformSyncStatus> statuses = syncService.getSyncStatus(orgId);
        return ResponseEntity.ok(statuses);
    }

    @GetMapping("/{connectionId}/sync/status")
    @Operation(summary = "Get connection sync status", description = "Get sync status for a specific connection")
    public ResponseEntity<PlatformSyncStatus> getConnectionSyncStatus(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        PlatformSyncStatus status = syncService.getConnectionSyncStatus(connectionId);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/sync")
    @Operation(summary = "Sync all platforms", description = "Trigger sync for all connected platforms")
    public ResponseEntity<List<AdSyncResult>> syncAllPlatforms(@PathVariable UUID orgId) {
        List<AdSyncResult> results = syncService.syncAllConnections(orgId);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/{connectionId}/sync")
    @Operation(summary = "Sync connection", description = "Trigger sync for a specific platform connection")
    public ResponseEntity<AdSyncResult> syncConnection(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        AdSyncResult result = syncScheduler.triggerSyncForConnection(connectionId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{connectionId}/sync/performance")
    @Operation(summary = "Sync performance data", description = "Sync performance data for a specific connection")
    public ResponseEntity<AdSyncResult> syncPerformanceData(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        // Default to last 7 days if not specified
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(7);
        }

        AdSyncResult result = syncService.syncPerformanceData(connectionId, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // ========================================
    // Token Refresh Endpoints
    // ========================================

    @PostMapping("/{connectionId}/refresh-token")
    @Operation(summary = "Refresh token", description = "Manually refresh the access token for a connection")
    public ResponseEntity<Map<String, Object>> refreshToken(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        boolean success = syncService.refreshToken(connectionId);

        return ResponseEntity.ok(Map.of(
            "success", success,
            "message", success ? "Token refreshed successfully" : "Failed to refresh token"
        ));
    }

    // ========================================
    // Test Connection Endpoint
    // ========================================

    @PostMapping("/{connectionId}/test")
    @Operation(summary = "Test connection", description = "Test if the platform connection is valid")
    public ResponseEntity<Map<String, Object>> testConnection(
            @PathVariable UUID orgId,
            @PathVariable UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        if (!connection.getOrganization().getId().equals(orgId)) {
            throw new IllegalArgumentException("Connection not found in this organization");
        }

        boolean isValid = !connection.needsReconnect() && connection.getIsConnected();
        String message = isValid ? "Connection is valid" :
            connection.needsReconnect() ? "Token expired, please reconnect" :
            "Connection is disconnected";

        return ResponseEntity.ok(Map.of(
            "success", isValid,
            "message", message,
            "testedAt", java.time.Instant.now().toString()
        ));
    }

    // ========================================
    // Helper Methods
    // ========================================

    private AdPlatformConnectionResponse mapToResponse(AdPlatformConnection connection) {
        return AdPlatformConnectionResponse.builder()
            .id(connection.getId())
            .platform(connection.getPlatform())
            .platformDisplayName(connection.getPlatformEnum() != null ?
                connection.getPlatformEnum().getDisplayName() : connection.getPlatform())
            .accountId(connection.getAccountId())
            .accountName(connection.getAccountName())
            .currency(connection.getCurrency())
            .timezone(connection.getTimezone())
            .isConnected(connection.getIsConnected())
            .needsReconnect(connection.needsReconnect())
            .isMcc(connection.getIsMcc())
            .parentAccountId(connection.getParentAccountId())
            .lastSyncedAt(connection.getLastSyncedAt())
            .syncError(connection.getSyncError())
            .tokenExpiresAt(connection.getTokenExpiresAt())
            .createdAt(connection.getCreatedAt())
            .updatedAt(connection.getUpdatedAt())
            .build();
    }
}
