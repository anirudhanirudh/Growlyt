package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.AiProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/providers")
@RequiredArgsConstructor
@Tag(name = "AI Video Providers", description = "AI provider configuration and management")
public class AiProviderController {

    private final AiProviderService providerService;

    @GetMapping
    @Operation(summary = "List configured providers",
            description = "Get all AI providers configured for the organization")
    public ResponseEntity<ApiResponse<List<AiProviderResponse>>> getProviders(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(providerService.getProviders(organizationId)));
    }

    @GetMapping("/type/{providerType}")
    @Operation(summary = "List providers by type",
            description = "Get providers of a specific type (AVATAR, TTS, STT, LLM, LIPSYNC)")
    public ResponseEntity<ApiResponse<List<AiProviderResponse>>> getProvidersByType(
            @PathVariable UUID organizationId,
            @PathVariable String providerType) {
        return ResponseEntity.ok(ApiResponse.success(
                providerService.getProvidersByType(organizationId, providerType)));
    }

    @GetMapping("/available")
    @Operation(summary = "List all available providers",
            description = "Get all supported AI providers that can be configured")
    public ResponseEntity<ApiResponse<List<AiProviderService.AvailableProviderResponse>>> getAvailableProviders(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(providerService.getAvailableProviders()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get provider details")
    public ResponseEntity<ApiResponse<AiProviderResponse>> getProvider(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(providerService.getProvider(id, organizationId)));
    }

    @PostMapping
    @Operation(summary = "Configure a provider",
            description = "Configure API keys, endpoints, and settings for an AI provider")
    public ResponseEntity<ApiResponse<AiProviderResponse>> configureProvider(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ConfigureProviderRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                providerService.configureProvider(organizationId, request)));
    }

    @PostMapping("/{id}/test")
    @Operation(summary = "Test provider connection",
            description = "Test connectivity and verify API credentials for a provider")
    public ResponseEntity<ApiResponse<AiProviderService.TestProviderResponse>> testProvider(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(providerService.testProvider(id, organizationId)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete provider configuration")
    public ResponseEntity<ApiResponse<Void>> deleteProvider(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        providerService.deleteProvider(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @GetMapping("/usage")
    @Operation(summary = "Get usage statistics",
            description = "Get provider usage and cost statistics for the current period")
    public ResponseEntity<ApiResponse<ProviderUsageResponse>> getUsageStatistics(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(ApiResponse.success(
                providerService.getUsageStatistics(organizationId, period)));
    }
}
