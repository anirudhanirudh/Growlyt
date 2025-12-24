package com.growlyt.module.onboarding.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.onboarding.dto.CalculateRoiRequest;
import com.growlyt.module.onboarding.dto.RoiProjectionResponse;
import com.growlyt.module.onboarding.service.RoiCalculatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for ROI calculations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/roi")
@RequiredArgsConstructor
@Tag(name = "ROI Calculator", description = "ROI projection and calculation APIs")
public class RoiCalculatorController {

    private final RoiCalculatorService roiService;

    /**
     * Calculate ROI projection.
     */
    @PostMapping("/calculate")
    @Operation(summary = "Calculate ROI", description = "Calculate ROI projection based on current metrics")
    public ResponseEntity<ApiResponse<RoiProjectionResponse>> calculateRoi(
            @Valid @RequestBody CalculateRoiRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        RoiProjectionResponse response = roiService.calculateRoi(request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get the latest ROI projection.
     */
    @GetMapping("/latest")
    @Operation(summary = "Get latest projection", description = "Get the most recent ROI projection")
    public ResponseEntity<ApiResponse<RoiProjectionResponse>> getLatestProjection(
            @AuthenticationPrincipal UserPrincipal principal) {
        RoiProjectionResponse response = roiService.getLatestProjection(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get industry benchmarks.
     */
    @GetMapping("/benchmarks/{industryId}")
    @Operation(summary = "Get benchmarks", description = "Get industry benchmarks for ROI calculations")
    public ResponseEntity<ApiResponse<RoiProjectionResponse.BenchmarkDto>> getBenchmarks(
            @PathVariable UUID industryId) {
        RoiProjectionResponse.BenchmarkDto benchmarks = roiService.getBenchmarks(industryId);
        return ResponseEntity.ok(ApiResponse.success(benchmarks));
    }
}
