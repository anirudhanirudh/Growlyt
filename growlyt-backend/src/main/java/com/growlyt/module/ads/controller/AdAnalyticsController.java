package com.growlyt.module.ads.controller;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.service.AdAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{orgId}/ads")
@RequiredArgsConstructor
@Tag(name = "Ad Analytics", description = "Analytics and dashboard APIs")
public class AdAnalyticsController {

    private final AdAnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get ads dashboard", description = "Get overview dashboard with key metrics")
    public ResponseEntity<AdsDashboardResponse> getDashboard(
            @PathVariable UUID orgId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getDashboard(orgId, startDate, endDate));
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get detailed analytics", description = "Get detailed performance analytics")
    public ResponseEntity<AdAnalyticsResponse> getAnalytics(
            @PathVariable UUID orgId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getAnalytics(orgId, startDate, endDate));
    }

    @GetMapping("/optimization/recommendations")
    @Operation(summary = "Get budget recommendations", description = "Get AI-powered budget optimization recommendations")
    public ResponseEntity<BudgetRecommendationResponse> getBudgetRecommendations(
            @PathVariable UUID orgId) {
        return ResponseEntity.ok(analyticsService.getBudgetRecommendations(orgId));
    }
}
