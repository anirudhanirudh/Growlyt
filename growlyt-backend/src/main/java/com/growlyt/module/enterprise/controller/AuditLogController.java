package com.growlyt.module.enterprise.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.service.EnterpriseAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for audit log APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/audit-log")
@RequiredArgsConstructor
@Tag(name = "Audit Log", description = "Audit log viewing and export APIs")
public class AuditLogController {

    private final EnterpriseAuditService auditService;

    /**
     * Get audit logs with filters.
     */
    @GetMapping
    @Operation(summary = "Get audit logs", description = "Get audit logs with optional filters")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getAuditLogs(
            @AuthenticationPrincipal UserPrincipal principal,
            @ModelAttribute AuditLogFilterRequest filters,
            @PageableDefault(size = 20) Pageable pageable) {
        PagedResponse<AuditLogResponse> response = auditService.getAuditLogs(
                principal.getOrganizationId(), principal.getUserId(), filters, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get available filter options.
     */
    @GetMapping("/filters")
    @Operation(summary = "Get filter options", description = "Get available actions and resource types for filtering")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> getFilterOptions(
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, List<String>> response = auditService.getAuditLogFilters(
                principal.getOrganizationId(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Export audit logs.
     */
    @PostMapping("/export")
    @Operation(summary = "Export audit logs", description = "Export audit logs to CSV or JSON")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportAuditLogs(
            @Valid @RequestBody AuditLogExportRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> response = auditService.exportAuditLogs(
                principal.getOrganizationId(), principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update retention settings.
     */
    @PutMapping("/retention")
    @Operation(summary = "Update retention", description = "Update audit log retention settings")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRetention(
            @Valid @RequestBody RetentionSettingsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> response = auditService.updateRetentionSettings(
                principal.getOrganizationId(), principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
