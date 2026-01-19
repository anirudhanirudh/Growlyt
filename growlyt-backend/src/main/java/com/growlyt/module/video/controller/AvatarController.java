package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.AvatarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/avatars")
@RequiredArgsConstructor
@Tag(name = "Video Avatars", description = "Avatar management APIs for AI video generation")
public class AvatarController {

    private final AvatarService avatarService;

    @GetMapping
    @Operation(summary = "List all avatars", description = "Get all avatars including stock and custom avatars")
    public ResponseEntity<ApiResponse<List<AvatarResponse>>> getAvatars(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(avatarService.getAvatars(organizationId)));
    }

    @GetMapping("/paged")
    @Operation(summary = "List avatars with pagination and filters")
    public ResponseEntity<ApiResponse<Page<AvatarResponse>>> getAvatarsPaged(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String style,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                avatarService.getAvatarsPaged(organizationId, type, gender, style, pageable)));
    }

    @GetMapping("/stock")
    @Operation(summary = "List stock avatars", description = "Get all pre-made stock avatars")
    public ResponseEntity<ApiResponse<List<AvatarResponse>>> getStockAvatars(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(avatarService.getStockAvatars()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get avatar details")
    public ResponseEntity<ApiResponse<AvatarResponse>> getAvatar(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(avatarService.getAvatar(id, organizationId)));
    }

    @PostMapping
    @Operation(summary = "Create a new avatar")
    public ResponseEntity<ApiResponse<AvatarResponse>> createAvatar(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateAvatarRequest request) {
        return ResponseEntity.ok(ApiResponse.success(avatarService.createAvatar(organizationId, request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an avatar")
    public ResponseEntity<ApiResponse<AvatarResponse>> updateAvatar(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAvatarRequest request) {
        return ResponseEntity.ok(ApiResponse.success(avatarService.updateAvatar(id, organizationId, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an avatar")
    public ResponseEntity<ApiResponse<Void>> deleteAvatar(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        avatarService.deleteAvatar(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/analyze-photo")
    @Operation(summary = "Analyze photo for avatar creation",
            description = "Analyze a photo to determine if it meets requirements for instant avatar generation")
    public ResponseEntity<ApiResponse<PhotoAnalysisResponse>> analyzePhoto(
            @PathVariable UUID organizationId,
            @RequestBody AnalyzePhotoRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                avatarService.analyzePhoto(organizationId, request.getPhotoUrl())));
    }

    @GetMapping("/providers")
    @Operation(summary = "List avatar providers",
            description = "Get available AI providers for avatar generation")
    public ResponseEntity<ApiResponse<List<AiProviderResponse>>> getAvatarProviders(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(avatarService.getAvatarProviders(organizationId)));
    }

    @lombok.Data
    public static class AnalyzePhotoRequest {
        private String photoUrl;
    }
}
