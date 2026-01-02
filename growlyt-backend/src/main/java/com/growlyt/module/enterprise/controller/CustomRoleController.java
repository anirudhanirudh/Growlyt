package com.growlyt.module.enterprise.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.service.CustomRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for custom role management APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/team/roles")
@RequiredArgsConstructor
@Tag(name = "Custom Roles", description = "Custom role management APIs")
public class CustomRoleController {

    private final CustomRoleService customRoleService;

    /**
     * Get all custom roles.
     */
    @GetMapping
    @Operation(summary = "List custom roles", description = "Get all custom roles for organization")
    public ResponseEntity<ApiResponse<List<CustomRoleResponse>>> getCustomRoles(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<CustomRoleResponse> response = customRoleService.getCustomRoles(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get custom role by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get custom role", description = "Get custom role details")
    public ResponseEntity<ApiResponse<CustomRoleResponse>> getCustomRole(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        CustomRoleResponse response = customRoleService.getCustomRole(
                principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create custom role.
     */
    @PostMapping
    @Operation(summary = "Create custom role", description = "Create a new custom role")
    public ResponseEntity<ApiResponse<CustomRoleResponse>> createCustomRole(
            @Valid @RequestBody CustomRoleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        CustomRoleResponse response = customRoleService.createCustomRole(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Custom role created successfully"));
    }

    /**
     * Update custom role.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update custom role", description = "Update custom role details and permissions")
    public ResponseEntity<ApiResponse<CustomRoleResponse>> updateCustomRole(
            @PathVariable UUID id,
            @Valid @RequestBody CustomRoleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        CustomRoleResponse response = customRoleService.updateCustomRole(
                principal.getOrganizationId(), id, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Custom role updated successfully"));
    }

    /**
     * Delete custom role.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete custom role", description = "Delete a custom role")
    public ResponseEntity<ApiResponse<Void>> deleteCustomRole(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        customRoleService.deleteCustomRole(principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Custom role deleted successfully"));
    }

    /**
     * Get available permissions.
     */
    @GetMapping("/permissions")
    @Operation(summary = "List permissions", description = "Get all available permissions by category")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getPermissions(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<PermissionResponse> response = customRoleService.getPermissions(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
