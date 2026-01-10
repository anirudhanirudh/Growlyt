package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.ExternalSiteDto;
import com.growlyt.module.external.entity.ExternalSiteType;
import com.growlyt.module.external.service.ExternalSiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for External Site Management (BE-341).
 * Handles registration, management, and verification of external websites.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external-sites")
@RequiredArgsConstructor
@Tag(name = "External Sites", description = "External website registration and management")
public class ExternalSiteController {

    private final ExternalSiteService externalSiteService;

    // ==================== CRUD Operations ====================

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "List external sites", description = "Get all external sites for the organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sites retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Page<ExternalSiteDto.Response>> getExternalSites(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(externalSiteService.getExternalSites(organizationId, pageable));
    }

    @GetMapping("/active")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "List active external sites", description = "Get only active external sites")
    public ResponseEntity<List<ExternalSiteDto.Response>> getActiveExternalSites(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(externalSiteService.getActiveExternalSites(organizationId));
    }

    @GetMapping("/list")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get site list items", description = "Get simplified site list for selectors/dropdowns")
    public ResponseEntity<List<ExternalSiteDto.ListItem>> getSiteListItems(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(externalSiteService.getSiteListItems(organizationId));
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get sites summary", description = "Get summary statistics for external sites")
    public ResponseEntity<ExternalSiteDto.Summary> getSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(externalSiteService.getSummary(organizationId));
    }

    @GetMapping("/search")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Search external sites", description = "Search sites by name")
    public ResponseEntity<Page<ExternalSiteDto.Response>> searchSites(
            @PathVariable UUID organizationId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(externalSiteService.searchSites(organizationId, query, pageable));
    }

    @GetMapping("/by-type/{siteType}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get sites by type", description = "Get sites filtered by CMS type")
    public ResponseEntity<List<ExternalSiteDto.Response>> getSitesByType(
            @PathVariable UUID organizationId,
            @PathVariable ExternalSiteType siteType) {
        return ResponseEntity.ok(externalSiteService.getSitesByType(organizationId, siteType));
    }

    @GetMapping("/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get external site", description = "Get details of a specific external site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Site retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Site not found")
    })
    public ResponseEntity<ExternalSiteDto.Response> getExternalSite(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(externalSiteService.getExternalSite(organizationId, siteId));
    }

    @PostMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Register external site", description = "Register a new external website")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Site registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "409", description = "Site URL already exists")
    })
    public ResponseEntity<ExternalSiteDto.Response> createExternalSite(
            @PathVariable UUID organizationId,
            @Valid @RequestBody ExternalSiteDto.CreateRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(externalSiteService.createExternalSite(organizationId, request, userId));
    }

    @PutMapping("/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Update external site", description = "Update an external site's settings")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Site updated successfully"),
            @ApiResponse(responseCode = "404", description = "Site not found")
    })
    public ResponseEntity<ExternalSiteDto.Response> updateExternalSite(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalSiteDto.UpdateRequest request) {
        return ResponseEntity.ok(externalSiteService.updateExternalSite(organizationId, siteId, request));
    }

    @DeleteMapping("/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Delete external site", description = "Remove an external site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Site deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Site not found")
    })
    public ResponseEntity<Void> deleteExternalSite(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        externalSiteService.deleteExternalSite(organizationId, siteId);
        return ResponseEntity.noContent().build();
    }

    // ==================== CMS Detection ====================

    @PostMapping("/{siteId}/detect")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Detect CMS type", description = "Auto-detect the CMS type and capabilities of the site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detection completed"),
            @ApiResponse(responseCode = "404", description = "Site not found")
    })
    public ResponseEntity<ExternalSiteDto.CmsDetectionResponse> detectCms(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(externalSiteService.detectCms(organizationId, siteId));
    }

    @PostMapping("/detect-url")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Detect CMS from URL", description = "Detect CMS type from a URL without creating a site")
    public ResponseEntity<ExternalSiteDto.CmsDetectionResponse> detectCmsFromUrl(
            @PathVariable UUID organizationId,
            @RequestParam @Parameter(description = "URL to check") String url) {
        return ResponseEntity.ok(externalSiteService.detectCmsFromUrl(url));
    }

    // ==================== Verification ====================

    @PostMapping("/{siteId}/verify/init")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Initiate verification", description = "Start the site ownership verification process")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verification initiated"),
            @ApiResponse(responseCode = "404", description = "Site not found"),
            @ApiResponse(responseCode = "400", description = "Site already verified")
    })
    public ResponseEntity<ExternalSiteDto.VerificationInitResponse> initiateVerification(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalSiteDto.VerificationInitRequest request) {
        return ResponseEntity.ok(externalSiteService.initiateVerification(organizationId, siteId, request));
    }

    @PostMapping("/{siteId}/verify")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Verify site ownership", description = "Check and complete site ownership verification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verification check completed"),
            @ApiResponse(responseCode = "404", description = "Site not found"),
            @ApiResponse(responseCode = "400", description = "Verification not initiated")
    })
    public ResponseEntity<ExternalSiteDto.VerificationCheckResponse> verifyOwnership(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(externalSiteService.verifyOwnership(organizationId, siteId));
    }
}
