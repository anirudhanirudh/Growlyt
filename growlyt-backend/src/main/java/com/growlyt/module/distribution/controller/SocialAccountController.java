package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.SocialAccountDto;
import com.growlyt.module.distribution.service.SocialAccountService;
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
 * REST Controller for Social Account Integration (BE-190).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/social-accounts")
@RequiredArgsConstructor
@Tag(name = "Social Accounts", description = "Social media account integration and management")
public class SocialAccountController {

    private final SocialAccountService socialAccountService;

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get all social accounts", description = "Retrieve all connected social media accounts")
    public ResponseEntity<List<SocialAccountDto.Response>> getAccounts(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(socialAccountService.getAccounts(organizationId));
    }

    @GetMapping("/active")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get active social accounts", description = "Retrieve only active social media accounts")
    public ResponseEntity<List<SocialAccountDto.Response>> getActiveAccounts(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(socialAccountService.getActiveAccounts(organizationId));
    }

    @GetMapping("/{accountId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get social account by ID", description = "Retrieve a specific social media account")
    public ResponseEntity<SocialAccountDto.Response> getAccount(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(socialAccountService.getAccount(organizationId, accountId));
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get accounts summary", description = "Get summary of connected accounts by platform")
    public ResponseEntity<SocialAccountDto.AccountsSummary> getAccountsSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(socialAccountService.getAccountsSummary(organizationId));
    }

    @PostMapping("/oauth/initiate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Initiate OAuth flow", description = "Start OAuth authorization for a social platform")
    public ResponseEntity<SocialAccountDto.OAuthInitResponse> initiateOAuth(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SocialAccountDto.OAuthInitRequest request) {
        return ResponseEntity.ok(socialAccountService.initiateOAuth(organizationId, request));
    }

    @PostMapping("/oauth/callback")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Complete OAuth flow", description = "Complete OAuth authorization with callback code")
    public ResponseEntity<SocialAccountDto.Response> completeOAuth(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SocialAccountDto.OAuthCallbackRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(socialAccountService.completeOAuth(organizationId, request, userId));
    }

    @PutMapping("/{accountId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update social account", description = "Update social account settings")
    public ResponseEntity<SocialAccountDto.Response> updateAccount(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId,
            @Valid @RequestBody SocialAccountDto.UpdateRequest request) {
        return ResponseEntity.ok(socialAccountService.updateAccount(organizationId, accountId, request));
    }

    @PostMapping("/{accountId}/refresh-token")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Refresh access token", description = "Manually refresh the access token for an account")
    public ResponseEntity<SocialAccountDto.TokenRefreshResponse> refreshToken(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(socialAccountService.refreshToken(organizationId, accountId));
    }

    @DeleteMapping("/{accountId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Disconnect social account", description = "Disconnect and remove a social media account")
    public ResponseEntity<Void> disconnectAccount(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        socialAccountService.disconnectAccount(organizationId, accountId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{accountId}/health")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Check account health", description = "Verify account connection and token validity")
    public ResponseEntity<SocialAccountDto.AccountHealth> checkAccountHealth(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(socialAccountService.checkAccountHealth(organizationId, accountId));
    }
}
