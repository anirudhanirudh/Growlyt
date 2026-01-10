package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.CmsPublishDto;
import com.growlyt.module.external.service.CmsPublishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for CMS Publishing API (BE-343).
 * Handles content publishing to external CMS platforms.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external/publish")
@RequiredArgsConstructor
@Tag(name = "CMS Publishing", description = "Publish content to external CMS platforms")
public class CmsPublishController {

    private final CmsPublishService publishService;

    // ==================== Publishing Operations ====================

    @PostMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Publish content", description = "Publish article to external CMS immediately")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Publish initiated"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Site or article not found")
    })
    public ResponseEntity<CmsPublishDto.Response> publish(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CmsPublishDto.PublishRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(publishService.publish(organizationId, request, userId));
    }

    @PostMapping("/schedule")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Schedule publish", description = "Schedule article for future publishing")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Publish scheduled"),
            @ApiResponse(responseCode = "400", description = "Invalid request or schedule time")
    })
    public ResponseEntity<CmsPublishDto.Response> schedulePublish(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CmsPublishDto.ScheduleRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(publishService.schedulePublish(organizationId, request, userId));
    }

    @GetMapping("/{publishId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get publish status", description = "Get detailed status of a publish operation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status retrieved"),
            @ApiResponse(responseCode = "404", description = "Publish log not found")
    })
    public ResponseEntity<CmsPublishDto.DetailedResponse> getPublishStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID publishId) {
        return ResponseEntity.ok(publishService.getPublishStatus(organizationId, publishId));
    }

    @PostMapping("/{publishId}/update")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Update published content", description = "Update content that was already published to CMS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Content updated"),
            @ApiResponse(responseCode = "400", description = "Content not published"),
            @ApiResponse(responseCode = "404", description = "Publish log not found")
    })
    public ResponseEntity<CmsPublishDto.Response> updatePublished(
            @PathVariable UUID organizationId,
            @PathVariable UUID publishId,
            @Valid @RequestBody CmsPublishDto.UpdateRequest request) {
        return ResponseEntity.ok(publishService.updatePublished(organizationId, publishId, request));
    }

    @PostMapping("/{publishId}/delete")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Delete from CMS", description = "Delete published content from external CMS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Content deleted"),
            @ApiResponse(responseCode = "400", description = "Content not published"),
            @ApiResponse(responseCode = "404", description = "Publish log not found")
    })
    public ResponseEntity<CmsPublishDto.Response> deletePublished(
            @PathVariable UUID organizationId,
            @PathVariable UUID publishId) {
        return ResponseEntity.ok(publishService.deletePublished(organizationId, publishId));
    }

    // ==================== History & Status ====================

    @GetMapping("/history")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get publish history", description = "Get publish history for the organization")
    public ResponseEntity<Page<CmsPublishDto.Response>> getPublishHistory(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(publishService.getPublishHistory(organizationId, pageable));
    }

    @GetMapping("/history/site/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get publish history by site", description = "Get publish history for a specific site")
    public ResponseEntity<Page<CmsPublishDto.Response>> getPublishHistoryBySite(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        return ResponseEntity.ok(publishService.getPublishHistoryBySite(organizationId, siteId, pageable));
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get publish summary", description = "Get summary of publish operations")
    public ResponseEntity<CmsPublishDto.Summary> getPublishSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(publishService.getPublishSummary(organizationId));
    }

    @GetMapping("/article/{articleId}/status")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get article publish status", description = "Get publish status of an article across all sites")
    public ResponseEntity<CmsPublishDto.ArticlePublishStatus> getArticlePublishStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID articleId) {
        return ResponseEntity.ok(publishService.getArticlePublishStatus(organizationId, articleId));
    }

    // ==================== WordPress Taxonomy Endpoints ====================

    @GetMapping("/sites/{siteId}/wordpress/categories")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get WordPress categories", description = "Get all categories from a WordPress site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categories retrieved"),
            @ApiResponse(responseCode = "404", description = "Site not found or not connected")
    })
    public ResponseEntity<java.util.List<CmsPublishDto.WordPressCategory>> getWordPressCategories(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(publishService.getWordPressCategories(organizationId, siteId));
    }

    @GetMapping("/sites/{siteId}/wordpress/tags")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get WordPress tags", description = "Get all tags from a WordPress site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tags retrieved"),
            @ApiResponse(responseCode = "404", description = "Site not found or not connected")
    })
    public ResponseEntity<java.util.List<CmsPublishDto.WordPressTag>> getWordPressTags(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(publishService.getWordPressTags(organizationId, siteId));
    }

    @PostMapping("/sites/{siteId}/wordpress/categories")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Create WordPress category", description = "Create a new category in WordPress")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Category created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Site not found or not connected")
    })
    public ResponseEntity<CmsPublishDto.WordPressCategory> createWordPressCategory(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody CmsPublishDto.CreateCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(publishService.createWordPressCategory(organizationId, siteId, request));
    }

    @PostMapping("/sites/{siteId}/wordpress/media")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Upload media from URL", description = "Upload media to WordPress from a URL")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Media uploaded"),
            @ApiResponse(responseCode = "400", description = "Invalid URL or upload failed"),
            @ApiResponse(responseCode = "404", description = "Site not found or not connected")
    })
    public ResponseEntity<CmsPublishDto.MediaUploadResponse> uploadMedia(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam String imageUrl) {
        return ResponseEntity.ok(publishService.uploadMediaFromUrl(organizationId, siteId, imageUrl));
    }
}
