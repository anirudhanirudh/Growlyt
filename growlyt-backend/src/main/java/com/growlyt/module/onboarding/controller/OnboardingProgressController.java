package com.growlyt.module.onboarding.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.onboarding.dto.OnboardingProgressResponse;
import com.growlyt.module.onboarding.dto.UpdateProgressRequest;
import com.growlyt.module.onboarding.entity.OnboardingStepType;
import com.growlyt.module.onboarding.service.OnboardingProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for onboarding progress tracking.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/onboarding")
@RequiredArgsConstructor
@Tag(name = "Onboarding Progress", description = "Onboarding wizard progress APIs")
public class OnboardingProgressController {

    private final OnboardingProgressService progressService;

    /**
     * Get current onboarding progress.
     */
    @GetMapping("/progress")
    @Operation(summary = "Get progress", description = "Get current onboarding progress")
    public ResponseEntity<ApiResponse<OnboardingProgressResponse>> getProgress(
            @AuthenticationPrincipal UserPrincipal principal) {
        OnboardingProgressResponse response = progressService.getProgress(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update onboarding progress.
     */
    @PostMapping("/progress")
    @Operation(summary = "Update progress", description = "Update onboarding progress (complete, skip, or go to step)")
    public ResponseEntity<ApiResponse<OnboardingProgressResponse>> updateProgress(
            @Valid @RequestBody UpdateProgressRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        OnboardingProgressResponse response = progressService.updateProgress(request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Complete a specific step.
     */
    @PostMapping("/steps/{step}/complete")
    @Operation(summary = "Complete step", description = "Mark a step as complete")
    public ResponseEntity<ApiResponse<OnboardingProgressResponse>> completeStep(
            @PathVariable OnboardingStepType step,
            @RequestBody(required = false) Map<String, Object> stepData,
            @AuthenticationPrincipal UserPrincipal principal) {
        OnboardingProgressResponse response = progressService.completeStep(step, principal.getOrganizationId(), stepData);
        return ResponseEntity.ok(ApiResponse.success(response, "Step completed"));
    }

    /**
     * Skip a step (only optional steps).
     */
    @PostMapping("/steps/{step}/skip")
    @Operation(summary = "Skip step", description = "Skip an optional step")
    public ResponseEntity<ApiResponse<OnboardingProgressResponse>> skipStep(
            @PathVariable OnboardingStepType step,
            @AuthenticationPrincipal UserPrincipal principal) {
        OnboardingProgressResponse response = progressService.skipStep(step, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response, "Step skipped"));
    }

    /**
     * Go to a specific step.
     */
    @PostMapping("/steps/{step}/goto")
    @Operation(summary = "Go to step", description = "Navigate to a specific step")
    public ResponseEntity<ApiResponse<OnboardingProgressResponse>> goToStep(
            @PathVariable OnboardingStepType step,
            @AuthenticationPrincipal UserPrincipal principal) {
        OnboardingProgressResponse response = progressService.goToStep(step, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Complete onboarding.
     */
    @PostMapping("/complete")
    @Operation(summary = "Complete onboarding", description = "Mark onboarding as complete")
    public ResponseEntity<ApiResponse<OnboardingProgressResponse>> completeOnboarding(
            @AuthenticationPrincipal UserPrincipal principal) {
        OnboardingProgressResponse response = progressService.completeOnboarding(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response, "Onboarding complete!"));
    }

    /**
     * Check if onboarding is complete.
     */
    @GetMapping("/status")
    @Operation(summary = "Get status", description = "Check if onboarding is complete")
    public ResponseEntity<ApiResponse<OnboardingStatusResponse>> getStatus(
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean complete = progressService.isOnboardingComplete(principal.getOrganizationId());
        OnboardingStatusResponse response = new OnboardingStatusResponse(complete);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Reset onboarding progress.
     */
    @DeleteMapping("/progress")
    @Operation(summary = "Reset progress", description = "Reset onboarding progress (admin only)")
    public ResponseEntity<ApiResponse<Void>> resetProgress(
            @AuthenticationPrincipal UserPrincipal principal) {
        progressService.resetProgress(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Onboarding progress reset"));
    }

    public record OnboardingStatusResponse(boolean complete) {}
}
