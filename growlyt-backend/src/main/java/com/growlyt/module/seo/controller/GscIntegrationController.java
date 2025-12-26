package com.growlyt.module.seo.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.service.GscIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/integrations/gsc")
@RequiredArgsConstructor
@Tag(name = "GSC Integration", description = "Google Search Console integration APIs")
public class GscIntegrationController {

    private final GscIntegrationService gscService;

    @PostMapping("/oauth/url")
    @Operation(summary = "Generate OAuth URL for GSC connection")
    public ResponseEntity<ApiResponse<Map<String, String>>> generateOAuthUrl(
            @PathVariable UUID organizationId,
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody GscOAuthRequest request) {
        return ResponseEntity.ok(ApiResponse.success(gscService.generateOAuthUrl(organizationId, userId, request)));
    }

    @PostMapping("/oauth/callback")
    @Operation(summary = "Handle OAuth callback")
    public ResponseEntity<ApiResponse<GscConnectionResponse>> handleOAuthCallback(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GscOAuthCallbackRequest request) {
        return ResponseEntity.ok(ApiResponse.success(gscService.handleOAuthCallback(request)));
    }

    @PostMapping("/website/{websiteId}/select-property")
    @Operation(summary = "Select GSC property")
    public ResponseEntity<ApiResponse<GscConnectionResponse>> selectProperty(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody SelectGscPropertyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(gscService.selectProperty(websiteId, request)));
    }

    @GetMapping("/website/{websiteId}")
    @Operation(summary = "Get GSC connection status")
    public ResponseEntity<ApiResponse<GscConnectionResponse>> getConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        GscConnectionResponse response = gscService.getConnection(websiteId);
        return response != null
                ? ResponseEntity.ok(ApiResponse.success(response))
                : ResponseEntity.notFound().build();
    }

    @GetMapping
    @Operation(summary = "Get all GSC connections for organization")
    public ResponseEntity<ApiResponse<List<GscConnectionResponse>>> getConnections(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(gscService.getConnections(organizationId)));
    }

    @DeleteMapping("/website/{websiteId}")
    @Operation(summary = "Disconnect GSC")
    public ResponseEntity<ApiResponse<Void>> disconnect(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        gscService.disconnect(websiteId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/website/{websiteId}/sync")
    @Operation(summary = "Sync performance data from GSC")
    public ResponseEntity<ApiResponse<Void>> syncData(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        gscService.syncPerformanceData(websiteId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @GetMapping("/website/{websiteId}/performance")
    @Operation(summary = "Get GSC performance data")
    public ResponseEntity<ApiResponse<GscPerformanceResponse>> getPerformance(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(gscService.getPerformance(websiteId, startDate, endDate)));
    }

    @GetMapping("/website/{websiteId}/properties")
    @Operation(summary = "Get available GSC properties")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getAvailableProperties(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(gscService.getAvailableProperties(websiteId)));
    }
}
