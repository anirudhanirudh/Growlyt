package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.WebsitePageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for website page management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/websites/{websiteId}/pages")
@RequiredArgsConstructor
@Tag(name = "Website Pages", description = "Website page management APIs")
public class WebsitePageController {

    private final WebsitePageService pageService;

    /**
     * List all pages for a website.
     */
    @GetMapping
    @Operation(summary = "List pages", description = "Get all pages for a website")
    public ResponseEntity<ApiResponse<List<PageListResponse>>> listPages(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<PageListResponse> pages = pageService.listPages(websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(pages));
    }

    /**
     * List pages with pagination.
     */
    @GetMapping("/paginated")
    @Operation(summary = "List pages paginated", description = "Get pages with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<PageListResponse>>> listPagesPaginated(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "sortOrder") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<PageListResponse> pages = pageService.listPagesPaginated(
                websiteId, principal.getOrganizationId(), pageable);

        PagedResponse<PageListResponse> response = PagedResponse.from(pages);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get navigation pages.
     */
    @GetMapping("/navigation")
    @Operation(summary = "Get navigation pages", description = "Get pages included in navigation")
    public ResponseEntity<ApiResponse<List<PageListResponse>>> getNavigationPages(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<PageListResponse> pages = pageService.getNavigationPages(
                websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(pages));
    }

    /**
     * Get pages with unpublished changes.
     */
    @GetMapping("/unpublished")
    @Operation(summary = "Get unpublished pages", description = "Get pages with unpublished changes")
    public ResponseEntity<ApiResponse<List<PageListResponse>>> getUnpublishedPages(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<PageListResponse> pages = pageService.getUnpublishedPages(
                websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(pages));
    }

    /**
     * Get page by ID.
     */
    @GetMapping("/{pageId}")
    @Operation(summary = "Get page", description = "Get page details by ID")
    public ResponseEntity<ApiResponse<PageResponse>> getPage(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @AuthenticationPrincipal UserPrincipal principal) {

        PageResponse page = pageService.getPage(websiteId, pageId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * Create a new page.
     */
    @PostMapping
    @Operation(summary = "Create page", description = "Create a new page")
    public ResponseEntity<ApiResponse<PageResponse>> createPage(
            @PathVariable UUID websiteId,
            @Valid @RequestBody CreatePageRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        PageResponse page = pageService.createPage(websiteId, request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(page, "Page created successfully"));
    }

    /**
     * Update a page.
     */
    @PutMapping("/{pageId}")
    @Operation(summary = "Update page", description = "Update page content and settings")
    public ResponseEntity<ApiResponse<PageResponse>> updatePage(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @Valid @RequestBody UpdatePageRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        PageResponse page = pageService.updatePage(websiteId, pageId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(page, "Page updated successfully"));
    }

    /**
     * Delete a page.
     */
    @DeleteMapping("/{pageId}")
    @Operation(summary = "Delete page", description = "Delete a page")
    public ResponseEntity<ApiResponse<Void>> deletePage(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @AuthenticationPrincipal UserPrincipal principal) {

        pageService.deletePage(websiteId, pageId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Page deleted successfully"));
    }

    /**
     * Duplicate a page.
     */
    @PostMapping("/{pageId}/duplicate")
    @Operation(summary = "Duplicate page", description = "Create a copy of an existing page")
    public ResponseEntity<ApiResponse<PageResponse>> duplicatePage(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @Valid @RequestBody(required = false) DuplicatePageRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        // Default request if none provided
        if (request == null) {
            request = DuplicatePageRequest.builder().build();
        }

        PageResponse page = pageService.duplicatePage(
                websiteId, pageId, request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(page, "Page duplicated successfully"));
    }

    /**
     * Reorder pages.
     */
    @PutMapping("/reorder")
    @Operation(summary = "Reorder pages", description = "Update page sort order")
    public ResponseEntity<ApiResponse<List<PageListResponse>>> reorderPages(
            @PathVariable UUID websiteId,
            @Valid @RequestBody ReorderPagesRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<PageListResponse> pages = pageService.reorderPages(
                websiteId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(pages, "Pages reordered successfully"));
    }

    /**
     * Publish a page.
     */
    @PostMapping("/{pageId}/publish")
    @Operation(summary = "Publish page", description = "Publish a single page")
    public ResponseEntity<ApiResponse<PageResponse>> publishPage(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @AuthenticationPrincipal UserPrincipal principal) {

        PageResponse page = pageService.publishPage(websiteId, pageId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(page, "Page published successfully"));
    }

    /**
     * Unpublish a page.
     */
    @PostMapping("/{pageId}/unpublish")
    @Operation(summary = "Unpublish page", description = "Set page back to draft")
    public ResponseEntity<ApiResponse<PageResponse>> unpublishPage(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @AuthenticationPrincipal UserPrincipal principal) {

        PageResponse page = pageService.unpublishPage(websiteId, pageId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(page, "Page unpublished successfully"));
    }

    /**
     * Get page count for website.
     */
    @GetMapping("/count")
    @Operation(summary = "Get page count", description = "Get the number of pages for a website")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getPageCount(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        long count = pageService.getPageCount(websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("count", count)));
    }
}
