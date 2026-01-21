package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.ExternalPageDto;
import com.growlyt.module.external.dto.ExternalSeoAuditDto;
import com.growlyt.module.external.dto.ExternalSeoIssueDto;
import com.growlyt.module.external.service.ExternalSeoAuditService;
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
 * REST Controller for External SEO Audit API (BE-344).
 * Handles SEO crawling and auditing for external websites.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/external-sites/{siteId}/seo")
@RequiredArgsConstructor
@Tag(name = "External SEO", description = "SEO auditing for external websites")
public class ExternalSeoController {

    private final ExternalSeoAuditService auditService;

    // ==================== Audit Operations ====================

    @PostMapping("/audits/start")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_WRITE')")
    @Operation(summary = "Start SEO audit", description = "Start an SEO audit for an external site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Audit started"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Site not found"),
            @ApiResponse(responseCode = "409", description = "Audit already in progress")
    })
    public ResponseEntity<ExternalSeoAuditDto.Response> startAudit(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @Valid @RequestBody ExternalSeoAuditDto.StartRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        request.setExternalSiteId(siteId);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(auditService.startAudit(organizationId, request, userId));
    }

    @GetMapping("/audits/{auditId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get audit results", description = "Get SEO audit results")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Audit retrieved"),
            @ApiResponse(responseCode = "404", description = "Audit not found")
    })
    public ResponseEntity<ExternalSeoAuditDto.Response> getAudit(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID auditId) {
        return ResponseEntity.ok(auditService.getAudit(organizationId, auditId));
    }

    @PostMapping("/audits/{auditId}/cancel")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_WRITE')")
    @Operation(summary = "Cancel audit", description = "Cancel a stuck or in-progress audit")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Audit cancelled"),
            @ApiResponse(responseCode = "404", description = "Audit not found"),
            @ApiResponse(responseCode = "400", description = "Audit cannot be cancelled")
    })
    public ResponseEntity<ExternalSeoAuditDto.Response> cancelAudit(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID auditId) {
        return ResponseEntity.ok(auditService.cancelAudit(organizationId, auditId));
    }

    @GetMapping("/audits")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "List audits", description = "List SEO audits for the site")
    public ResponseEntity<Page<ExternalSeoAuditDto.ListItem>> listAudits(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(auditService.listAudits(organizationId, siteId, pageable));
    }

    @GetMapping("/audits/latest")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get latest audit", description = "Get the most recent SEO audit for the site")
    public ResponseEntity<ExternalSeoAuditDto.Response> getLatestAudit(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(auditService.getLatestAudit(organizationId, siteId));
    }

    @GetMapping("/audits/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get audit summary", description = "Get summary of SEO audits for the site")
    public ResponseEntity<ExternalSeoAuditDto.Summary> getAuditSummary(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(auditService.getAuditSummary(organizationId, siteId));
    }

    // ==================== Issue Operations ====================

    @GetMapping("/issues")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "List SEO issues", description = "List SEO issues for the site")
    public ResponseEntity<Page<ExternalSeoIssueDto.ListItem>> listIssues(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "severity") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        ExternalSeoIssueDto.FilterParams filters = ExternalSeoIssueDto.FilterParams.builder()
                .externalSiteId(siteId)
                .severity(severity)
                .category(category)
                .status(status)
                .build();

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(auditService.listIssues(organizationId, filters, pageable));
    }

    @GetMapping("/issues/{issueId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get issue details", description = "Get SEO issue details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Issue retrieved"),
            @ApiResponse(responseCode = "404", description = "Issue not found")
    })
    public ResponseEntity<ExternalSeoIssueDto.Response> getIssue(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID issueId) {
        return ResponseEntity.ok(auditService.getIssue(organizationId, issueId));
    }

    @PatchMapping("/issues/{issueId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_WRITE')")
    @Operation(summary = "Update issue status", description = "Update SEO issue status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Issue updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status"),
            @ApiResponse(responseCode = "404", description = "Issue not found")
    })
    public ResponseEntity<ExternalSeoIssueDto.Response> updateIssue(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID issueId,
            @Valid @RequestBody ExternalSeoIssueDto.UpdateRequest request,
            @RequestAttribute(value = "userId", required = false) UUID userId) {
        return ResponseEntity.ok(auditService.updateIssue(organizationId, issueId, request, userId));
    }

    @GetMapping("/issues/counts")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get issue counts", description = "Get issue counts by severity, category, and status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Counts retrieved"),
            @ApiResponse(responseCode = "404", description = "Site not found")
    })
    public ResponseEntity<ExternalSeoIssueDto.IssueCountsResponse> getIssueCounts(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(auditService.getIssueCounts(organizationId, siteId));
    }

    @GetMapping("/issues/types")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get issue types", description = "Get all SEO issue type definitions")
    public ResponseEntity<ExternalSeoIssueDto.IssueTypesResponse> getIssueTypes(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(auditService.getIssueTypes());
    }

    // ==================== Page Operations ====================

    @GetMapping("/pages")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "List crawled pages", description = "List crawled pages for the site")
    public ResponseEntity<Page<ExternalPageDto.ListItem>> listPages(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @RequestParam(required = false) Boolean hasIssues,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastCrawledAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        ExternalPageDto.FilterParams filters = ExternalPageDto.FilterParams.builder()
                .externalSiteId(siteId)
                .hasIssues(hasIssues)
                .build();

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(auditService.listPages(organizationId, siteId, filters, pageable));
    }

    @GetMapping("/pages/{pageId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get page details", description = "Get crawled page SEO details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page retrieved"),
            @ApiResponse(responseCode = "404", description = "Page not found")
    })
    public ResponseEntity<ExternalPageDto.Response> getPage(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId,
            @PathVariable UUID pageId) {
        return ResponseEntity.ok(auditService.getPage(organizationId, pageId));
    }

    @GetMapping("/pages/stats")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'SEO_READ')")
    @Operation(summary = "Get page statistics", description = "Get page statistics for the site")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved"),
            @ApiResponse(responseCode = "404", description = "Site not found")
    })
    public ResponseEntity<ExternalPageDto.PageStats> getPageStats(
            @PathVariable UUID organizationId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(auditService.getPageStats(organizationId, siteId));
    }
}
