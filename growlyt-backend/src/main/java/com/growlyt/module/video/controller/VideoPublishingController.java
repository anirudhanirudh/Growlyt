package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.VideoPublishingService;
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

/**
 * Controller for video publishing to social platforms.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/video/publishing")
@RequiredArgsConstructor
@Tag(name = "Video Publishing", description = "APIs for publishing videos to social platforms")
public class VideoPublishingController {

    private final VideoPublishingService publishingService;

    // ========== Platform Connections ==========

    @GetMapping("/connections")
    @Operation(summary = "List all platform connections",
            description = "Get all platform connections for the organization")
    public ResponseEntity<ApiResponse<List<VideoPlatformConnectionResponse>>> getConnections(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(publishingService.getConnections(organizationId)));
    }

    @GetMapping("/connections/connected")
    @Operation(summary = "List connected platforms",
            description = "Get only actively connected platforms")
    public ResponseEntity<ApiResponse<List<VideoPlatformConnectionResponse>>> getConnectedPlatforms(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(publishingService.getConnectedPlatforms(organizationId)));
    }

    @GetMapping("/connections/{id}")
    @Operation(summary = "Get connection details")
    public ResponseEntity<ApiResponse<VideoPlatformConnectionResponse>> getConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(publishingService.getConnection(id, organizationId)));
    }

    @PostMapping("/connections")
    @Operation(summary = "Connect a platform",
            description = "Connect a social platform using OAuth credentials")
    public ResponseEntity<ApiResponse<VideoPlatformConnectionResponse>> connectPlatform(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ConnectPlatformRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.connectPlatform(organizationId, request)));
    }

    @DeleteMapping("/connections/{id}")
    @Operation(summary = "Disconnect a platform",
            description = "Disconnect and remove credentials for a platform")
    public ResponseEntity<ApiResponse<Void>> disconnectPlatform(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        publishingService.disconnectPlatform(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/connections/{id}/test")
    @Operation(summary = "Test connection",
            description = "Test if a platform connection is still valid")
    public ResponseEntity<ApiResponse<VideoPublishingService.TestConnectionResponse>> testConnection(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.testConnection(id, organizationId)));
    }

    // ========== Published Videos ==========

    @GetMapping("/videos")
    @Operation(summary = "List published videos",
            description = "Get all published videos with optional platform filter")
    public ResponseEntity<ApiResponse<Page<PublishedVideoResponse>>> getPublishedVideos(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String platform,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.getPublishedVideos(organizationId, platform, pageable)));
    }

    @GetMapping("/videos/{id}")
    @Operation(summary = "Get published video details")
    public ResponseEntity<ApiResponse<PublishedVideoResponse>> getPublishedVideo(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.getPublishedVideo(id, organizationId)));
    }

    @GetMapping("/videos/top")
    @Operation(summary = "Get top performing videos",
            description = "Get videos ranked by view count")
    public ResponseEntity<ApiResponse<List<PublishedVideoResponse>>> getTopPerformingVideos(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.getTopPerformingVideos(organizationId, limit)));
    }

    @GetMapping("/projects/{projectId}/publications")
    @Operation(summary = "Get publications for project",
            description = "Get all platform publications for a specific project")
    public ResponseEntity<ApiResponse<List<PublishedVideoResponse>>> getPublicationsForProject(
            @PathVariable UUID organizationId,
            @PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.getPublicationsForProject(projectId, organizationId)));
    }

    @PostMapping("/publish")
    @Operation(summary = "Publish a video",
            description = "Publish a video project to a connected platform")
    public ResponseEntity<ApiResponse<PublishedVideoResponse>> publishVideo(
            @PathVariable UUID organizationId,
            @Valid @RequestBody PublishVideoRequest request) {
        return ResponseEntity.accepted().body(ApiResponse.success(
                publishingService.publishVideo(organizationId, request)));
    }

    @GetMapping("/videos/{id}/status")
    @Operation(summary = "Get publish status",
            description = "Check the current upload/publish status")
    public ResponseEntity<ApiResponse<VideoPublishingService.PublishStatusResponse>> getPublishStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.getPublishStatus(id, organizationId)));
    }

    @PostMapping("/videos/{id}/republish")
    @Operation(summary = "Republish a failed video",
            description = "Retry publishing a video that previously failed")
    public ResponseEntity<ApiResponse<PublishedVideoResponse>> republishVideo(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                publishingService.republishVideo(id, organizationId)));
    }

    @DeleteMapping("/videos/{id}")
    @Operation(summary = "Unpublish a video",
            description = "Remove a published video from the platform")
    public ResponseEntity<ApiResponse<Void>> unpublishVideo(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        publishingService.unpublishVideo(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
