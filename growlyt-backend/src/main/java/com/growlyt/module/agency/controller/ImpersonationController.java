package com.growlyt.module.agency.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.agency.dto.ImpersonationResponse;
import com.growlyt.module.agency.service.ImpersonationService;
import com.growlyt.module.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * REST controller for client impersonation.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency")
@RequiredArgsConstructor
@Tag(name = "Agency Impersonation", description = "Client impersonation APIs")
public class ImpersonationController {

    private final ImpersonationService impersonationService;

    /**
     * Start impersonating a client.
     */
    @PostMapping("/clients/{id}/impersonate")
    @Operation(summary = "Start impersonation", description = "Start impersonating a client account")
    public ResponseEntity<ApiResponse<ImpersonationResponse>> startImpersonation(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest request) {
        ImpersonationResponse response = impersonationService.startImpersonation(
                principal.getOrganizationId(),
                id,
                principal.getUserId(),
                getClientIp(request),
                request.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(response, "Impersonation started"));
    }

    /**
     * Exit impersonation session.
     */
    @PostMapping("/impersonation/exit")
    @Operation(summary = "Exit impersonation", description = "Exit current impersonation session")
    public ResponseEntity<ApiResponse<Void>> exitImpersonation(
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest request) {
        impersonationService.exitImpersonation(
                principal.getUserId(),
                getClientIp(request),
                request.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(null, "Impersonation ended"));
    }

    /**
     * Get current impersonation status.
     */
    @GetMapping("/impersonation/status")
    @Operation(summary = "Get impersonation status", description = "Get current impersonation session status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getImpersonationStatus(
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> status = impersonationService.getImpersonationInfo(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(status));
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
