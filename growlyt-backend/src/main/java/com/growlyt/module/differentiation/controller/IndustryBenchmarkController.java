package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.IndustryBenchmarkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for industry benchmarks.
 * BE-186: Industry Benchmarks Service
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/benchmarks")
@RequiredArgsConstructor
@Tag(name = "Industry Benchmarks", description = "Industry benchmarks and comparison APIs")
public class IndustryBenchmarkController {

    private final IndustryBenchmarkService benchmarkService;

    /**
     * Get industry benchmarks.
     */
    @GetMapping
    @Operation(summary = "Get benchmarks", description = "Get industry benchmarks for the organization's industry")
    public ResponseEntity<ApiResponse<IndustryBenchmarkResponse>> getBenchmarks(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        IndustryBenchmarkResponse benchmarks = benchmarkService.getBenchmarks(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(benchmarks));
    }

    /**
     * Get benchmark comparison.
     */
    @GetMapping("/comparison")
    @Operation(summary = "Get comparison", description = "Get detailed benchmark comparison for the organization")
    public ResponseEntity<ApiResponse<BenchmarkComparisonResponse>> getComparison(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        BenchmarkComparisonResponse comparison = benchmarkService.getComparison(organizationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(comparison));
    }
}
