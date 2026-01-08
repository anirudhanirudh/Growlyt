package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.service.CmsConnectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for CMS Connection Management (BE-342).
 * Handles OAuth and API key based CMS connections.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external/cms")
@RequiredArgsConstructor
@Tag(name = "CMS Connections", description = "CMS connection management for external sites")
public class CmsConnectionController {

    private final CmsConnectionService connectionService;

    // ==================== Connection Listing ====================

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "List CMS connections", description = "Get all CMS connections for the organization")
    public ResponseEntity<List<CmsConnectionDto.Response>> getConnections(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(connectionService.getConnections(organizationId));
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get connections summary", description = "Get summary of CMS connections")
    public ResponseEntity<CmsConnectionDto.Summary> getConnectionsSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(connectionService.getConnectionsSummary(organizationId));
    }

    @GetMapping("/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get CMS connection", description = "Get CMS connection for a specific site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connection retrieved"),
            @ApiResponse(responseCode = "404", description = "Connection not found")
    })
    public ResponseEntity<CmsConnectionDto.Response> getConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(connectionService.getConnectionBySite(organizationId, siteId));
    }

    // ==================== Application Password Connection ====================

    @PostMapping("/{siteId}/connect/application-password")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Connect via Application Password",
            description = "Connect to WordPress using Application Password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Connection created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "409", description = "Connection already exists")
    })
    public ResponseEntity<CmsConnectionDto.Response> connectWithApplicationPassword(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CmsConnectionDto.ApplicationPasswordConnectRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(connectionService.connectWithApplicationPassword(organizationId, siteId, request, userId));
    }

    // ==================== API Key Connection ====================

    @PostMapping("/{siteId}/connect/api-key")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Connect via API Key",
            description = "Connect to CMS using API key (Ghost, Shopify, etc.)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Connection created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "409", description = "Connection already exists")
    })
    public ResponseEntity<CmsConnectionDto.Response> connectWithApiKey(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CmsConnectionDto.ApiKeyConnectRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(connectionService.connectWithApiKey(organizationId, siteId, request, userId));
    }

    // ==================== OAuth Connection ====================

    @PostMapping("/{siteId}/oauth/initiate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Initiate OAuth flow",
            description = "Start OAuth authorization for Wix, Shopify, Webflow, etc.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OAuth flow initiated"),
            @ApiResponse(responseCode = "409", description = "Connection already exists")
    })
    public ResponseEntity<CmsConnectionDto.OAuthInitResponse> initiateOAuth(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CmsConnectionDto.OAuthInitRequest request) {
        return ResponseEntity.ok(connectionService.initiateOAuth(organizationId, siteId, request));
    }

    @PostMapping("/{siteId}/oauth/callback")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Complete OAuth flow",
            description = "Complete OAuth authorization with callback code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Connection created"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired state")
    })
    public ResponseEntity<CmsConnectionDto.Response> handleOAuthCallback(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CmsConnectionDto.OAuthCallbackRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(connectionService.handleOAuthCallback(organizationId, siteId, request, userId));
    }

    // ==================== Connection Management ====================

    @PostMapping("/{siteId}/verify")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Verify connection", description = "Verify CMS connection is working")
    public ResponseEntity<CmsConnectionDto.VerificationResponse> verifyConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(connectionService.verifyConnection(organizationId, siteId));
    }

    @PutMapping("/{siteId}/settings")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Update connection settings", description = "Update sync and publishing settings")
    public ResponseEntity<CmsConnectionDto.Response> updateSettings(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CmsConnectionDto.UpdateSettingsRequest request) {
        return ResponseEntity.ok(connectionService.updateSettings(organizationId, siteId, request));
    }

    @PostMapping("/{siteId}/refresh")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Refresh OAuth token", description = "Manually refresh OAuth access token")
    public ResponseEntity<CmsConnectionDto.TokenRefreshResponse> refreshToken(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(connectionService.refreshToken(organizationId, siteId));
    }

    @PostMapping("/{siteId}/disconnect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Disconnect CMS", description = "Remove CMS connection")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Connection removed"),
            @ApiResponse(responseCode = "404", description = "Connection not found")
    })
    public ResponseEntity<Void> disconnect(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        connectionService.disconnect(organizationId, siteId);
        return ResponseEntity.noContent().build();
    }
}
