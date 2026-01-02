package com.growlyt.module.enterprise.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.service.CollaborationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for collaboration (comments and tasks) APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Collaboration", description = "Comments and task assignment APIs")
public class CollaborationController {

    private final CollaborationService collaborationService;

    // ==================== Comments ====================

    /**
     * Get comments for a resource.
     */
    @GetMapping("/comments")
    @Operation(summary = "Get comments", description = "Get comments for a resource")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(
            @RequestParam String resourceType,
            @RequestParam UUID resourceId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<CommentResponse> response = collaborationService.getComments(
                principal.getOrganizationId(), resourceType, resourceId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create a comment.
     */
    @PostMapping("/comments")
    @Operation(summary = "Create comment", description = "Add a comment to a resource")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        CommentResponse response = collaborationService.createComment(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Comment added"));
    }

    /**
     * Update a comment.
     */
    @PutMapping("/comments/{id}")
    @Operation(summary = "Update comment", description = "Edit a comment")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable UUID id,
            @RequestBody String content,
            @AuthenticationPrincipal UserPrincipal principal) {
        CommentResponse response = collaborationService.updateComment(
                principal.getOrganizationId(), id, content, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Comment updated"));
    }

    /**
     * Delete a comment.
     */
    @DeleteMapping("/comments/{id}")
    @Operation(summary = "Delete comment", description = "Delete a comment")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        collaborationService.deleteComment(
                principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Comment deleted"));
    }

    /**
     * Resolve a comment.
     */
    @PostMapping("/comments/{id}/resolve")
    @Operation(summary = "Resolve comment", description = "Mark a comment as resolved")
    public ResponseEntity<ApiResponse<CommentResponse>> resolveComment(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        CommentResponse response = collaborationService.resolveComment(
                principal.getOrganizationId(), id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Comment resolved"));
    }

    // ==================== Tasks ====================

    /**
     * Get tasks for user.
     */
    @GetMapping("/tasks")
    @Operation(summary = "Get tasks", description = "Get tasks assigned to a user")
    public ResponseEntity<ApiResponse<PagedResponse<TaskResponse>>> getTasks(
            @RequestParam(required = false) UUID userId,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        UUID targetUserId = userId != null ? userId : principal.getUserId();
        PagedResponse<TaskResponse> response = collaborationService.getUserTasks(
                principal.getOrganizationId(), targetUserId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get tasks for a resource.
     */
    @GetMapping("/tasks/resource")
    @Operation(summary = "Get resource tasks", description = "Get tasks associated with a resource")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getResourceTasks(
            @RequestParam String resourceType,
            @RequestParam UUID resourceId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TaskResponse> response = collaborationService.getResourceTasks(
                principal.getOrganizationId(), resourceType, resourceId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Create a task.
     */
    @PostMapping("/tasks")
    @Operation(summary = "Create task", description = "Create a new task assignment")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TaskResponse response = collaborationService.createTask(
                principal.getOrganizationId(), request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Task created"));
    }

    /**
     * Update a task.
     */
    @PutMapping("/tasks/{id}")
    @Operation(summary = "Update task", description = "Update task details or status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable UUID id,
            @Valid @RequestBody TaskUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TaskResponse response = collaborationService.updateTask(
                principal.getOrganizationId(), id, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response, "Task updated"));
    }
}
