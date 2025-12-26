package com.growlyt.module.content.controller;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.service.ContentRefreshService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/refresh")
@RequiredArgsConstructor
@Tag(name = "Content Refresh", description = "Content refresh and update management APIs")
public class ContentRefreshController {

    private final ContentRefreshService refreshService;

    @GetMapping("/queue")
    @Operation(summary = "Get refresh queue for an organization")
    public ResponseEntity<Page<RefreshTaskResponse>> getRefreshQueue(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(refreshService.getRefreshQueue(organizationId, status, pageable));
    }

    @GetMapping("/tasks/{taskId}")
    @Operation(summary = "Get a specific refresh task")
    public ResponseEntity<RefreshTaskResponse> getRefreshTask(@PathVariable UUID taskId) {
        return ResponseEntity.ok(refreshService.getRefreshTask(taskId));
    }

    @GetMapping("/priority")
    @Operation(summary = "Get top priority refresh tasks")
    public ResponseEntity<List<RefreshTaskResponse>> getTopPriorityTasks(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(refreshService.getTopPriorityTasks(organizationId, limit));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get refresh statistics")
    public ResponseEntity<Map<String, Object>> getRefreshStats(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(refreshService.getRefreshStats(organizationId));
    }

    @PostMapping("/articles/{articleId}")
    @Operation(summary = "Create a refresh task for an article")
    public ResponseEntity<RefreshTaskResponse> createRefreshTask(
            @PathVariable UUID articleId,
            @RequestParam(defaultValue = "MANUAL") String triggerType,
            @RequestBody(required = false) Map<String, Object> details) {
        return ResponseEntity.ok(refreshService.createRefreshTask(articleId, triggerType, details));
    }

    @PostMapping("/tasks/{taskId}/apply")
    @Operation(summary = "Apply refresh to an article")
    public ResponseEntity<RefreshTaskResponse> applyRefresh(
            @PathVariable UUID taskId,
            @Valid @RequestBody ApplyRefreshRequest request) {
        return ResponseEntity.ok(refreshService.applyRefresh(taskId, request));
    }

    @PostMapping("/tasks/{taskId}/dismiss")
    @Operation(summary = "Dismiss a refresh task")
    public ResponseEntity<Void> dismissRefreshTask(@PathVariable UUID taskId) {
        refreshService.dismissRefreshTask(taskId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/scan")
    @Operation(summary = "Scan for content needing refresh")
    public ResponseEntity<Void> scanForRefresh(@PathVariable UUID organizationId) {
        // This triggers an immediate scan instead of waiting for scheduled job
        new Thread(() -> {
            try {
                refreshService.scanForStaleContent();
            } catch (Exception e) {
                // Log but don't fail the request
            }
        }).start();
        return ResponseEntity.accepted().build();
    }
}
