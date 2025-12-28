package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.SocialAnalyticsDto;
import com.growlyt.module.distribution.service.SocialAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Social Analytics (BE-193).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/analytics")
@RequiredArgsConstructor
@Tag(name = "Social Analytics", description = "Social media performance analytics and insights")
public class SocialAnalyticsController {

    private final SocialAnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get analytics dashboard", description = "Get comprehensive analytics dashboard data")
    public ResponseEntity<SocialAnalyticsDto.DashboardResponse> getDashboard(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getDashboard(organizationId, startDate, endDate));
    }

    @GetMapping("/overview")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get analytics overview", description = "Get high-level analytics overview")
    public ResponseEntity<SocialAnalyticsDto.OverviewMetrics> getOverview(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getOverview(organizationId, startDate, endDate));
    }

    @GetMapping("/by-platform")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get analytics by platform", description = "Get analytics broken down by platform")
    public ResponseEntity<List<SocialAnalyticsDto.PlatformMetrics>> getByPlatform(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getByPlatform(organizationId, startDate, endDate));
    }

    @GetMapping("/timeline")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get timeline data", description = "Get analytics data over time for charts")
    public ResponseEntity<SocialAnalyticsDto.TimelineResponse> getTimeline(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "day") String granularity) {
        return ResponseEntity.ok(analyticsService.getTimeline(organizationId, startDate, endDate, granularity));
    }

    @GetMapping("/top-posts")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get top performing posts", description = "Get posts with highest engagement")
    public ResponseEntity<List<SocialAnalyticsDto.TopPost>> getTopPosts(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "engagements") String sortBy) {
        return ResponseEntity.ok(analyticsService.getTopPosts(organizationId, startDate, endDate, limit, sortBy));
    }

    @GetMapping("/engagement-heatmap")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get engagement heatmap", description = "Get engagement data by day and hour")
    public ResponseEntity<SocialAnalyticsDto.HeatmapResponse> getEngagementHeatmap(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String platform) {
        return ResponseEntity.ok(analyticsService.getEngagementHeatmap(organizationId, platform));
    }

    @GetMapping("/posting-insights")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get posting insights", description = "Get AI-derived insights about posting patterns")
    public ResponseEntity<SocialAnalyticsDto.PostingInsights> getPostingInsights(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(analyticsService.getPostingInsights(organizationId));
    }

    @GetMapping("/posts/{postId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get post analytics", description = "Get detailed analytics for a specific post")
    public ResponseEntity<SocialAnalyticsDto.PostAnalytics> getPostAnalytics(
            @PathVariable UUID organizationId,
            @PathVariable UUID postId) {
        return ResponseEntity.ok(analyticsService.getPostAnalytics(organizationId, postId));
    }

    @GetMapping("/accounts/{accountId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get account analytics", description = "Get analytics for a specific social account")
    public ResponseEntity<SocialAnalyticsDto.AccountAnalytics> getAccountAnalytics(
            @PathVariable UUID organizationId,
            @PathVariable UUID accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getAccountAnalytics(organizationId, accountId, startDate, endDate));
    }

    @PostMapping("/sync")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Sync analytics", description = "Manually trigger analytics sync from platforms")
    public ResponseEntity<Void> syncAnalytics(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) UUID accountId) {
        analyticsService.syncAnalytics(organizationId, accountId);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/export")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Export analytics", description = "Export analytics data as CSV")
    public ResponseEntity<byte[]> exportAnalytics(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "csv") String format) {
        byte[] data = analyticsService.exportAnalytics(organizationId, startDate, endDate, format);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=analytics-export." + format)
                .header("Content-Type", format.equals("csv") ? "text/csv" : "application/json")
                .body(data);
    }
}
