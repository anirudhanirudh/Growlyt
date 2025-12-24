package com.growlyt.module.onboarding.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.onboarding.dto.*;
import com.growlyt.module.onboarding.service.BusinessProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for business profile management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/business-profile")
@RequiredArgsConstructor
@Tag(name = "Business Profile", description = "Business profile management APIs")
public class BusinessProfileController {

    private final BusinessProfileService profileService;

    /**
     * Get the current organization's business profile.
     */
    @GetMapping
    @Operation(summary = "Get business profile", description = "Get the active business profile for the current organization")
    public ResponseEntity<ApiResponse<BusinessProfileResponse>> getProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        BusinessProfileResponse response = profileService.getProfile(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get a specific business profile by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get business profile by ID", description = "Get a specific business profile by its ID")
    public ResponseEntity<ApiResponse<BusinessProfileResponse>> getProfileById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        BusinessProfileResponse response = profileService.getProfileById(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create a new business profile.
     */
    @PostMapping
    @Operation(summary = "Create business profile", description = "Create a new business profile for the organization")
    public ResponseEntity<ApiResponse<BusinessProfileResponse>> createProfile(
            @Valid @RequestBody CreateBusinessProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        BusinessProfileResponse response = profileService.createProfile(request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Business profile created successfully"));
    }

    /**
     * Update the business profile.
     */
    @PutMapping
    @Operation(summary = "Update business profile", description = "Update the existing business profile")
    public ResponseEntity<ApiResponse<BusinessProfileResponse>> updateProfile(
            @Valid @RequestBody UpdateBusinessProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        BusinessProfileResponse response = profileService.updateProfile(request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response, "Business profile updated successfully"));
    }

    /**
     * Activate a draft profile.
     */
    @PostMapping("/activate")
    @Operation(summary = "Activate business profile", description = "Activate a draft business profile")
    public ResponseEntity<ApiResponse<BusinessProfileResponse>> activateProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        BusinessProfileResponse response = profileService.activateProfile(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response, "Business profile activated successfully"));
    }

    /**
     * Start AI profile generation.
     */
    @PostMapping("/generate")
    @Operation(summary = "Generate business profile", description = "Start AI-powered business profile generation")
    public ResponseEntity<ApiResponse<GenerationTaskResponse>> generateProfile(
            @Valid @RequestBody GenerateProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        GenerationTaskResponse response = profileService.generateProfile(request, principal.getOrganizationId());
        return ResponseEntity.accepted()
                .body(ApiResponse.success(response, "Profile generation started"));
    }

    /**
     * Get generation task status.
     */
    @GetMapping("/generate/{taskId}")
    @Operation(summary = "Get generation status", description = "Get the status of an AI generation task")
    public ResponseEntity<ApiResponse<GenerationTaskResponse>> getGenerationStatus(
            @PathVariable UUID taskId,
            @AuthenticationPrincipal UserPrincipal principal) {
        GenerationTaskResponse response = profileService.getGenerationTaskStatus(taskId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Delete the business profile.
     */
    @DeleteMapping
    @Operation(summary = "Delete business profile", description = "Delete the business profile")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        profileService.deleteProfile(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Business profile deleted successfully"));
    }

    /**
     * Check if onboarding is complete.
     */
    @GetMapping("/onboarding-status")
    @Operation(summary = "Get onboarding status", description = "Check if onboarding has been completed")
    public ResponseEntity<ApiResponse<OnboardingStatusResponse>> getOnboardingStatus(
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean completed = profileService.hasCompletedOnboarding(principal.getOrganizationId());
        OnboardingStatusResponse response = OnboardingStatusResponse.builder()
                .completed(completed)
                .build();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Simple DTO for onboarding status.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class OnboardingStatusResponse {
        private boolean completed;
    }
}
