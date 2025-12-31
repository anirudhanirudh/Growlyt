package com.growlyt.module.reporting.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.service.AnalyticsAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Controller for analytics and dashboard endpoints.
 * Provides unified dashboard data with caching for performance.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Analytics aggregation and dashboard APIs")
public class AnalyticsController {

    private final AnalyticsAggregationService analyticsService;

    // ============================================
    // Dashboard Endpoints
    // ============================================

    @GetMapping("/dashboard")
    @Operation(summary = "Get unified analytics dashboard",
            description = "Returns aggregated metrics with caching for fast performance (<2s)")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getDashboard(organizationId, startDate, endDate)));
    }

    @GetMapping("/dashboard/quick")
    @Operation(summary = "Get quick dashboard overview",
            description = "Returns last 30 days dashboard data with caching")
    public ResponseEntity<ApiResponse<DashboardResponse>> getQuickDashboard(
            @PathVariable UUID organizationId) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(29);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getDashboard(organizationId, startDate, endDate)));
    }

    @PostMapping("/dashboard/refresh")
    @Operation(summary = "Force refresh dashboard cache",
            description = "Invalidates cache and regenerates dashboard data")
    public ResponseEntity<ApiResponse<DashboardResponse>> refreshDashboard(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        analyticsService.invalidateCache(organizationId);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getDashboard(organizationId, startDate, endDate)));
    }

    // ============================================
    // Traffic Analytics Endpoints
    // ============================================

    @GetMapping("/traffic")
    @Operation(summary = "Get detailed traffic analytics",
            description = "Returns traffic breakdown by source, device, and geography")
    public ResponseEntity<ApiResponse<TrafficAnalyticsResponse>> getTrafficAnalytics(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getTrafficAnalytics(organizationId, startDate, endDate)));
    }

    // ============================================
    // Snapshots Endpoints
    // ============================================

    @GetMapping("/snapshots")
    @Operation(summary = "Get analytics snapshots",
            description = "Returns daily analytics snapshots for trend analysis")
    public ResponseEntity<ApiResponse<List<AnalyticsSnapshotResponse>>> getSnapshots(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getSnapshots(organizationId, startDate, endDate)));
    }

    @GetMapping("/snapshots/latest")
    @Operation(summary = "Get latest analytics snapshot")
    public ResponseEntity<ApiResponse<AnalyticsSnapshotResponse>> getLatestSnapshot(
            @PathVariable UUID organizationId) {
        List<AnalyticsSnapshotResponse> snapshots = analyticsService.getSnapshots(
                organizationId, LocalDate.now().minusDays(1), LocalDate.now());
        return snapshots.isEmpty()
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(ApiResponse.success(snapshots.get(0)));
    }

    // ============================================
    // AI Insights Endpoints
    // ============================================

    @GetMapping("/insights")
    @Operation(summary = "Get AI-generated insights",
            description = "Returns cached AI insights with refresh capability")
    public ResponseEntity<ApiResponse<List<AiInsightResponse>>> getInsights(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getInsights(organizationId, limit)));
    }

    @PostMapping("/insights/refresh")
    @Operation(summary = "Refresh AI insights",
            description = "Generates fresh AI insights using Claude API")
    public ResponseEntity<ApiResponse<List<AiInsightResponse>>> refreshInsights(
            @PathVariable UUID organizationId) {
        analyticsService.generateInsights(organizationId);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getInsights(organizationId, 10)));
    }

    @PostMapping("/insights/{insightId}/dismiss")
    @Operation(summary = "Dismiss an insight")
    public ResponseEntity<ApiResponse<Void>> dismissInsight(
            @PathVariable UUID organizationId,
            @PathVariable UUID insightId,
            @RequestHeader("X-User-Id") UUID userId) {
        analyticsService.dismissInsight(insightId, userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/insights/{insightId}/action")
    @Operation(summary = "Mark insight as actioned")
    public ResponseEntity<ApiResponse<Void>> actionInsight(
            @PathVariable UUID organizationId,
            @PathVariable UUID insightId,
            @RequestHeader("X-User-Id") UUID userId) {
        analyticsService.dismissInsight(insightId, userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ============================================
    // Health Score Endpoints
    // ============================================

    @GetMapping("/health-score")
    @Operation(summary = "Get current health score",
            description = "Returns the organization's overall marketing health score")
    public ResponseEntity<ApiResponse<Integer>> getHealthScore(
            @PathVariable UUID organizationId) {
        DashboardResponse dashboard = analyticsService.getDashboard(
                organizationId,
                LocalDate.now().minusDays(30),
                LocalDate.now().minusDays(1));
        return ResponseEntity.ok(ApiResponse.success(dashboard.getHealthScore()));
    }

    @GetMapping("/health-score/history")
    @Operation(summary = "Get health score history")
    public ResponseEntity<ApiResponse<List<AnalyticsSnapshotResponse>>> getHealthScoreHistory(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "30") int days) {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(days - 1);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getSnapshots(organizationId, startDate, endDate)));
    }
}
