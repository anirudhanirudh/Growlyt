package com.growlyt.module.onboarding.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.onboarding.dto.MarketingAuditResponse;
import com.growlyt.module.onboarding.dto.RunAuditRequest;
import com.growlyt.module.onboarding.service.MarketingAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for marketing audits.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/audits")
@RequiredArgsConstructor
@Tag(name = "Marketing Audits", description = "Website marketing audit APIs")
public class MarketingAuditController {

    private final MarketingAuditService auditService;

    /**
     * Run a marketing audit on a URL.
     */
    @PostMapping
    @Operation(summary = "Run audit", description = "Start a marketing audit on a website URL")
    public ResponseEntity<ApiResponse<MarketingAuditResponse>> runAudit(
            @Valid @RequestBody RunAuditRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        MarketingAuditResponse response = auditService.runAudit(request, principal.getOrganizationId());
        return ResponseEntity.accepted()
                .body(ApiResponse.success(response, "Audit started"));
    }

    /**
     * Get audit by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get audit", description = "Get audit status and results by ID")
    public ResponseEntity<ApiResponse<MarketingAuditResponse>> getAudit(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        MarketingAuditResponse response = auditService.getAudit(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get the latest audit.
     */
    @GetMapping("/latest")
    @Operation(summary = "Get latest audit", description = "Get the most recent audit for the organization")
    public ResponseEntity<ApiResponse<MarketingAuditResponse>> getLatestAudit(
            @AuthenticationPrincipal UserPrincipal principal) {
        MarketingAuditResponse response = auditService.getLatestAudit(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get audit history.
     */
    @GetMapping
    @Operation(summary = "List audits", description = "Get audit history for the organization")
    public ResponseEntity<ApiResponse<PagedResponse<MarketingAuditResponse>>> getAuditHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<MarketingAuditResponse> page = auditService.getAuditHistory(principal.getOrganizationId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(page)));
    }
}
