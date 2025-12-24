package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.GenerationTaskResponse;
import com.growlyt.module.website.dto.StartGenerationRequest;
import com.growlyt.module.website.service.WebsiteGenerationService;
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
 * REST controller for website generation.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/websites/generate")
@RequiredArgsConstructor
@Tag(name = "Website Generation", description = "AI website generation APIs")
public class WebsiteGenerationController {

    private final WebsiteGenerationService generationService;

    /**
     * Start website generation.
     */
    @PostMapping
    @Operation(summary = "Start generation", description = "Start AI-powered website content generation")
    public ResponseEntity<ApiResponse<GenerationTaskResponse>> startGeneration(
            @Valid @RequestBody StartGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        GenerationTaskResponse response = generationService.startGeneration(
                request, principal.getOrganizationId());

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(response, "Website generation started"));
    }

    /**
     * Get generation status.
     */
    @GetMapping("/{taskId}")
    @Operation(summary = "Get generation status", description = "Poll for generation task status and progress")
    public ResponseEntity<ApiResponse<GenerationTaskResponse>> getGenerationStatus(
            @PathVariable UUID taskId,
            @AuthenticationPrincipal UserPrincipal principal) {

        GenerationTaskResponse response = generationService.getGenerationStatus(
                taskId, principal.getOrganizationId());

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Cancel generation.
     */
    @PostMapping("/{taskId}/cancel")
    @Operation(summary = "Cancel generation", description = "Cancel an in-progress generation task")
    public ResponseEntity<ApiResponse<Void>> cancelGeneration(
            @PathVariable UUID taskId,
            @AuthenticationPrincipal UserPrincipal principal) {

        generationService.cancelGeneration(taskId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Generation cancelled"));
    }
}
