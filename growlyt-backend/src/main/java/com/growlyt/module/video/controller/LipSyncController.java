package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.LipSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for advanced lip-sync video generation.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/lipsync")
@RequiredArgsConstructor
@Tag(name = "Lip-Sync", description = "APIs for lip-sync video generation and translation")
public class LipSyncController {

    private final LipSyncService lipSyncService;

    @GetMapping("/providers")
    @Operation(summary = "List available lip-sync providers",
            description = "Get all configured lip-sync providers with their capabilities")
    public ResponseEntity<ApiResponse<List<LipSyncService.LipSyncProviderResponse>>> getProviders(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(
                lipSyncService.getAvailableProviders(organizationId)));
    }

    @PostMapping("/generate")
    @Operation(summary = "Start lip-sync generation",
            description = "Generate lip-synced video from photo or video with custom audio")
    public ResponseEntity<ApiResponse<LipSyncService.LipSyncJobResponse>> startLipSync(
            @PathVariable UUID organizationId,
            @Valid @RequestBody LipSyncRequest request) {
        return ResponseEntity.accepted().body(ApiResponse.success(
                lipSyncService.startLipSync(organizationId, request)));
    }

    @PostMapping("/translate")
    @Operation(summary = "Start video translation",
            description = "Translate video to another language with lip-sync")
    public ResponseEntity<ApiResponse<LipSyncService.LipSyncJobResponse>> startTranslation(
            @PathVariable UUID organizationId,
            @Valid @RequestBody LipSyncTranslateRequest request) {
        return ResponseEntity.accepted().body(ApiResponse.success(
                lipSyncService.startTranslation(organizationId, request)));
    }

    @GetMapping("/jobs/{jobId}")
    @Operation(summary = "Get job status",
            description = "Check the status and progress of a lip-sync job")
    public ResponseEntity<ApiResponse<LipSyncService.LipSyncJobResponse>> getJobStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID jobId) {
        return ResponseEntity.ok(ApiResponse.success(
                lipSyncService.getJobStatus(jobId, organizationId)));
    }

    @DeleteMapping("/jobs/{jobId}")
    @Operation(summary = "Cancel a job",
            description = "Cancel a running lip-sync job")
    public ResponseEntity<ApiResponse<Void>> cancelJob(
            @PathVariable UUID organizationId,
            @PathVariable UUID jobId) {
        lipSyncService.cancelJob(jobId, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @GetMapping("/jobs")
    @Operation(summary = "List recent jobs",
            description = "Get recent lip-sync jobs for the organization")
    public ResponseEntity<ApiResponse<List<LipSyncService.LipSyncJobResponse>>> getRecentJobs(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                lipSyncService.getRecentJobs(organizationId, limit)));
    }

    @PostMapping("/analyze-photo")
    @Operation(summary = "Analyze photo for lip-sync",
            description = "Check if a photo is suitable for lip-sync generation")
    public ResponseEntity<ApiResponse<PhotoAnalysisResponse>> analyzePhoto(
            @PathVariable UUID organizationId,
            @RequestBody AnalyzePhotoRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                lipSyncService.analyzePhoto(organizationId, request.getPhotoUrl())));
    }

    @Data
    public static class AnalyzePhotoRequest {
        private String photoUrl;
    }
}
