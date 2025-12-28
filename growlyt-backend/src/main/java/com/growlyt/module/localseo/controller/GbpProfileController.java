package com.growlyt.module.localseo.controller;

import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.service.GbpPostService;
import com.growlyt.module.localseo.service.GbpProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for GBP Profile management.
 */
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/local-seo/gbp")
@RequiredArgsConstructor
@Tag(name = "GBP Profiles", description = "Google Business Profile management APIs")
public class GbpProfileController {

    private final GbpProfileService gbpProfileService;
    private final GbpPostService gbpPostService;

    // ==================== Profile Endpoints ====================

    @GetMapping("/profiles")
    @Operation(summary = "List GBP profiles", description = "Returns all GBP profiles for the organization")
    public ResponseEntity<List<GbpProfileResponse>> getProfiles(
            @PathVariable("orgId") UUID organizationId) {
        List<GbpProfileResponse> profiles = gbpProfileService.getProfiles(organizationId);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/profiles/{profileId}")
    @Operation(summary = "Get GBP profile", description = "Returns a specific GBP profile")
    public ResponseEntity<GbpProfileResponse> getProfile(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId) {
        GbpProfileResponse profile = gbpProfileService.getProfile(organizationId, profileId);
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/profiles")
    @Operation(summary = "Create GBP profile", description = "Creates a new GBP profile")
    public ResponseEntity<GbpProfileResponse> createProfile(
            @PathVariable("orgId") UUID organizationId,
            @Valid @RequestBody CreateGbpProfileRequest request) {
        GbpProfileResponse profile = gbpProfileService.createProfile(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(profile);
    }

    @PutMapping("/profiles/{profileId}")
    @Operation(summary = "Update GBP profile", description = "Updates an existing GBP profile")
    public ResponseEntity<GbpProfileResponse> updateProfile(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @Valid @RequestBody UpdateGbpProfileRequest request) {
        GbpProfileResponse profile = gbpProfileService.updateProfile(organizationId, profileId, request);
        return ResponseEntity.ok(profile);
    }

    @DeleteMapping("/profiles/{profileId}")
    @Operation(summary = "Delete GBP profile", description = "Deletes a GBP profile")
    public ResponseEntity<Void> deleteProfile(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId) {
        gbpProfileService.deleteProfile(organizationId, profileId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/profiles/{profileId}/sync")
    @Operation(summary = "Sync with Google", description = "Syncs profile data with Google Business Profile")
    public ResponseEntity<GbpProfileResponse> syncWithGoogle(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId) {
        GbpProfileResponse profile = gbpProfileService.syncWithGoogle(organizationId, profileId);
        return ResponseEntity.ok(profile);
    }

    // ==================== Post Endpoints ====================

    @GetMapping("/profiles/{profileId}/posts")
    @Operation(summary = "List GBP posts", description = "Returns paginated posts for a GBP profile")
    public ResponseEntity<Page<GbpPostResponse>> getPosts(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GbpPostResponse> posts = gbpPostService.getPosts(organizationId, profileId, pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/profiles/{profileId}/posts/{postId}")
    @Operation(summary = "Get GBP post", description = "Returns a specific GBP post")
    public ResponseEntity<GbpPostResponse> getPost(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @PathVariable UUID postId) {
        GbpPostResponse post = gbpPostService.getPost(organizationId, profileId, postId);
        return ResponseEntity.ok(post);
    }

    @PostMapping("/profiles/{profileId}/posts")
    @Operation(summary = "Create GBP post", description = "Creates a new GBP post")
    public ResponseEntity<GbpPostResponse> createPost(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @Valid @RequestBody CreateGbpPostRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        GbpPostResponse post = gbpPostService.createPost(organizationId, profileId, request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @PutMapping("/profiles/{profileId}/posts/{postId}")
    @Operation(summary = "Update GBP post", description = "Updates an existing GBP post")
    public ResponseEntity<GbpPostResponse> updatePost(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @PathVariable UUID postId,
            @Valid @RequestBody CreateGbpPostRequest request) {
        GbpPostResponse post = gbpPostService.updatePost(organizationId, profileId, postId, request);
        return ResponseEntity.ok(post);
    }

    @PostMapping("/profiles/{profileId}/posts/{postId}/publish")
    @Operation(summary = "Publish GBP post", description = "Publishes a draft post to Google")
    public ResponseEntity<GbpPostResponse> publishPost(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @PathVariable UUID postId) {
        GbpPostResponse post = gbpPostService.publishPost(organizationId, profileId, postId);
        return ResponseEntity.ok(post);
    }

    @DeleteMapping("/profiles/{profileId}/posts/{postId}")
    @Operation(summary = "Delete GBP post", description = "Deletes a GBP post")
    public ResponseEntity<Void> deletePost(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId,
            @PathVariable UUID postId) {
        gbpPostService.deletePost(organizationId, profileId, postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profiles/{profileId}/posts/stats")
    @Operation(summary = "Get post statistics", description = "Returns post engagement statistics")
    public ResponseEntity<GbpPostService.PostStats> getPostStats(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID profileId) {
        GbpPostService.PostStats stats = gbpPostService.getPostStats(organizationId, profileId);
        return ResponseEntity.ok(stats);
    }
}
