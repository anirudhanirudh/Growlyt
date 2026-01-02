package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.ContentStealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for competitor content analysis and improvement.
 * BE-183: Competitor Steal Service
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/content-steal")
@RequiredArgsConstructor
@Tag(name = "Content Steal", description = "Competitor content analysis and improvement APIs")
public class ContentStealController {

    private final ContentStealService contentStealService;

    /**
     * Analyze competitor content.
     */
    @PostMapping("/analyze")
    @Operation(summary = "Analyze content", description = "Analyze competitor content for improvement opportunities")
    public ResponseEntity<ApiResponse<ContentStealAnalysisResponse>> analyzeContent(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ContentStealAnalyzeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ContentStealAnalysisResponse analysis = contentStealService.analyzeContent(
                organizationId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(analysis, "Content analyzed successfully"));
    }

    /**
     * Execute content steal (generate improved content).
     */
    @PostMapping("/execute")
    @Operation(summary = "Execute steal", description = "Generate improved content based on analysis")
    public ResponseEntity<ApiResponse<ContentStealJobResponse>> executeSteal(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ContentStealExecuteRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ContentStealJobResponse job = contentStealService.executeSteal(
                organizationId, request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(job, "Content generation started"));
    }

    /**
     * Get job status.
     */
    @GetMapping("/jobs/{jobId}")
    @Operation(summary = "Get job", description = "Get content steal job status")
    public ResponseEntity<ApiResponse<ContentStealJobResponse>> getJob(
            @PathVariable UUID organizationId,
            @PathVariable UUID jobId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ContentStealJobResponse job = contentStealService.getJob(organizationId, jobId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(job));
    }

    /**
     * List jobs.
     */
    @GetMapping("/jobs")
    @Operation(summary = "List jobs", description = "List content steal jobs")
    public ResponseEntity<ApiResponse<PagedResponse<ContentStealJobResponse>>> listJobs(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ContentStealJobResponse> jobs = contentStealService.listJobs(
                organizationId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(jobs)));
    }
}
