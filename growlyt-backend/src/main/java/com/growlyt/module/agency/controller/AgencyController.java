package com.growlyt.module.agency.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.service.AgencyService;
import com.growlyt.module.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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
 * REST controller for agency management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency")
@RequiredArgsConstructor
@Tag(name = "Agency", description = "Agency management APIs")
public class AgencyController {

    private final AgencyService agencyService;

    /**
     * Get agency dashboard.
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Get agency dashboard", description = "Get agency dashboard with summary statistics")
    public ResponseEntity<ApiResponse<AgencyDashboardResponse>> getDashboard(
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyDashboardResponse dashboard = agencyService.getDashboard(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    /**
     * List agency clients.
     */
    @GetMapping("/clients")
    @Operation(summary = "List clients", description = "List all clients for the agency")
    public ResponseEntity<ApiResponse<PagedResponse<AgencyClientResponse>>> listClients(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AgencyClientResponse> clients = agencyService.listClients(
                principal.getOrganizationId(), status, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(clients)));
    }

    /**
     * Get client by ID.
     */
    @GetMapping("/clients/{id}")
    @Operation(summary = "Get client", description = "Get client details by ID")
    public ResponseEntity<ApiResponse<AgencyClientResponse>> getClient(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyClientResponse client = agencyService.getClient(principal.getOrganizationId(), id);
        return ResponseEntity.ok(ApiResponse.success(client));
    }

    /**
     * Create a new client.
     */
    @PostMapping("/clients")
    @Operation(summary = "Create client", description = "Create a new agency client")
    public ResponseEntity<ApiResponse<AgencyClientResponse>> createClient(
            @Valid @RequestBody CreateClientRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {
        AgencyClientResponse client = agencyService.createClient(
                principal.getOrganizationId(),
                principal.getUserId(),
                request,
                getClientIp(httpRequest),
                httpRequest.getHeader("User-Agent"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(client, "Client created successfully"));
    }

    /**
     * Update client.
     */
    @PutMapping("/clients/{id}")
    @Operation(summary = "Update client", description = "Update client details")
    public ResponseEntity<ApiResponse<AgencyClientResponse>> updateClient(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateClientRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {
        AgencyClientResponse client = agencyService.updateClient(
                principal.getOrganizationId(), id, request,
                getClientIp(httpRequest), httpRequest.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(client, "Client updated successfully"));
    }

    /**
     * Delete client.
     */
    @DeleteMapping("/clients/{id}")
    @Operation(summary = "Delete client", description = "Delete (soft) an agency client")
    public ResponseEntity<ApiResponse<Void>> deleteClient(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {
        agencyService.deleteClient(
                principal.getOrganizationId(), id, principal.getUserId(),
                getClientIp(httpRequest), httpRequest.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(null, "Client deleted successfully"));
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
