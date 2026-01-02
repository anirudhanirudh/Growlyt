package com.growlyt.module.agency.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.service.WhiteLabelService;
import com.growlyt.module.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for white-label configuration.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency/white-label")
@RequiredArgsConstructor
@Tag(name = "Agency White-Label", description = "White-label configuration APIs")
public class WhiteLabelController {

    private final WhiteLabelService whiteLabelService;

    /**
     * Get white-label settings.
     */
    @GetMapping
    @Operation(summary = "Get settings", description = "Get white-label configuration settings")
    public ResponseEntity<ApiResponse<WhiteLabelSettingsResponse>> getSettings(
            @AuthenticationPrincipal UserPrincipal principal) {
        WhiteLabelSettingsResponse settings = whiteLabelService.getSettings(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(settings));
    }

    /**
     * Update white-label settings.
     */
    @PutMapping
    @Operation(summary = "Update settings", description = "Update white-label configuration settings")
    public ResponseEntity<ApiResponse<WhiteLabelSettingsResponse>> updateSettings(
            @Valid @RequestBody UpdateWhiteLabelRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        WhiteLabelSettingsResponse settings = whiteLabelService.updateSettings(
                principal.getOrganizationId(), request);
        return ResponseEntity.ok(ApiResponse.success(settings, "Settings updated successfully"));
    }

    /**
     * Verify domain configuration.
     */
    @PostMapping("/verify-domain")
    @Operation(summary = "Verify domain", description = "Verify DNS configuration for custom domain")
    public ResponseEntity<ApiResponse<DomainVerificationResponse>> verifyDomain(
            @Valid @RequestBody VerifyDomainRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        DomainVerificationResponse response = whiteLabelService.verifyDomain(
                principal.getOrganizationId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
