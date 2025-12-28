package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.SocialPostDto;
import com.growlyt.module.distribution.service.SocialPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Social Post Management (BE-191).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/posts")
@RequiredArgsConstructor
@Tag(name = "Social Posts", description = "Social media post creation, scheduling, and management")
public class SocialPostController {

    private final SocialPostService postService;

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get all posts", description = "Retrieve posts with optional filtering")
    public ResponseEntity<SocialPostDto.PageResponse> getPosts(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String platform,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(postService.getPosts(organizationId, status, platform, pageRequest));
    }

    @GetMapping("/{postId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get post by ID", description = "Retrieve a specific post")
    public ResponseEntity<SocialPostDto.Response> getPost(
            @PathVariable UUID organizationId,
            @PathVariable UUID postId) {
        return ResponseEntity.ok(postService.getPost(organizationId, postId));
    }

    @PostMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Create post", description = "Create a new social media post")
    public ResponseEntity<SocialPostDto.Response> createPost(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SocialPostDto.CreateRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(postService.createPost(organizationId, request, userId));
    }

    @PostMapping("/bulk")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Create bulk posts", description = "Create posts for multiple platforms at once")
    public ResponseEntity<List<SocialPostDto.Response>> createBulkPosts(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SocialPostDto.BulkCreateRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(postService.createBulkPosts(organizationId, request, userId));
    }

    @PutMapping("/{postId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update post", description = "Update a scheduled or draft post")
    public ResponseEntity<SocialPostDto.Response> updatePost(
            @PathVariable UUID organizationId,
            @PathVariable UUID postId,
            @Valid @RequestBody SocialPostDto.UpdateRequest request) {
        return ResponseEntity.ok(postService.updatePost(organizationId, postId, request));
    }

    @DeleteMapping("/{postId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Delete post", description = "Delete a post (only draft or scheduled)")
    public ResponseEntity<Void> deletePost(
            @PathVariable UUID organizationId,
            @PathVariable UUID postId) {
        postService.deletePost(organizationId, postId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{postId}/publish-now")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Publish post now", description = "Immediately publish a scheduled or draft post")
    public ResponseEntity<SocialPostDto.Response> publishNow(
            @PathVariable UUID organizationId,
            @PathVariable UUID postId) {
        return ResponseEntity.ok(postService.publishNow(organizationId, postId));
    }

    @PostMapping("/{postId}/retry")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Retry failed post", description = "Retry publishing a failed post")
    public ResponseEntity<SocialPostDto.Response> retryPost(
            @PathVariable UUID organizationId,
            @PathVariable UUID postId) {
        return ResponseEntity.ok(postService.retryPost(organizationId, postId));
    }

    @GetMapping("/calendar")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get calendar view", description = "Get posts organized by date for calendar view")
    public ResponseEntity<SocialPostDto.CalendarResponse> getCalendarView(
            @PathVariable UUID organizationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String platform) {
        return ResponseEntity.ok(postService.getCalendarView(organizationId, startDate, endDate, platform));
    }

    @GetMapping("/upcoming")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get upcoming posts", description = "Get the next scheduled posts")
    public ResponseEntity<List<SocialPostDto.Response>> getUpcomingPosts(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(postService.getUpcomingPosts(organizationId, limit));
    }

    @GetMapping("/optimal-times")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get optimal posting times", description = "Get AI-suggested optimal times for posting")
    public ResponseEntity<List<SocialPostDto.OptimalTimeSuggestion>> getOptimalTimes(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String platform) {
        return ResponseEntity.ok(postService.getOptimalTimes(organizationId, platform));
    }

    @PostMapping("/preview")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Preview post", description = "Get platform-specific preview of a post")
    public ResponseEntity<SocialPostDto.PreviewResponse> previewPost(
            @PathVariable UUID organizationId,
            @Valid @RequestBody SocialPostDto.PreviewRequest request) {
        return ResponseEntity.ok(postService.previewPost(request));
    }
}
