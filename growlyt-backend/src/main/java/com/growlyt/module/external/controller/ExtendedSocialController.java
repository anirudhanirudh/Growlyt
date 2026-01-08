package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.ExtendedSocialAccountDto;
import com.growlyt.module.external.service.ExtendedSocialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Extended Social Platforms (BE-345).
 * Handles YouTube, TikTok, Pinterest, and Threads connections.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/extended")
@RequiredArgsConstructor
@Tag(name = "Extended Social Platforms", description = "YouTube, TikTok, Pinterest, and Threads account management")
public class ExtendedSocialController {

    private final ExtendedSocialService extendedSocialService;

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "List extended social accounts", description = "Get all connected extended social accounts")
    public ResponseEntity<List<ExtendedSocialAccountDto.Response>> getAccounts(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {

        List<ExtendedSocialAccountDto.Response> accounts;

        if (platform != null) {
            accounts = extendedSocialService.getAccountsByPlatform(organizationId, platform);
        } else if (activeOnly) {
            accounts = extendedSocialService.getActiveAccounts(organizationId);
        } else {
            accounts = extendedSocialService.getAccounts(organizationId);
        }

        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get accounts summary", description = "Get summary of extended social accounts")
    public ResponseEntity<ExtendedSocialAccountDto.AccountsSummary> getAccountsSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(extendedSocialService.getAccountsSummary(organizationId));
    }

    @GetMapping("/{accountId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get account details", description = "Get details of a specific extended social account")
    public ResponseEntity<ExtendedSocialAccountDto.Response> getAccount(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(extendedSocialService.getAccount(organizationId, accountId));
    }

    @PostMapping("/connect/{platform}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Initiate platform connection", description = "Start OAuth flow to connect a platform")
    public ResponseEntity<ExtendedSocialAccountDto.AuthorizationUrl> initiateConnection(
            @PathVariable UUID organizationId,
            @PathVariable String platform,
            @Valid @RequestBody ExtendedSocialAccountDto.ConnectRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(
                extendedSocialService.initiateConnection(organizationId, platform, request, userId));
    }

    @GetMapping("/callback/{platform}")
    @Operation(summary = "OAuth callback", description = "Handle OAuth callback from platform")
    public ResponseEntity<ExtendedSocialAccountDto.Response> handleCallback(
            @PathVariable UUID organizationId,
            @PathVariable String platform,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            @RequestParam(name = "error_description", required = false) String errorDescription) {

        ExtendedSocialAccountDto.OAuthCallbackRequest callbackRequest =
                ExtendedSocialAccountDto.OAuthCallbackRequest.builder()
                        .code(code)
                        .state(state)
                        .error(error)
                        .errorDescription(errorDescription)
                        .build();

        return ResponseEntity.ok(extendedSocialService.handleCallback(platform, callbackRequest));
    }

    @PostMapping("/{accountId}/disconnect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Disconnect account", description = "Disconnect an extended social account")
    public ResponseEntity<ExtendedSocialAccountDto.DisconnectResponse> disconnectAccount(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(extendedSocialService.disconnectAccount(organizationId, accountId));
    }

    @PostMapping("/{accountId}/refresh")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Refresh account stats", description = "Refresh statistics for an account")
    public ResponseEntity<ExtendedSocialAccountDto.RefreshStatsResponse> refreshStats(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(extendedSocialService.refreshAccountStats(organizationId, accountId));
    }

    @PostMapping("/{accountId}/verify")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Verify connection", description = "Verify that the account connection is still valid")
    public ResponseEntity<VerificationResponse> verifyConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        boolean valid = extendedSocialService.verifyConnection(organizationId, accountId);
        return ResponseEntity.ok(new VerificationResponse(accountId, valid));
    }

    /**
     * Simple response for verification.
     */
    public record VerificationResponse(UUID accountId, boolean valid) {}
}
