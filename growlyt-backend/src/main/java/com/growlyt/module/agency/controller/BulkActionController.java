package com.growlyt.module.agency.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.service.BulkActionService;
import com.growlyt.module.auth.security.UserPrincipal;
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
 * REST controller for bulk operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency/bulk-action")
@RequiredArgsConstructor
@Tag(name = "Agency Bulk Actions", description = "Bulk operation APIs")
public class BulkActionController {

    private final BulkActionService bulkActionService;

    /**
     * Create a bulk action job.
     */
    @PostMapping
    @Operation(summary = "Create bulk action", description = "Create a new bulk action job")
    public ResponseEntity<ApiResponse<BulkActionResponse>> createBulkAction(
            @Valid @RequestBody BulkActionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        BulkActionResponse response = bulkActionService.createBulkAction(
                principal.getOrganizationId(), principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(response, "Bulk action job created"));
    }

    /**
     * Get bulk action job status.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get job status", description = "Get bulk action job status")
    public ResponseEntity<ApiResponse<BulkActionResponse>> getJob(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        BulkActionResponse response = bulkActionService.getJob(principal.getOrganizationId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * List bulk action jobs.
     */
    @GetMapping
    @Operation(summary = "List jobs", description = "List bulk action jobs")
    public ResponseEntity<ApiResponse<PagedResponse<BulkActionResponse>>> listJobs(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String actionType,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<BulkActionResponse> jobs = bulkActionService.listJobs(
                principal.getOrganizationId(), actionType, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(jobs)));
    }

    /**
     * Cancel a bulk action job.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel job", description = "Cancel a pending bulk action job")
    public ResponseEntity<ApiResponse<Void>> cancelJob(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        bulkActionService.cancelJob(principal.getOrganizationId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Job cancelled"));
    }
}
