package com.growlyt.module.enterprise.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.service.TeamManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for team management APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/team")
@RequiredArgsConstructor
@Tag(name = "Team Management", description = "Team member management APIs")
public class TeamController {

    private final TeamManagementService teamService;

    /**
     * Get team members with pending invitations.
     */
    @GetMapping("/members")
    @Operation(summary = "List team members", description = "Get all team members and pending invitations")
    public ResponseEntity<ApiResponse<TeamMembersListResponse>> getTeamMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        TeamMembersListResponse response = teamService.getTeamMembers(
                principal.getOrganizationId(), principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get single team member.
     */
    @GetMapping("/members/{id}")
    @Operation(summary = "Get team member", description = "Get team member details")
    public ResponseEntity<ApiResponse<TeamMemberResponse>> getTeamMember(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        TeamMemberResponse response = teamService.getTeamMember(
                principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Invite a new team member.
     */
    @PostMapping("/members")
    @Operation(summary = "Invite member", description = "Send invitation to join the team")
    public ResponseEntity<ApiResponse<InvitationResponse>> inviteMember(
            @Valid @RequestBody InviteMemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        InvitationResponse response = teamService.inviteMember(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Invitation sent successfully"));
    }

    /**
     * Update team member.
     */
    @PutMapping("/members/{id}")
    @Operation(summary = "Update member", description = "Update team member role")
    public ResponseEntity<ApiResponse<TeamMemberResponse>> updateMember(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TeamMemberResponse response = teamService.updateMember(
                principal.getOrganizationId(), id, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Member updated successfully"));
    }

    /**
     * Remove team member.
     */
    @DeleteMapping("/members/{id}")
    @Operation(summary = "Remove member", description = "Remove team member from organization")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        teamService.removeMember(principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Member removed successfully"));
    }

    /**
     * Resend invitation.
     */
    @PostMapping("/invitations/{id}/resend")
    @Operation(summary = "Resend invitation", description = "Resend invitation email")
    public ResponseEntity<ApiResponse<InvitationResponse>> resendInvitation(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        InvitationResponse response = teamService.resendInvitation(
                principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Invitation resent successfully"));
    }

    /**
     * Revoke invitation.
     */
    @PostMapping("/invitations/{id}/revoke")
    @Operation(summary = "Revoke invitation", description = "Revoke pending invitation")
    public ResponseEntity<ApiResponse<Void>> revokeInvitation(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        teamService.revokeInvitation(principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Invitation revoked"));
    }
}
