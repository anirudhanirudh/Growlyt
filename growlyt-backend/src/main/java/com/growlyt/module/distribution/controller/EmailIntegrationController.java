package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.EmailIntegrationDto;
import com.growlyt.module.distribution.service.EmailIntegrationService;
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
 * REST Controller for Email Marketing Integration (BE-194).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/email")
@RequiredArgsConstructor
@Tag(name = "Email Integration", description = "Email marketing platform integration and management")
public class EmailIntegrationController {

    private final EmailIntegrationService emailIntegrationService;

    @GetMapping("/integrations")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get email integrations", description = "Get all email marketing integrations")
    public ResponseEntity<List<EmailIntegrationDto.Response>> getIntegrations(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(emailIntegrationService.getIntegrations(organizationId));
    }

    @GetMapping("/integrations/active")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get active integrations", description = "Get only active email integrations")
    public ResponseEntity<List<EmailIntegrationDto.Response>> getActiveIntegrations(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(emailIntegrationService.getActiveIntegrations(organizationId));
    }

    @GetMapping("/integrations/{integrationId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get integration by ID", description = "Get a specific email integration")
    public ResponseEntity<EmailIntegrationDto.Response> getIntegration(
            @PathVariable UUID organizationId,
            @PathVariable UUID integrationId) {
        return ResponseEntity.ok(emailIntegrationService.getIntegration(organizationId, integrationId));
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get integration summary", description = "Get summary of all email integrations")
    public ResponseEntity<EmailIntegrationDto.IntegrationSummary> getSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(emailIntegrationService.getSummary(organizationId));
    }

    @GetMapping("/platforms")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get available platforms", description = "Get list of available email platforms")
    public ResponseEntity<List<EmailIntegrationDto.PlatformInfo>> getAvailablePlatforms(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(emailIntegrationService.getAvailablePlatforms());
    }

    @PostMapping("/connect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Connect email platform", description = "Connect to an email marketing platform")
    public ResponseEntity<EmailIntegrationDto.Response> connectPlatform(
            @PathVariable UUID organizationId,
            @Valid @RequestBody EmailIntegrationDto.ConnectRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(emailIntegrationService.connectPlatform(organizationId, request, userId));
    }

    @PutMapping("/integrations/{integrationId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update integration", description = "Update email integration settings")
    public ResponseEntity<EmailIntegrationDto.Response> updateIntegration(
            @PathVariable UUID organizationId,
            @PathVariable UUID integrationId,
            @Valid @RequestBody EmailIntegrationDto.UpdateRequest request) {
        return ResponseEntity.ok(emailIntegrationService.updateIntegration(organizationId, integrationId, request));
    }

    @DeleteMapping("/integrations/{integrationId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Disconnect platform", description = "Disconnect an email marketing platform")
    public ResponseEntity<Void> disconnectPlatform(
            @PathVariable UUID organizationId,
            @PathVariable UUID integrationId) {
        emailIntegrationService.disconnectPlatform(organizationId, integrationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/integrations/{integrationId}/sync")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Sync lists", description = "Sync mailing lists from the platform")
    public ResponseEntity<EmailIntegrationDto.Response> syncLists(
            @PathVariable UUID organizationId,
            @PathVariable UUID integrationId) {
        return ResponseEntity.ok(emailIntegrationService.syncLists(organizationId, integrationId));
    }
}
