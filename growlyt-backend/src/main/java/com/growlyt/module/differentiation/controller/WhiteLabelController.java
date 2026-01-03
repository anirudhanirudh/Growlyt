package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.WhiteLabelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for white label configuration.
 * BE-185: White Label Configuration
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency/white-label")
@RequiredArgsConstructor
@Tag(name = "White Label", description = "White label configuration APIs")
public class WhiteLabelController {

    private final WhiteLabelService whiteLabelService;

    /**
     * Get white label configuration.
     */
    @GetMapping
    @Operation(summary = "Get config", description = "Get white label configuration")
    public ResponseEntity<ApiResponse<WhiteLabelConfigResponse>> getConfig(
            @AuthenticationPrincipal UserPrincipal principal) {
        WhiteLabelConfigResponse config = whiteLabelService.getConfig(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(config));
    }

    /**
     * Update white label configuration.
     */
    @PutMapping
    @Operation(summary = "Update config", description = "Update white label configuration")
    public ResponseEntity<ApiResponse<WhiteLabelConfigResponse>> updateConfig(
            @Valid @RequestBody UpdateWhiteLabelConfigRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        WhiteLabelConfigResponse config = whiteLabelService.updateConfig(principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(config, "White label configuration updated"));
    }

    /**
     * Verify custom domain.
     */
    @PostMapping("/verify-domain")
    @Operation(summary = "Verify domain", description = "Verify custom domain ownership")
    public ResponseEntity<ApiResponse<WhiteLabelConfigResponse.DomainVerificationInfo>> verifyDomain(
            @RequestParam String domain,
            @AuthenticationPrincipal UserPrincipal principal) {
        WhiteLabelConfigResponse.DomainVerificationInfo result = whiteLabelService.verifyDomain(
                principal.getUserId(), domain);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
