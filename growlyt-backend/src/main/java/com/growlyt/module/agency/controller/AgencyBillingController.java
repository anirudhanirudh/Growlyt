package com.growlyt.module.agency.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.service.AgencyBillingService;
import com.growlyt.module.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * REST controller for agency billing.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency/billing")
@RequiredArgsConstructor
@Tag(name = "Agency Billing", description = "Agency billing APIs")
public class AgencyBillingController {

    private final AgencyBillingService billingService;

    /**
     * Get billing overview.
     */
    @GetMapping
    @Operation(summary = "Get billing overview", description = "Get agency billing overview and statistics")
    public ResponseEntity<ApiResponse<AgencyBillingService.BillingOverviewResponse>> getBillingOverview(
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyBillingService.BillingOverviewResponse overview = billingService.getBillingOverview(
                principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(overview));
    }

    /**
     * Get billing for a specific month.
     */
    @GetMapping("/{month}")
    @Operation(summary = "Get monthly billing", description = "Get billing details for a specific month")
    public ResponseEntity<ApiResponse<AgencyBillingResponse>> getBilling(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyBillingResponse billing = billingService.getBilling(principal.getOrganizationId(), month);
        return ResponseEntity.ok(ApiResponse.success(billing));
    }

    /**
     * List billing history.
     */
    @GetMapping("/history")
    @Operation(summary = "List billing history", description = "List billing history")
    public ResponseEntity<ApiResponse<PagedResponse<AgencyBillingResponse>>> listBillings(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 12) Pageable pageable) {
        Page<AgencyBillingResponse> billings = billingService.listBillings(
                principal.getOrganizationId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(billings)));
    }

    /**
     * Update client billing configuration.
     */
    @PutMapping("/clients/{id}")
    @Operation(summary = "Update client billing", description = "Update client billing configuration")
    public ResponseEntity<ApiResponse<AgencyClientResponse>> updateClientBilling(
            @PathVariable UUID id,
            @Valid @RequestBody AgencyBillingService.UpdateClientBillingRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyClientResponse response = billingService.updateClientBilling(
                principal.getOrganizationId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Client billing updated"));
    }

    /**
     * Generate billing for a specific month (admin only).
     */
    @PostMapping("/generate")
    @Operation(summary = "Generate monthly billing", description = "Generate billing for a specific month")
    public ResponseEntity<ApiResponse<AgencyBillingResponse>> generateBilling(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @AuthenticationPrincipal UserPrincipal principal) {
        AgencyBillingResponse billing = billingService.generateMonthlyBilling(
                principal.getOrganizationId(), month);
        return ResponseEntity.ok(ApiResponse.success(billing, "Billing generated"));
    }
}
