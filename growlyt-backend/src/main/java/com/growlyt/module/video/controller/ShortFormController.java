package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.ShortFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for short-form video generation (TikTok, Reels, Shorts).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/shorts")
@RequiredArgsConstructor
@Tag(name = "Short-Form Videos", description = "APIs for creating TikTok, Reels, and Shorts content")
public class ShortFormController {

    private final ShortFormService shortFormService;

    @GetMapping
    @Operation(summary = "List short-form videos",
            description = "Get all short-form videos with optional status filter")
    public ResponseEntity<ApiResponse<Page<ShortFormResponse>>> getShortForms(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.getShortForms(organizationId, status, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get short-form video details")
    public ResponseEntity<ApiResponse<ShortFormResponse>> getShortForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.getShortForm(id, organizationId)));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get short-form video statistics",
            description = "Get counts by status for the organization")
    public ResponseEntity<ApiResponse<ShortFormService.ShortFormStatsResponse>> getStats(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(shortFormService.getStats(organizationId)));
    }

    @PostMapping
    @Operation(summary = "Create a short-form video",
            description = "Create a new short-form video project with hook and script")
    public ResponseEntity<ApiResponse<ShortFormResponse>> createShortForm(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateShortFormRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.createShortForm(organizationId, request)));
    }

    @PostMapping("/from-article")
    @Operation(summary = "Generate shorts from article",
            description = "Automatically generate multiple short-form videos from an existing article")
    public ResponseEntity<ApiResponse<List<ShortFormResponse>>> generateFromArticle(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GenerateShortsFromArticleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.generateFromArticle(organizationId, request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a short-form video")
    public ResponseEntity<ApiResponse<ShortFormResponse>> updateShortForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateShortFormRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.updateShortForm(id, organizationId, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a short-form video")
    public ResponseEntity<ApiResponse<Void>> deleteShortForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        shortFormService.deleteShortForm(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/{id}/generate")
    @Operation(summary = "Start video generation",
            description = "Trigger async generation of the short-form video")
    public ResponseEntity<ApiResponse<VideoGenerationStatusResponse>> generateShortForm(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.accepted().body(ApiResponse.success(
                shortFormService.generateShortForm(id, organizationId)));
    }

    @GetMapping("/{id}/generate/status")
    @Operation(summary = "Get generation status",
            description = "Check the current status of video generation")
    public ResponseEntity<ApiResponse<VideoGenerationStatusResponse>> getGenerationStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.getGenerationStatus(id, organizationId)));
    }

    @PostMapping("/analyze-hook")
    @Operation(summary = "Analyze hook effectiveness",
            description = "Get a score and suggestions for improving a video hook")
    public ResponseEntity<ApiResponse<ShortFormService.HookAnalysisResponse>> analyzeHook(
            @PathVariable UUID organizationId,
            @RequestBody AnalyzeHookRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                shortFormService.analyzeHook(request.getHookText(), request.getPlatforms())));
    }

    @Data
    public static class AnalyzeHookRequest {
        private String hookText;
        private List<String> platforms;
    }
}
