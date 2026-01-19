package com.growlyt.module.video.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.video.dto.*;
import com.growlyt.module.video.service.VideoGenerationService;
import com.growlyt.module.video.service.VideoProjectService;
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
@RequestMapping("/api/v1/organizations/{organizationId}/video/projects")
@RequiredArgsConstructor
@Tag(name = "Video Projects", description = "Video project management APIs")
public class VideoProjectController {

    private final VideoProjectService projectService;
    private final VideoGenerationService generationService;

    @GetMapping
    @Operation(summary = "List video projects")
    public ResponseEntity<ApiResponse<Page<VideoProjectResponse>>> getProjects(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String videoType,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.getProjects(organizationId, status, videoType, search, pageable)));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent projects")
    public ResponseEntity<ApiResponse<List<VideoProjectResponse>>> getRecentProjects(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.getRecentProjects(organizationId, limit)));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get video statistics")
    public ResponseEntity<ApiResponse<VideoStatsResponse>> getStats(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getStats(organizationId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project details")
    public ResponseEntity<ApiResponse<VideoProjectResponse>> getProject(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getProject(id, organizationId)));
    }

    @PostMapping
    @Operation(summary = "Create a new video project")
    public ResponseEntity<ApiResponse<VideoProjectResponse>> createProject(
            @PathVariable UUID organizationId,
            @RequestAttribute(name = "userId", required = false) UUID userId,
            @Valid @RequestBody CreateVideoProjectRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.createProject(organizationId, userId, request)));
    }

    @PostMapping("/from-article")
    @Operation(summary = "Create video from article",
            description = "Create a new video project from an existing article with auto-generated script")
    public ResponseEntity<ApiResponse<VideoProjectResponse>> createFromArticle(
            @PathVariable UUID organizationId,
            @RequestAttribute(name = "userId", required = false) UUID userId,
            @Valid @RequestBody CreateFromArticleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.createFromArticle(organizationId, userId, request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project")
    public ResponseEntity<ApiResponse<VideoProjectResponse>> updateProject(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateVideoProjectRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.updateProject(id, organizationId, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        projectService.deleteProject(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    // Generation endpoints

    @PostMapping("/{id}/generate")
    @Operation(summary = "Start video generation",
            description = "Trigger async video generation for a project")
    public ResponseEntity<ApiResponse<VideoGenerationStatusResponse>> startGeneration(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.accepted().body(ApiResponse.success(
                generationService.startGeneration(id, organizationId)));
    }

    @GetMapping("/{id}/generate/status")
    @Operation(summary = "Get generation status",
            description = "Check the current status of video generation")
    public ResponseEntity<ApiResponse<VideoGenerationStatusResponse>> getGenerationStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                generationService.getGenerationStatus(id, organizationId)));
    }

    @PostMapping("/{id}/generate/cancel")
    @Operation(summary = "Cancel generation",
            description = "Cancel an ongoing video generation")
    public ResponseEntity<ApiResponse<Void>> cancelGeneration(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        generationService.cancelGeneration(id, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    // Scene endpoints

    @GetMapping("/{id}/scenes")
    @Operation(summary = "List project scenes")
    public ResponseEntity<ApiResponse<List<VideoSceneResponse>>> getScenes(
            @PathVariable UUID organizationId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.getScenes(id, organizationId)));
    }

    @PostMapping("/{id}/scenes")
    @Operation(summary = "Add a scene to project")
    public ResponseEntity<ApiResponse<VideoSceneResponse>> addScene(
            @PathVariable UUID organizationId,
            @PathVariable UUID id,
            @Valid @RequestBody CreateVideoSceneRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.addScene(id, organizationId, request)));
    }

    @PutMapping("/{projectId}/scenes/{sceneId}")
    @Operation(summary = "Update a scene")
    public ResponseEntity<ApiResponse<VideoSceneResponse>> updateScene(
            @PathVariable UUID organizationId,
            @PathVariable UUID projectId,
            @PathVariable UUID sceneId,
            @Valid @RequestBody CreateVideoSceneRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                projectService.updateScene(sceneId, organizationId, request)));
    }

    @DeleteMapping("/{projectId}/scenes/{sceneId}")
    @Operation(summary = "Delete a scene")
    public ResponseEntity<ApiResponse<Void>> deleteScene(
            @PathVariable UUID organizationId,
            @PathVariable UUID projectId,
            @PathVariable UUID sceneId) {
        projectService.deleteScene(sceneId, organizationId);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
