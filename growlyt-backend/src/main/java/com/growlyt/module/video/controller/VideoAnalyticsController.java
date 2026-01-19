package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.VideoAnalyticsResponse;
import com.growlyt.module.video.service.VideoAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for video analytics and performance reporting.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/analytics")
@RequiredArgsConstructor
@Tag(name = "Video Analytics", description = "APIs for video performance analytics and insights")
public class VideoAnalyticsController {

    private final VideoAnalyticsService analyticsService;

    @GetMapping
    @Operation(summary = "Get analytics overview",
            description = "Get comprehensive analytics for all published videos")
    public ResponseEntity<ApiResponse<VideoAnalyticsResponse>> getAnalytics(
            @PathVariable UUID organizationId,
            @RequestParam(required = false, defaultValue = "30d") String period) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getAnalytics(organizationId, period)));
    }

    @GetMapping("/videos/{videoId}")
    @Operation(summary = "Get video analytics",
            description = "Get detailed analytics for a specific published video")
    public ResponseEntity<ApiResponse<VideoAnalyticsService.VideoDetailedAnalyticsResponse>> getVideoAnalytics(
            @PathVariable UUID organizationId,
            @PathVariable UUID videoId) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getVideoAnalytics(videoId, organizationId)));
    }

    @PostMapping("/compare")
    @Operation(summary = "Compare videos",
            description = "Compare performance metrics between multiple videos")
    public ResponseEntity<ApiResponse<VideoAnalyticsService.VideoComparisonResponse>> compareVideos(
            @PathVariable UUID organizationId,
            @RequestBody List<UUID> videoIds) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.compareVideos(organizationId, videoIds)));
    }

    @GetMapping("/insights")
    @Operation(summary = "Get performance insights",
            description = "Get AI-generated insights and recommendations for improving video performance")
    public ResponseEntity<ApiResponse<VideoAnalyticsService.PerformanceInsightsResponse>> getInsights(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getInsights(organizationId)));
    }

    @PostMapping("/sync")
    @Operation(summary = "Sync analytics from platforms",
            description = "Manually trigger analytics sync from connected platforms")
    public ResponseEntity<ApiResponse<VideoAnalyticsService.SyncResultResponse>> syncAnalytics(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.syncAnalytics(organizationId)));
    }
}
