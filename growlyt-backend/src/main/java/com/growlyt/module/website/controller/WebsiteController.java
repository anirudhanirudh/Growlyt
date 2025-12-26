package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.WebsiteService;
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
 * REST controller for website management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/websites")
@RequiredArgsConstructor
@Tag(name = "Websites", description = "Website management APIs")
public class WebsiteController {

    private final WebsiteService websiteService;

    /**
     * List all websites for the organization.
     */
    @GetMapping
    @Operation(summary = "List websites", description = "Get all websites for the current organization")
    public ResponseEntity<ApiResponse<PagedResponse<WebsiteListResponse>>> listWebsites(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<WebsiteListResponse> websites = websiteService.listWebsites(
                principal.getOrganizationId(), pageable);

        PagedResponse<WebsiteListResponse> response = PagedResponse.from(websites);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get all websites (no pagination) for quick access.
     */
    @GetMapping("/all")
    @Operation(summary = "Get all websites", description = "Get all websites without pagination")
    public ResponseEntity<ApiResponse<List<WebsiteListResponse>>> getAllWebsites(
            @AuthenticationPrincipal UserPrincipal principal) {

        List<WebsiteListResponse> websites = websiteService.getAllWebsites(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(websites));
    }

    /**
     * Get website by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get website", description = "Get website details by ID")
    public ResponseEntity<ApiResponse<WebsiteResponse>> getWebsite(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        WebsiteResponse website = websiteService.getWebsite(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(website));
    }

    /**
     * Create a new website.
     */
    @PostMapping
    @Operation(summary = "Create website", description = "Create a new website")
    public ResponseEntity<ApiResponse<WebsiteResponse>> createWebsite(
            @Valid @RequestBody CreateWebsiteRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        WebsiteResponse website = websiteService.createWebsite(request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(website, "Website created successfully"));
    }

    /**
     * Update a website.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update website", description = "Update website settings")
    public ResponseEntity<ApiResponse<WebsiteResponse>> updateWebsite(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWebsiteRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        WebsiteResponse website = websiteService.updateWebsite(id, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(website, "Website updated successfully"));
    }

    /**
     * Delete a website.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete website", description = "Delete/archive a website")
    public ResponseEntity<ApiResponse<Void>> deleteWebsite(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean confirm,
            @AuthenticationPrincipal UserPrincipal principal) {

        // For published websites, require confirmation
        WebsiteResponse existing = websiteService.getWebsite(id, principal.getOrganizationId());
        if (existing.getStatus().name().equals("PUBLISHED") && !confirm) {
            throw new com.growlyt.common.exception.BusinessException(
                    "CONFIRMATION_REQUIRED",
                    "This website is published. Add ?confirm=true to confirm deletion.");
        }

        websiteService.deleteWebsite(id, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Website deleted successfully"));
    }

    /**
     * Check subdomain availability.
     */
    @GetMapping("/check-subdomain")
    @Operation(summary = "Check subdomain", description = "Check if a subdomain is available")
    public ResponseEntity<ApiResponse<SubdomainCheckResponse>> checkSubdomain(
            @Parameter(description = "Subdomain to check")
            @RequestParam String subdomain) {

        boolean available = websiteService.isSubdomainAvailable(subdomain);
        SubdomainCheckResponse response = SubdomainCheckResponse.builder()
                .subdomain(subdomain.toLowerCase())
                .available(available)
                .message(available ? "Subdomain is available" : "Subdomain is already taken")
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get website count for organization.
     */
    @GetMapping("/count")
    @Operation(summary = "Get website count", description = "Get the number of websites for the organization")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getWebsiteCount(
            @AuthenticationPrincipal UserPrincipal principal) {

        Map<String, Long> counts = websiteService.getWebsiteCountByType(principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(counts));
    }

    /**
     * Response DTO for subdomain check.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SubdomainCheckResponse {
        private String subdomain;
        private boolean available;
        private String message;
    }
}
