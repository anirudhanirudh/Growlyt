package com.growlyt.module.organization.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.organization.service.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for invitation operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/invitations")
@RequiredArgsConstructor
@Tag(name = "Invitations", description = "Organization invitation APIs")
public class InvitationController {

    private final OrganizationService organizationService;

    /**
     * Accept an invitation.
     */
    @PostMapping("/{token}/accept")
    @Operation(summary = "Accept invitation", description = "Accept an organization invitation")
    public ResponseEntity<ApiResponse<Map<String, Object>>> acceptInvitation(
            @PathVariable String token,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> response = organizationService.acceptInvitation(token, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
