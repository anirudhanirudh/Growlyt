package com.growlyt.module.localseo.controller;

import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.service.LocationPageService;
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

import java.util.UUID;

/**
 * Controller for Location Page management.
 */
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/local-seo/location-pages")
@RequiredArgsConstructor
@Tag(name = "Location Pages", description = "Location page management APIs")
public class LocationPageController {

    private final LocationPageService locationPageService;

    @GetMapping
    @Operation(summary = "List location pages", description = "Returns paginated location pages with filtering options")
    public ResponseEntity<Page<LocationPageResponse>> getPages(
            @PathVariable("orgId") UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String pageType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LocationPageResponse> response = locationPageService.getPages(organizationId, status, pageType, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{pageId}")
    @Operation(summary = "Get location page", description = "Returns a specific location page")
    public ResponseEntity<LocationPageResponse> getPage(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId) {
        LocationPageResponse response = locationPageService.getPage(organizationId, pageId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create location page", description = "Creates a new location page")
    public ResponseEntity<LocationPageResponse> createPage(
            @PathVariable("orgId") UUID organizationId,
            @Valid @RequestBody CreateLocationPageRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        LocationPageResponse response = locationPageService.createPage(organizationId, request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{pageId}")
    @Operation(summary = "Update location page", description = "Updates an existing location page")
    public ResponseEntity<LocationPageResponse> updatePage(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId,
            @Valid @RequestBody UpdateLocationPageRequest request) {
        LocationPageResponse response = locationPageService.updatePage(organizationId, pageId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{pageId}")
    @Operation(summary = "Delete location page", description = "Deletes a location page")
    public ResponseEntity<Void> deletePage(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId) {
        locationPageService.deletePage(organizationId, pageId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{pageId}/publish")
    @Operation(summary = "Publish location page", description = "Publishes a draft location page")
    public ResponseEntity<LocationPageResponse> publishPage(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId) {
        LocationPageResponse response = locationPageService.publishPage(organizationId, pageId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{pageId}/unpublish")
    @Operation(summary = "Unpublish location page", description = "Unpublishes a published location page")
    public ResponseEntity<LocationPageResponse> unpublishPage(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId) {
        LocationPageResponse response = locationPageService.unpublishPage(organizationId, pageId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{pageId}/archive")
    @Operation(summary = "Archive location page", description = "Archives a location page")
    public ResponseEntity<LocationPageResponse> archivePage(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId) {
        LocationPageResponse response = locationPageService.archivePage(organizationId, pageId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{pageId}/generate-content")
    @Operation(summary = "Generate AI content", description = "Generates AI content for a location page")
    public ResponseEntity<LocationPageResponse> generateContent(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID pageId) {
        LocationPageResponse response = locationPageService.generateContent(organizationId, pageId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get page statistics", description = "Returns location page statistics")
    public ResponseEntity<LocationPageService.PageStats> getStats(
            @PathVariable("orgId") UUID organizationId) {
        LocationPageService.PageStats stats = locationPageService.getStats(organizationId);
        return ResponseEntity.ok(stats);
    }
}
