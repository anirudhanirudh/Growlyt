package com.growlyt.module.reporting.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.entity.ActionType;
import com.growlyt.module.reporting.entity.OutcomeStatus;
import com.growlyt.module.reporting.service.TransparencyLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Controller for transparency log endpoints ("Why We Did This" feature).
 * Provides audit trail of automated actions with reasoning.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/transparency-log")
@RequiredArgsConstructor
@Tag(name = "Transparency Log", description = "Automated action transparency and audit APIs")
public class TransparencyLogController {

    private final TransparencyLogService transparencyLogService;

    // ============================================
    // Log Entry Endpoints
    // ============================================

    @PostMapping
    @Operation(summary = "Log an automated action",
            description = "Records an action with reasoning and expected outcome")
    public ResponseEntity<ApiResponse<TransparencyLogResponse>> logAction(
            @PathVariable UUID organizationId,
            @Valid @RequestBody TransparencyLogRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(transparencyLogService.logAction(organizationId, request, userId)));
    }

    @GetMapping
    @Operation(summary = "Get all log entries for organization")
    public ResponseEntity<ApiResponse<Page<TransparencyLogResponse>>> getLogs(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(transparencyLogService.getLogs(organizationId, pageable)));
    }

    @GetMapping("/{logId}")
    @Operation(summary = "Get a specific log entry")
    public ResponseEntity<ApiResponse<TransparencyLogResponse>> getLogEntry(
            @PathVariable UUID organizationId,
            @PathVariable UUID logId) {
        return ResponseEntity.ok(ApiResponse.success(transparencyLogService.getLogEntry(logId)));
    }

    // ============================================
    // Filtering Endpoints
    // ============================================

    @GetMapping("/by-action-type")
    @Operation(summary = "Get logs by action type")
    public ResponseEntity<ApiResponse<Page<TransparencyLogResponse>>> getLogsByActionType(
            @PathVariable UUID organizationId,
            @RequestParam ActionType actionType,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.getLogsByActionType(organizationId, actionType, pageable)));
    }

    @GetMapping("/by-outcome-status")
    @Operation(summary = "Get logs by outcome status")
    public ResponseEntity<ApiResponse<Page<TransparencyLogResponse>>> getLogsByOutcomeStatus(
            @PathVariable UUID organizationId,
            @RequestParam OutcomeStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.getLogsByOutcomeStatus(organizationId, status, pageable)));
    }

    @GetMapping("/by-date-range")
    @Operation(summary = "Get logs by date range")
    public ResponseEntity<ApiResponse<Page<TransparencyLogResponse>>> getLogsByDateRange(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.getLogsByDateRange(organizationId, startDate, endDate, pageable)));
    }

    @GetMapping("/by-entity")
    @Operation(summary = "Get logs for a related entity",
            description = "Returns all actions related to a specific entity")
    public ResponseEntity<ApiResponse<List<TransparencyLogResponse>>> getLogsByEntity(
            @PathVariable UUID organizationId,
            @RequestParam String entityType,
            @RequestParam UUID entityId) {
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.getLogsByRelatedEntity(entityType, entityId)));
    }

    // ============================================
    // Outcome Endpoints
    // ============================================

    @PutMapping("/{logId}/outcome")
    @Operation(summary = "Update action outcome",
            description = "Records the actual outcome of an automated action")
    public ResponseEntity<ApiResponse<TransparencyLogResponse>> updateOutcome(
            @PathVariable UUID organizationId,
            @PathVariable UUID logId,
            @Valid @RequestBody UpdateOutcomeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.updateOutcome(logId, request)));
    }

    @GetMapping("/pending-outcomes")
    @Operation(summary = "Get pending outcomes",
            description = "Returns actions that need outcome measurement")
    public ResponseEntity<ApiResponse<List<TransparencyLogResponse>>> getPendingOutcomes(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "7") int olderThanDays) {
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.getPendingOutcomes(organizationId, olderThanDays)));
    }

    // ============================================
    // Summary Endpoints
    // ============================================

    @GetMapping("/summary")
    @Operation(summary = "Get transparency summary",
            description = "Returns aggregated statistics about automated actions")
    public ResponseEntity<ApiResponse<TransparencySummaryResponse>> getSummary(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "30") int days) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        return ResponseEntity.ok(ApiResponse.success(
                transparencyLogService.getSummary(organizationId, since)));
    }

    // ============================================
    // Cleanup Endpoints
    // ============================================

    @DeleteMapping("/cleanup")
    @Operation(summary = "Delete old log entries",
            description = "Removes log entries older than specified days")
    public ResponseEntity<ApiResponse<Void>> deleteOldLogs(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "90") int olderThanDays) {
        transparencyLogService.deleteOldLogs(organizationId, olderThanDays);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
