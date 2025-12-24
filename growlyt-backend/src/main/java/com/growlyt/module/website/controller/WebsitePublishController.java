package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.WebsitePublishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for website publishing operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/websites/{websiteId}")
@RequiredArgsConstructor
@Tag(name = "Website Publishing", description = "Website publishing and deployment APIs")
public class WebsitePublishController {

    private final WebsitePublishService publishService;

    /**
     * Publish a website.
     */
    @PostMapping("/publish")
    @Operation(summary = "Publish website", description = "Deploy website to production")
    public ResponseEntity<ApiResponse<PublishResponse>> publishWebsite(
            @PathVariable UUID websiteId,
            @Valid @RequestBody(required = false) PublishRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        // Default request if none provided
        if (request == null) {
            request = PublishRequest.builder().build();
        }

        PublishResponse response = publishService.publishWebsite(
                websiteId, request, principal.getOrganizationId());

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(response, "Publishing started"));
    }

    /**
     * Get publish status.
     */
    @GetMapping("/publish/{publishId}")
    @Operation(summary = "Get publish status", description = "Get status of a publish operation")
    public ResponseEntity<ApiResponse<PublishResponse>> getPublishStatus(
            @PathVariable UUID websiteId,
            @PathVariable UUID publishId,
            @AuthenticationPrincipal UserPrincipal principal) {

        PublishResponse response = publishService.getPublishStatus(
                websiteId, publishId, principal.getOrganizationId());

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Unpublish a website.
     */
    @PostMapping("/unpublish")
    @Operation(summary = "Unpublish website", description = "Take website offline (keeps content)")
    public ResponseEntity<ApiResponse<Void>> unpublishWebsite(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        publishService.unpublishWebsite(websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Website unpublished successfully"));
    }

    /**
     * Get preview URL.
     */
    @GetMapping("/preview")
    @Operation(summary = "Get preview URL", description = "Get preview/staging URL for the website")
    public ResponseEntity<ApiResponse<WebsitePublishService.PreviewResponse>> getPreviewUrl(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        WebsitePublishService.PreviewResponse response = publishService.getPreviewUrl(
                websiteId, principal.getOrganizationId());

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get publish history.
     */
    @GetMapping("/publish-history")
    @Operation(summary = "Get publish history", description = "Get deployment history with versions")
    public ResponseEntity<ApiResponse<PagedResponse<PublishHistoryResponse>>> getPublishHistory(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PublishHistoryResponse> history = publishService.getPublishHistory(
                websiteId, principal.getOrganizationId(), pageable);

        PagedResponse<PublishHistoryResponse> response = PagedResponse.from(history);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get recent publish history.
     */
    @GetMapping("/publish-history/recent")
    @Operation(summary = "Get recent publish history", description = "Get last 10 deployments")
    public ResponseEntity<ApiResponse<List<PublishHistoryResponse>>> getRecentPublishHistory(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<PublishHistoryResponse> history = publishService.getRecentPublishHistory(
                websiteId, principal.getOrganizationId());

        return ResponseEntity.ok(ApiResponse.success(history));
    }

    /**
     * Rollback to a previous version.
     */
    @PostMapping("/rollback/{version}")
    @Operation(summary = "Rollback to version", description = "Restore website to a previous published version")
    public ResponseEntity<ApiResponse<PublishResponse>> rollbackToVersion(
            @PathVariable UUID websiteId,
            @PathVariable Integer version,
            @AuthenticationPrincipal UserPrincipal principal) {

        PublishResponse response = publishService.rollbackToVersion(
                websiteId, version, principal.getOrganizationId());

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(response, "Rollback started"));
    }
}
