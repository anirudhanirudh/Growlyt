package com.growlyt.module.reporting.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.service.ReportGenerationService;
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
 * Controller for report management and generation endpoints.
 * Supports report templates, custom reports, and PDF generation.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Report management and generation APIs")
public class ReportController {

    private final ReportGenerationService reportService;

    // ============================================
    // Report Definition Endpoints
    // ============================================

    @PostMapping
    @Operation(summary = "Create a new report definition")
    public ResponseEntity<ApiResponse<ReportResponse>> createReport(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ReportRequest request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reportService.createReport(organizationId, request, userId)));
    }

    @GetMapping
    @Operation(summary = "Get all reports for organization")
    public ResponseEntity<ApiResponse<Page<ReportResponse>>> getReports(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getReports(organizationId, pageable)));
    }

    @GetMapping("/{reportId}")
    @Operation(summary = "Get a specific report")
    public ResponseEntity<ApiResponse<ReportResponse>> getReport(
            @PathVariable UUID organizationId,
            @PathVariable UUID reportId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getReport(reportId)));
    }

    @PutMapping("/{reportId}")
    @Operation(summary = "Update a report definition")
    public ResponseEntity<ApiResponse<ReportResponse>> updateReport(
            @PathVariable UUID organizationId,
            @PathVariable UUID reportId,
            @Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reportService.updateReport(reportId, request)));
    }

    @DeleteMapping("/{reportId}")
    @Operation(summary = "Delete a report")
    public ResponseEntity<ApiResponse<Void>> deleteReport(
            @PathVariable UUID organizationId,
            @PathVariable UUID reportId) {
        reportService.deleteReport(reportId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ============================================
    // Templates Endpoints
    // ============================================

    @GetMapping("/templates")
    @Operation(summary = "Get available report templates")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getTemplates(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getTemplates()));
    }

    // ============================================
    // Generation Endpoints
    // ============================================

    @PostMapping("/generate")
    @Operation(summary = "Generate a report on demand",
            description = "Creates a PDF report and optionally sends to email recipients")
    public ResponseEntity<ApiResponse<ReportDeliveryResponse>> generateReport(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GenerateReportRequest request) {
        return ResponseEntity.accepted()
                .body(ApiResponse.success(reportService.generateReport(organizationId, request)));
    }

    // ============================================
    // Delivery History Endpoints
    // ============================================

    @GetMapping("/deliveries")
    @Operation(summary = "Get report delivery history")
    public ResponseEntity<ApiResponse<Page<ReportDeliveryResponse>>> getDeliveries(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getDeliveries(organizationId, pageable)));
    }

    @GetMapping("/deliveries/{deliveryId}")
    @Operation(summary = "Get a specific delivery")
    public ResponseEntity<ApiResponse<ReportDeliveryResponse>> getDelivery(
            @PathVariable UUID organizationId,
            @PathVariable UUID deliveryId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getDelivery(deliveryId)));
    }
}
