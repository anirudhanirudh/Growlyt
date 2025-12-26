package com.growlyt.module.seo.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.SeoIssueSeverity;
import com.growlyt.module.seo.entity.SeoIssueStatus;
import com.growlyt.module.seo.entity.SeoIssueType;
import com.growlyt.module.seo.service.SeoIssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/seo/issues")
@RequiredArgsConstructor
@Tag(name = "SEO Issues", description = "SEO issue tracking and management APIs")
public class SeoIssueController {

    private final SeoIssueService issueService;

    @GetMapping("/website/{websiteId}")
    @Operation(summary = "Get all issues for a website")
    public ResponseEntity<ApiResponse<Page<SeoIssueResponse>>> getIssues(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) SeoIssueStatus status,
            @RequestParam(required = false) SeoIssueSeverity severity,
            @RequestParam(required = false) String category,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                issueService.getIssues(websiteId, status, severity, category, pageable)));
    }

    @GetMapping("/{issueId}")
    @Operation(summary = "Get a specific issue")
    public ResponseEntity<ApiResponse<SeoIssueResponse>> getIssue(
            @PathVariable UUID organizationId,
            @PathVariable UUID issueId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getIssue(issueId)));
    }

    @GetMapping("/website/{websiteId}/open")
    @Operation(summary = "Get open issues for a website")
    public ResponseEntity<ApiResponse<List<SeoIssueResponse>>> getOpenIssues(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getOpenIssues(websiteId)));
    }

    @GetMapping("/website/{websiteId}/auto-fixable")
    @Operation(summary = "Get auto-fixable issues")
    public ResponseEntity<ApiResponse<List<SeoIssueResponse>>> getAutoFixableIssues(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getAutoFixableIssues(websiteId)));
    }

    @GetMapping("/page/{pageId}")
    @Operation(summary = "Get issues for a specific page")
    public ResponseEntity<ApiResponse<List<SeoIssueResponse>>> getIssuesByPage(
            @PathVariable UUID organizationId,
            @PathVariable UUID pageId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getIssuesByPage(pageId)));
    }

    @PatchMapping("/{issueId}/status")
    @Operation(summary = "Update issue status")
    public ResponseEntity<ApiResponse<SeoIssueResponse>> updateStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID issueId,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId,
            @Valid @RequestBody UpdateIssueStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success(issueService.updateStatus(issueId, userId, request)));
    }

    @PostMapping("/bulk-update")
    @Operation(summary = "Bulk update issue statuses")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkUpdateStatus(
            @PathVariable UUID organizationId,
            @Valid @RequestBody BulkUpdateIssuesRequest request) {
        int updated = issueService.bulkUpdateStatus(request);
        return ResponseEntity.ok(ApiResponse.success(Map.of("updated", updated)));
    }

    @PostMapping("/website/{websiteId}/auto-fix")
    @Operation(summary = "Auto-fix applicable issues")
    public ResponseEntity<ApiResponse<List<SeoIssueResponse>>> autoFix(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.autoFix(websiteId)));
    }

    @GetMapping("/website/{websiteId}/stats/severity")
    @Operation(summary = "Get issue stats by severity")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStatsBySeverity(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getIssueStatsBySeverity(websiteId)));
    }

    @GetMapping("/website/{websiteId}/stats/category")
    @Operation(summary = "Get issue stats by category")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStatsByCategory(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getIssueStatsByCategory(websiteId)));
    }

    @GetMapping("/types")
    @Operation(summary = "Get all issue types")
    public ResponseEntity<ApiResponse<List<SeoIssueType>>> getIssueTypes(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(issueService.getIssueTypes()));
    }
}
