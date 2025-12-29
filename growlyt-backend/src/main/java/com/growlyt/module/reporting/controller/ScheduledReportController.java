package com.growlyt.module.reporting.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.reporting.dto.ScheduledReportRequest;
import com.growlyt.module.reporting.dto.ScheduledReportResponse;
import com.growlyt.module.reporting.service.ScheduledReportsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for scheduled report management endpoints.
 * Supports creating, updating, pausing, and resuming scheduled reports.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/scheduled-reports")
@RequiredArgsConstructor
@Tag(name = "Scheduled Reports", description = "Scheduled report delivery management APIs")
public class ScheduledReportController {

    private final ScheduledReportsService scheduledReportsService;

    // ============================================
    // CRUD Endpoints
    // ============================================

    @PostMapping
    @Operation(summary = "Create a new scheduled report")
    public ResponseEntity<ApiResponse<ScheduledReportResponse>> createSchedule(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ScheduledReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(scheduledReportsService.createSchedule(organizationId, request)));
    }

    @GetMapping
    @Operation(summary = "Get all scheduled reports for organization")
    public ResponseEntity<ApiResponse<Page<ScheduledReportResponse>>> getSchedules(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                scheduledReportsService.getSchedules(organizationId, pageable)));
    }

    @GetMapping("/{scheduleId}")
    @Operation(summary = "Get a specific scheduled report")
    public ResponseEntity<ApiResponse<ScheduledReportResponse>> getSchedule(
            @PathVariable UUID organizationId,
            @PathVariable UUID scheduleId) {
        return ResponseEntity.ok(ApiResponse.success(scheduledReportsService.getSchedule(scheduleId)));
    }

    @PutMapping("/{scheduleId}")
    @Operation(summary = "Update a scheduled report")
    public ResponseEntity<ApiResponse<ScheduledReportResponse>> updateSchedule(
            @PathVariable UUID organizationId,
            @PathVariable UUID scheduleId,
            @Valid @RequestBody ScheduledReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                scheduledReportsService.updateSchedule(scheduleId, request)));
    }

    @DeleteMapping("/{scheduleId}")
    @Operation(summary = "Delete a scheduled report")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(
            @PathVariable UUID organizationId,
            @PathVariable UUID scheduleId) {
        scheduledReportsService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ============================================
    // Filtering Endpoints
    // ============================================

    @GetMapping("/active")
    @Operation(summary = "Get active scheduled reports")
    public ResponseEntity<ApiResponse<List<ScheduledReportResponse>>> getActiveSchedules(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(
                scheduledReportsService.getActiveSchedules(organizationId)));
    }

    // ============================================
    // Status Management Endpoints
    // ============================================

    @PostMapping("/{scheduleId}/pause")
    @Operation(summary = "Pause a scheduled report")
    public ResponseEntity<ApiResponse<ScheduledReportResponse>> pauseSchedule(
            @PathVariable UUID organizationId,
            @PathVariable UUID scheduleId) {
        return ResponseEntity.ok(ApiResponse.success(scheduledReportsService.pauseSchedule(scheduleId)));
    }

    @PostMapping("/{scheduleId}/resume")
    @Operation(summary = "Resume a paused scheduled report")
    public ResponseEntity<ApiResponse<ScheduledReportResponse>> resumeSchedule(
            @PathVariable UUID organizationId,
            @PathVariable UUID scheduleId) {
        return ResponseEntity.ok(ApiResponse.success(scheduledReportsService.resumeSchedule(scheduleId)));
    }
}
