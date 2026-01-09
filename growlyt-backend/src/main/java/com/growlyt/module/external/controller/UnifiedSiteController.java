package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.UnifiedSiteDto;
import com.growlyt.module.external.service.UnifiedSiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Unified Sites (BE-356).
 * Provides a unified API for both Growlyt-hosted and external sites.
 *
 * IMPORTANT: This controller is the PRIMARY entry point for the unified sites experience.
 * Frontend should prefer these endpoints over separate /websites and /external-sites endpoints.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/sites")
@RequiredArgsConstructor
@Tag(name = "Unified Sites", description = "Unified view of all sites (Growlyt-hosted and external)")
public class UnifiedSiteController {

    private final UnifiedSiteService unifiedSiteService;

    @GetMapping
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'WEBSITE_READ') or @authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "List all sites", description = "Get all sites (both Growlyt-hosted and external) with optional filtering")
    public ResponseEntity<Page<UnifiedSiteDto.Response>> getSites(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) UnifiedSiteDto.HostingType hostingType,
            @RequestParam(required = false) UnifiedSiteDto.PlatformType platformType,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(required = false) Boolean verifiedOnly,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        UnifiedSiteDto.ListFilters filters = UnifiedSiteDto.ListFilters.builder()
                .hostingType(hostingType)
                .platformType(platformType)
                .activeOnly(activeOnly)
                .verifiedOnly(verifiedOnly)
                .searchQuery(search)
                .build();

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(unifiedSiteService.getSites(organizationId, filters, pageRequest));
    }

    @GetMapping("/{siteId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'WEBSITE_READ') or @authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get site details", description = "Get details of a specific site (auto-detects type)")
    public ResponseEntity<UnifiedSiteDto.Response> getSite(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(unifiedSiteService.getSite(organizationId, siteId));
    }

    @GetMapping("/selector")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'WEBSITE_READ') or @authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get site selector data", description = "Get data for site selector dropdown (grouped by type)")
    public ResponseEntity<UnifiedSiteDto.SelectorResponse> getSiteSelector(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(unifiedSiteService.getSiteSelector(organizationId));
    }

    @GetMapping("/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'WEBSITE_READ') or @authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get sites summary", description = "Get summary statistics for all sites")
    public ResponseEntity<UnifiedSiteDto.Summary> getSitesSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(unifiedSiteService.getSitesSummary(organizationId));
    }

    @GetMapping("/{siteId}/actions")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'WEBSITE_READ') or @authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get quick actions", description = "Get available quick actions for a site")
    public ResponseEntity<UnifiedSiteDto.QuickActions> getQuickActions(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(unifiedSiteService.getQuickActions(organizationId, siteId));
    }

    @GetMapping("/{siteId}/type")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'WEBSITE_READ') or @authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Detect site type", description = "Detect whether a site is Growlyt-hosted or external")
    public ResponseEntity<SiteTypeResponse> detectSiteType(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        UnifiedSiteDto.HostingType type = unifiedSiteService.detectSiteType(organizationId, siteId);
        return ResponseEntity.ok(new SiteTypeResponse(siteId, type));
    }

    /**
     * Simple response for site type detection.
     */
    public record SiteTypeResponse(UUID siteId, UnifiedSiteDto.HostingType hostingType) {}
}
