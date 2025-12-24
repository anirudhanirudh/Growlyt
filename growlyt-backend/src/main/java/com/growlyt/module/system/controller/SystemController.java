package com.growlyt.module.system.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.system.dto.SystemStatusResponse;
import com.growlyt.module.system.service.SystemStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for system status and health information.
 */
@RestController
@RequestMapping("/api/v1/system")
@RequiredArgsConstructor
@Tag(name = "System", description = "System status and information endpoints")
public class SystemController {

    private final SystemStatusService systemStatusService;

    /**
     * Get application version information.
     * Public endpoint for frontend version checking.
     */
    @GetMapping("/version")
    @Operation(
            summary = "Get version information",
            description = "Returns application version and environment information"
    )
    public ResponseEntity<ApiResponse<Map<String, String>>> getVersion() {
        Map<String, String> versionInfo = systemStatusService.getVersionInfo();
        return ResponseEntity.ok(ApiResponse.success(versionInfo));
    }

    /**
     * Get detailed system status.
     * Requires admin authentication.
     */
    @GetMapping("/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OWNER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get system status",
            description = "Returns detailed system status including component health and metrics. Requires admin role."
    )
    public ResponseEntity<ApiResponse<SystemStatusResponse>> getSystemStatus() {
        SystemStatusResponse status = systemStatusService.getSystemStatus();
        return ResponseEntity.ok(ApiResponse.success(status));
    }

    /**
     * Simple ping endpoint for basic connectivity check.
     */
    @GetMapping("/ping")
    @Operation(
            summary = "Ping",
            description = "Simple endpoint to check if the API is responding"
    )
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "timestamp", java.time.Instant.now().toString()
        ));
    }
}
