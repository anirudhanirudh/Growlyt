package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.ExternalContentDto;
import com.growlyt.module.external.service.ExternalContentIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for External Site Content Integration (BE-348).
 * Enables content intelligence features for external sites.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external-sites/{siteId}/content")
@RequiredArgsConstructor
@Tag(name = "External Content", description = "Content intelligence for external sites")
public class ExternalContentController {

    private final ExternalContentIntegrationService contentService;

    @PostMapping("/generate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Generate content for external site",
            description = "Generate AI content for external site with optional auto-publish")
    public ResponseEntity<ExternalContentDto.GenerationResponse> generateContent(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalContentDto.GenerateRequest request) {

        return ResponseEntity.ok(contentService.generateForExternalSite(organizationId, siteId, request));
    }

    @PostMapping("/briefs")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_WRITE')")
    @Operation(summary = "Create content brief for external site",
            description = "Create a content brief targeting external site keywords")
    public ResponseEntity<ExternalContentDto.BriefResponse> createBrief(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalContentDto.CreateBriefRequest request) {

        return ResponseEntity.ok(contentService.createBriefForExternalSite(organizationId, siteId, request));
    }

    @GetMapping("/briefs")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get content briefs for external site",
            description = "List all content briefs for an external site")
    public ResponseEntity<List<ExternalContentDto.BriefResponse>> getBriefs(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(contentService.getBriefsForExternalSite(organizationId, siteId));
    }

    @GetMapping("/calendar")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get content calendar for external site",
            description = "Get content calendar with scheduled posts for external site")
    public ResponseEntity<ExternalContentDto.CalendarResponse> getCalendar(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        YearMonth yearMonth = (year != null && month != null) ?
                YearMonth.of(year, month) : YearMonth.now();

        return ResponseEntity.ok(contentService.getExternalSiteCalendar(organizationId, siteId, yearMonth));
    }

    @PostMapping("/keywords/research")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Research keywords for external site",
            description = "Perform keyword research for external site domain")
    public ResponseEntity<ExternalContentDto.KeywordResearchResponse> researchKeywords(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalContentDto.KeywordResearchRequest request) {

        return ResponseEntity.ok(contentService.researchKeywordsForSite(organizationId, siteId, request));
    }

    @GetMapping("/keywords/clusters")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Get keyword clusters for external site",
            description = "Get keyword clusters organized for content strategy")
    public ResponseEntity<ExternalContentDto.KeywordClusterResponse> getKeywordClusters(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {

        return ResponseEntity.ok(contentService.getKeywordClusters(organizationId, siteId));
    }

    @PostMapping("/refresh-analysis")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'EXTERNAL_READ')")
    @Operation(summary = "Analyze content for refresh",
            description = "Identify outdated content on external site that needs refreshing")
    public ResponseEntity<ExternalContentDto.RefreshAnalysisResponse> analyzeRefresh(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestBody(required = false) ExternalContentDto.RefreshAnalysisRequest request) {

        if (request == null) {
            request = new ExternalContentDto.RefreshAnalysisRequest();
        }
        return ResponseEntity.ok(contentService.analyzeContentRefresh(organizationId, siteId, request));
    }
}
