package com.growlyt.module.organization.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.organization.dto.*;
import com.growlyt.module.organization.service.OrganizationService;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for organization management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization management APIs")
public class OrganizationController {

    private final OrganizationService organizationService;

    /**
     * List user's organizations.
     */
    @GetMapping
    @Operation(summary = "List organizations", description = "Get all organizations the user belongs to")
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> listOrganizations(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<OrganizationResponse> response = organizationService.getUserOrganizations(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get organization by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get organization", description = "Get organization details by ID")
    public ResponseEntity<ApiResponse<OrganizationResponse>> getOrganization(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        OrganizationResponse response = organizationService.getOrganization(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create new organization.
     */
    @PostMapping
    @Operation(summary = "Create organization", description = "Create a new organization")
    public ResponseEntity<ApiResponse<OrganizationResponse>> createOrganization(
            @Valid @RequestBody CreateOrganizationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        OrganizationResponse response = organizationService.createOrganization(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Organization created successfully"));
    }

    /**
     * Update organization.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update organization", description = "Update organization details")
    public ResponseEntity<ApiResponse<OrganizationResponse>> updateOrganization(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrganizationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        OrganizationResponse response = organizationService.updateOrganization(id, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Organization updated successfully"));
    }

    /**
     * Delete organization.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete organization", description = "Delete an organization")
    public ResponseEntity<ApiResponse<Void>> deleteOrganization(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.deleteOrganization(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Organization deleted successfully"));
    }

    /**
     * Switch active organization.
     */
    @PostMapping("/{id}/switch")
    @Operation(summary = "Switch organization", description = "Switch user's active organization")
    public ResponseEntity<ApiResponse<Map<String, Object>>> switchOrganization(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> response = organizationService.switchOrganization(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get organization members.
     */
    @GetMapping("/{id}/members")
    @Operation(summary = "List members", description = "Get organization members")
    public ResponseEntity<ApiResponse<PagedResponse<OrganizationMemberResponse>>> getMembers(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrganizationMemberResponse> page = organizationService.getMembers(id, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }

    /**
     * Invite member to organization.
     */
    @PostMapping("/{id}/members")
    @Operation(summary = "Invite member", description = "Invite a user to join the organization")
    public ResponseEntity<ApiResponse<InvitationResponse>> inviteMember(
            @PathVariable UUID id,
            @Valid @RequestBody InviteMemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        InvitationResponse response = organizationService.inviteMember(id, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Invitation sent successfully"));
    }

    /**
     * Update member role.
     */
    @PutMapping("/{id}/members/{userId}")
    @Operation(summary = "Update member role", description = "Update a member's role in the organization")
    public ResponseEntity<ApiResponse<OrganizationMemberResponse>> updateMemberRole(
            @PathVariable UUID id,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateMemberRoleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        OrganizationMemberResponse response = organizationService.updateMemberRole(
                id, userId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Member role updated successfully"));
    }

    /**
     * Remove member from organization.
     */
    @DeleteMapping("/{id}/members/{userId}")
    @Operation(summary = "Remove member", description = "Remove a member from the organization")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable UUID id,
            @PathVariable UUID userId,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.removeMember(id, userId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Member removed successfully"));
    }

    /**
     * Get available roles.
     */
    @GetMapping("/{id}/roles")
    @Operation(summary = "List roles", description = "Get available roles for the organization")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getRoles(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<RoleResponse> response = organizationService.getRoles(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get pending invitations.
     */
    @GetMapping("/{id}/invitations")
    @Operation(summary = "List invitations", description = "Get pending invitations for the organization")
    public ResponseEntity<ApiResponse<List<InvitationResponse>>> getInvitations(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<InvitationResponse> response = organizationService.getPendingInvitations(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Cancel invitation.
     */
    @DeleteMapping("/{id}/invitations/{invitationId}")
    @Operation(summary = "Cancel invitation", description = "Cancel a pending invitation")
    public ResponseEntity<ApiResponse<Void>> cancelInvitation(
            @PathVariable UUID id,
            @PathVariable UUID invitationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        organizationService.cancelInvitation(id, invitationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Invitation canceled"));
    }
}
