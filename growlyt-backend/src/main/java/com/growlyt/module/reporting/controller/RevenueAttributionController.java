package com.growlyt.module.reporting.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.reporting.dto.RevenueAttributionResponse;
import com.growlyt.module.reporting.dto.RevenueOverviewResponse;
import com.growlyt.module.reporting.entity.AttributionModel;
import com.growlyt.module.reporting.service.RevenueAttributionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Controller for revenue attribution endpoints.
 * Supports multiple attribution models: first touch, last touch, linear, time decay.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/revenue-attribution")
@RequiredArgsConstructor
@Tag(name = "Revenue Attribution", description = "Content revenue attribution and analysis APIs")
public class RevenueAttributionController {

    private final RevenueAttributionService attributionService;

    // ============================================
    // Attribution Endpoints
    // ============================================

    @PostMapping
    @Operation(summary = "Record a new attribution",
            description = "Records revenue attribution when a deal is closed")
    public ResponseEntity<ApiResponse<RevenueAttributionResponse>> recordAttribution(
            @PathVariable UUID organizationId,
            @RequestParam UUID leadId,
            @RequestParam String dealId,
            @RequestParam BigDecimal dealValue,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dealClosedAt,
            @RequestBody List<Map<String, Object>> touchpoints,
            @RequestParam(defaultValue = "FIRST_TOUCH") AttributionModel model) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(attributionService.recordAttribution(
                        organizationId, leadId, dealId, dealValue, dealClosedAt, touchpoints, model)));
    }

    @GetMapping
    @Operation(summary = "Get all attributions for organization")
    public ResponseEntity<ApiResponse<Page<RevenueAttributionResponse>>> getAttributions(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                attributionService.getAttributions(organizationId, pageable)));
    }

    @GetMapping("/{attributionId}")
    @Operation(summary = "Get a specific attribution")
    public ResponseEntity<ApiResponse<RevenueAttributionResponse>> getAttribution(
            @PathVariable UUID organizationId,
            @PathVariable UUID attributionId) {
        return ResponseEntity.ok(ApiResponse.success(attributionService.getAttribution(attributionId)));
    }

    // ============================================
    // Filtering Endpoints
    // ============================================

    @GetMapping("/by-lead/{leadId}")
    @Operation(summary = "Get attributions for a lead")
    public ResponseEntity<ApiResponse<List<RevenueAttributionResponse>>> getAttributionsForLead(
            @PathVariable UUID organizationId,
            @PathVariable UUID leadId) {
        return ResponseEntity.ok(ApiResponse.success(
                attributionService.getAttributionsForLead(leadId)));
    }

    @GetMapping("/by-content/{contentId}")
    @Operation(summary = "Get attributions for a content piece",
            description = "Returns attributions where content was first or last touch")
    public ResponseEntity<ApiResponse<List<RevenueAttributionResponse>>> getAttributionsForContent(
            @PathVariable UUID organizationId,
            @PathVariable UUID contentId) {
        return ResponseEntity.ok(ApiResponse.success(
                attributionService.getAttributionsForContent(contentId)));
    }

    // ============================================
    // Overview Endpoints
    // ============================================

    @GetMapping("/overview")
    @Operation(summary = "Get revenue overview",
            description = "Returns revenue metrics, top content, and timeline")
    public ResponseEntity<ApiResponse<RevenueOverviewResponse>> getRevenueOverview(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(
                attributionService.getRevenueOverview(organizationId, startDate, endDate)));
    }

    // ============================================
    // Model Recalculation Endpoints
    // ============================================

    @PostMapping("/{attributionId}/recalculate")
    @Operation(summary = "Recalculate attribution with different model",
            description = "Applies a new attribution model to existing touchpoints")
    public ResponseEntity<ApiResponse<RevenueAttributionResponse>> recalculateAttribution(
            @PathVariable UUID organizationId,
            @PathVariable UUID attributionId,
            @RequestParam AttributionModel model) {
        return ResponseEntity.ok(ApiResponse.success(
                attributionService.recalculateAttribution(attributionId, model)));
    }
}
