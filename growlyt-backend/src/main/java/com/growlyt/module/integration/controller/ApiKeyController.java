package com.growlyt.module.integration.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.service.ApiKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for API key management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/api-keys")
@RequiredArgsConstructor
@Tag(name = "API Keys", description = "API key management APIs")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    /**
     * List API keys.
     */
    @GetMapping
    @Operation(summary = "List API keys", description = "Get all API keys for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<ApiKeyResponse>>> listApiKeys(
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ApiKeyResponse> page = apiKeyService.listApiKeys(organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Get API key by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get API key", description = "Get API key details by ID")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> getApiKey(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ApiKeyResponse response = apiKeyService.getApiKey(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create API key.
     */
    @PostMapping
    @Operation(summary = "Create API key", description = "Create a new API key")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> createApiKey(
            @RequestParam UUID organizationId,
            @Valid @RequestBody CreateApiKeyRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ApiKeyResponse response = apiKeyService.createApiKey(organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "API key created successfully"));
    }

    /**
     * Rotate API key.
     */
    @PostMapping("/{id}/rotate")
    @Operation(summary = "Rotate API key", description = "Generate a new key value while keeping settings")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> rotateApiKey(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ApiKeyResponse response = apiKeyService.rotateApiKey(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "API key rotated successfully"));
    }

    /**
     * Revoke API key.
     */
    @PostMapping("/{id}/revoke")
    @Operation(summary = "Revoke API key", description = "Deactivate an API key")
    public ResponseEntity<ApiResponse<Void>> revokeApiKey(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        apiKeyService.revokeApiKey(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("API key revoked successfully"));
    }

    /**
     * Delete API key.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete API key", description = "Permanently delete an API key")
    public ResponseEntity<ApiResponse<Void>> deleteApiKey(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        apiKeyService.deleteApiKey(id, organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("API key deleted successfully"));
    }

    /**
     * Get API key usage statistics.
     */
    @GetMapping("/{id}/usage")
    @Operation(summary = "Get API key usage", description = "Get usage statistics for an API key")
    public ResponseEntity<ApiResponse<ApiKeyUsageResponse>> getUsageStats(
            @PathVariable UUID id,
            @RequestParam UUID organizationId,
            @RequestParam(defaultValue = "30") int days,
            @AuthenticationPrincipal UserPrincipal principal) {
        ApiKeyUsageResponse response = apiKeyService.getUsageStats(id, organizationId, principal.getUserId(), days);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
