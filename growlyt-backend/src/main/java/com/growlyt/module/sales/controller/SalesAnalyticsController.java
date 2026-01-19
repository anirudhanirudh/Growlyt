package com.growlyt.module.sales.controller;

import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.service.SalesAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Sales Analytics.
 * Handles dashboard metrics, funnel analysis, and performance reports.
 */
@Slf4j
@RestController
@RequestMapping("/api/sales/analytics")
@RequiredArgsConstructor
@Tag(name = "Sales Analytics", description = "Sales performance analytics and reporting")
public class SalesAnalyticsController {

    private final SalesAnalyticsService analyticsService;

    private UUID getOrgId() {
        // TODO: Get from security context
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    // ==================== Dashboard ====================

    @GetMapping("/dashboard")
    @Operation(summary = "Get the sales dashboard with key metrics")
    public ResponseEntity<SalesDashboardResponse> getDashboard(
            @RequestParam(defaultValue = "7d") String period) {
        SalesDashboardResponse response = analyticsService.getDashboard(getOrgId(), period);
        return ResponseEntity.ok(response);
    }

    // ==================== Funnel Analytics ====================

    @GetMapping("/funnel")
    @Operation(summary = "Get sales funnel analytics")
    public ResponseEntity<FunnelAnalyticsResponse> getFunnelAnalytics(
            @RequestParam(defaultValue = "30d") String period) {
        FunnelAnalyticsResponse response = analyticsService.getFunnelAnalytics(getOrgId(), period);
        return ResponseEntity.ok(response);
    }

    // ==================== Performance Analytics ====================

    @GetMapping
    @Operation(summary = "Get detailed sales analytics")
    public ResponseEntity<SalesAnalyticsResponse> getAnalytics(
            @RequestParam(defaultValue = "7d") String period,
            @RequestParam(defaultValue = "day") String groupBy) {
        SalesAnalyticsResponse response = analyticsService.getAnalytics(getOrgId(), period, groupBy);
        return ResponseEntity.ok(response);
    }
}
