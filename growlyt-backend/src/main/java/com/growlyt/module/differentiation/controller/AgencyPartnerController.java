package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.AgencyPartnerService;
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
 * REST controller for agency partner program.
 * BE-184: Agency Partner Service
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/partner")
@RequiredArgsConstructor
@Tag(name = "Agency Partner", description = "Agency partner program APIs")
public class AgencyPartnerController {

    private final AgencyPartnerService agencyPartnerService;

    /**
     * Submit agency partner application.
     */
    @PostMapping("/apply")
    @Operation(summary = "Apply for partner program", description = "Submit an application to become an agency partner")
    public ResponseEntity<ApiResponse<AgencyPartnerResponse>> submitApplication(
            @Valid @RequestBody AgencyPartnerApplicationRequest request) {
        AgencyPartnerResponse response = agencyPartnerService.submitApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Application submitted successfully"));
    }

    /**
     * Get agency dashboard.
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard", description = "Get agency partner dashboard")
    public ResponseEntity<ApiResponse<AgencyPartnerDashboardResponse>> getDashboard(
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyPartnerDashboardResponse dashboard = agencyPartnerService.getDashboard(principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    /**
     * List clients.
     */
    @GetMapping("/clients")
    @Operation(summary = "List clients", description = "List agency partner clients")
    public ResponseEntity<ApiResponse<PagedResponse<AgencyPartnerClientResponse>>> listClients(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AgencyPartnerClientResponse> clients = agencyPartnerService.listClients(principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(clients)));
    }

    /**
     * Create client.
     */
    @PostMapping("/clients")
    @Operation(summary = "Create client", description = "Create a new agency partner client")
    public ResponseEntity<ApiResponse<AgencyPartnerClientResponse>> createClient(
            @Valid @RequestBody CreateAgencyClientRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyPartnerClientResponse client = agencyPartnerService.createClient(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(client, "Client created successfully"));
    }

    /**
     * Update client.
     */
    @PutMapping("/clients/{clientId}")
    @Operation(summary = "Update client", description = "Update an agency partner client")
    public ResponseEntity<ApiResponse<AgencyPartnerClientResponse>> updateClient(
            @PathVariable UUID clientId,
            @Valid @RequestBody UpdateAgencyClientRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyPartnerClientResponse client = agencyPartnerService.updateClient(principal.getUserId(), clientId, request);
        return ResponseEntity.ok(ApiResponse.success(client, "Client updated successfully"));
    }

    /**
     * Delete client.
     */
    @DeleteMapping("/clients/{clientId}")
    @Operation(summary = "Delete client", description = "Delete an agency partner client")
    public ResponseEntity<ApiResponse<Void>> deleteClient(
            @PathVariable UUID clientId,
            @AuthenticationPrincipal UserPrincipal principal) {
        agencyPartnerService.deleteClient(principal.getUserId(), clientId);
        return ResponseEntity.ok(ApiResponse.success(null, "Client deleted successfully"));
    }

    /**
     * Get commission history.
     */
    @GetMapping("/commissions")
    @Operation(summary = "Get commissions", description = "Get commission history")
    public ResponseEntity<ApiResponse<PagedResponse<AgencyPartnerCommissionResponse>>> getCommissions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AgencyPartnerCommissionResponse> commissions = agencyPartnerService.getCommissions(
                principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(commissions)));
    }
}
