package com.growlyt.module.seo.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.service.Ga4IntegrationService;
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
@RequestMapping("/api/v1/organizations/{organizationId}/integrations/ga4")
@RequiredArgsConstructor
@Tag(name = "GA4 Integration", description = "Google Analytics 4 integration APIs")
public class Ga4IntegrationController {

    private final Ga4IntegrationService ga4Service;

    @PostMapping("/oauth/url")
    @Operation(summary = "Generate OAuth URL for GA4 connection")
    public ResponseEntity<ApiResponse<Map<String, String>>> generateOAuthUrl(
            @PathVariable UUID organizationId,
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody GscOAuthRequest request) {
        return ResponseEntity.ok(ApiResponse.success(ga4Service.generateOAuthUrl(organizationId, userId, request)));
    }

    @PostMapping("/oauth/callback")
    @Operation(summary = "Handle OAuth callback")
    public ResponseEntity<ApiResponse<Ga4ConnectionResponse>> handleOAuthCallback(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GscOAuthCallbackRequest request) {
        return ResponseEntity.ok(ApiResponse.success(ga4Service.handleOAuthCallback(request)));
    }

    @PostMapping("/website/{websiteId}/select-property")
    @Operation(summary = "Select GA4 property")
    public ResponseEntity<ApiResponse<Ga4ConnectionResponse>> selectProperty(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam String propertyId,
            @RequestParam(required = false) String propertyName) {
        return ResponseEntity.ok(ApiResponse.success(ga4Service.selectProperty(websiteId, propertyId, propertyName)));
    }

    @GetMapping("/website/{websiteId}")
    @Operation(summary = "Get GA4 connection status")
    public ResponseEntity<ApiResponse<Ga4ConnectionResponse>> getConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        Ga4ConnectionResponse response = ga4Service.getConnection(websiteId);
        return response != null
                ? ResponseEntity.ok(ApiResponse.success(response))
                : ResponseEntity.notFound().build();
    }

    @GetMapping
    @Operation(summary = "Get all GA4 connections for organization")
    public ResponseEntity<ApiResponse<List<Ga4ConnectionResponse>>> getConnections(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(ga4Service.getConnections(organizationId)));
    }

    @DeleteMapping("/website/{websiteId}")
    @Operation(summary = "Disconnect GA4")
    public ResponseEntity<ApiResponse<Void>> disconnect(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        ga4Service.disconnect(websiteId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/website/{websiteId}/sync")
    @Operation(summary = "Sync traffic data from GA4")
    public ResponseEntity<ApiResponse<Void>> syncData(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        ga4Service.syncTrafficData(websiteId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @GetMapping("/website/{websiteId}/traffic")
    @Operation(summary = "Get GA4 traffic data")
    public ResponseEntity<ApiResponse<Ga4TrafficResponse>> getTraffic(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(ga4Service.getTraffic(websiteId, startDate, endDate)));
    }

    @GetMapping("/website/{websiteId}/properties")
    @Operation(summary = "Get available GA4 properties")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getAvailableProperties(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(ga4Service.getAvailableProperties(websiteId)));
    }
}
