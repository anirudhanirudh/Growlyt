package com.growlyt.module.enterprise.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.service.GdprService;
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
 * REST controller for GDPR compliance APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/compliance/gdpr")
@RequiredArgsConstructor
@Tag(name = "GDPR Compliance", description = "GDPR compliance management APIs")
public class ComplianceController {

    private final GdprService gdprService;

    /**
     * Get GDPR dashboard.
     */
    @GetMapping
    @Operation(summary = "Get GDPR dashboard", description = "Get GDPR compliance dashboard with statistics")
    public ResponseEntity<ApiResponse<GdprDashboardResponse>> getDashboard(
            @AuthenticationPrincipal UserPrincipal principal) {
        GdprDashboardResponse response = gdprService.getDashboard(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get GDPR requests.
     */
    @GetMapping("/requests")
    @Operation(summary = "Get GDPR requests", description = "Get data subject requests")
    public ResponseEntity<ApiResponse<PagedResponse<GdprRequestResponse>>> getRequests(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable pageable) {
        PagedResponse<GdprRequestResponse> response = gdprService.getRequests(
                principal.getOrganizationId(), principal.getUserId(), status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create data export request.
     */
    @PostMapping("/export")
    @Operation(summary = "Create export request", description = "Create a data export request for a subject")
    public ResponseEntity<ApiResponse<GdprRequestResponse>> createExportRequest(
            @Valid @RequestBody GdprExportRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        GdprRequestResponse response = gdprService.createExportRequest(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Export request created"));
    }

    /**
     * Create data deletion request.
     */
    @PostMapping("/delete")
    @Operation(summary = "Create delete request", description = "Create a data deletion request for a subject")
    public ResponseEntity<ApiResponse<GdprRequestResponse>> createDeleteRequest(
            @Valid @RequestBody GdprDeleteRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        GdprRequestResponse response = gdprService.createDeleteRequest(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Deletion request created"));
    }

    /**
     * Update GDPR request status.
     */
    @PutMapping("/requests/{id}")
    @Operation(summary = "Update request", description = "Update GDPR request status")
    public ResponseEntity<ApiResponse<GdprRequestResponse>> updateRequest(
            @PathVariable UUID id,
            @RequestParam String status,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal UserPrincipal principal) {
        GdprRequestResponse response = gdprService.updateRequest(
                principal.getOrganizationId(), id, status, notes, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Request updated"));
    }
}
