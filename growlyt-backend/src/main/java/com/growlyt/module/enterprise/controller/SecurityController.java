package com.growlyt.module.enterprise.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.service.SecuritySettingsService;
import com.growlyt.module.enterprise.service.SsoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for security settings and SSO APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/security")
@RequiredArgsConstructor
@Tag(name = "Security", description = "Security settings and SSO management APIs")
public class SecurityController {

    private final SecuritySettingsService securityService;
    private final SsoService ssoService;

    // ==================== Security Settings ====================

    /**
     * Get security settings.
     */
    @GetMapping("/settings")
    @Operation(summary = "Get security settings", description = "Get organization security settings")
    public ResponseEntity<ApiResponse<SecuritySettingsResponse>> getSecuritySettings(
            @AuthenticationPrincipal UserPrincipal principal) {
        SecuritySettingsResponse response = securityService.getSecuritySettings(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update security settings.
     */
    @PutMapping("/settings")
    @Operation(summary = "Update security settings", description = "Update organization security settings")
    public ResponseEntity<ApiResponse<SecuritySettingsResponse>> updateSecuritySettings(
            @Valid @RequestBody SecuritySettingsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        SecuritySettingsResponse response = securityService.updateSecuritySettings(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Security settings updated"));
    }

    // ==================== Sessions ====================

    /**
     * Get active sessions.
     */
    @GetMapping("/sessions")
    @Operation(summary = "Get active sessions", description = "Get active sessions for organization")
    public ResponseEntity<ApiResponse<Page<SessionResponse>>> getSessions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<SessionResponse> response = securityService.getOrganizationSessions(
                principal.getOrganizationId(), principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get user's sessions.
     */
    @GetMapping("/sessions/user/{userId}")
    @Operation(summary = "Get user sessions", description = "Get active sessions for a specific user")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getUserSessions(
            @PathVariable UUID userId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SessionResponse> response = securityService.getUserSessions(
                principal.getOrganizationId(), userId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Terminate a session.
     */
    @PostMapping("/sessions/{sessionId}/terminate")
    @Operation(summary = "Terminate session", description = "Terminate a specific session")
    public ResponseEntity<ApiResponse<Void>> terminateSession(
            @PathVariable String sessionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        securityService.terminateSession(
                principal.getOrganizationId(), sessionId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Session terminated"));
    }

    /**
     * Terminate all sessions for a user.
     */
    @PostMapping("/sessions/terminate-all")
    @Operation(summary = "Terminate all sessions", description = "Terminate all sessions for a user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> terminateAllSessions(
            @RequestParam UUID userId,
            @RequestParam(required = false) String currentSessionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        int count = securityService.terminateAllSessions(
                principal.getOrganizationId(), userId, principal.getUserId(), currentSessionId);
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("terminatedCount", count),
                count + " session(s) terminated"));
    }

    // ==================== SSO Configuration ====================

    /**
     * Get SSO configuration.
     */
    @GetMapping("/sso")
    @Operation(summary = "Get SSO configuration", description = "Get SSO/SAML configuration")
    public ResponseEntity<ApiResponse<SsoConfigResponse>> getSsoConfiguration(
            @AuthenticationPrincipal UserPrincipal principal) {
        SsoConfigResponse response = ssoService.getSsoConfiguration(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update SSO configuration.
     */
    @PutMapping("/sso")
    @Operation(summary = "Update SSO configuration", description = "Update SSO/SAML configuration")
    public ResponseEntity<ApiResponse<SsoConfigResponse>> updateSsoConfiguration(
            @Valid @RequestBody SsoConfigRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        SsoConfigResponse response = ssoService.updateSsoConfiguration(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "SSO configuration updated"));
    }

    /**
     * Test SSO configuration.
     */
    @PostMapping("/sso/test")
    @Operation(summary = "Test SSO configuration", description = "Test SSO login flow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testSsoConfiguration(
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> response = ssoService.testSsoConfiguration(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
