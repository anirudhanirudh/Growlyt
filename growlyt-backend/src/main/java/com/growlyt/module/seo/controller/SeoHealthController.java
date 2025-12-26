package com.growlyt.module.seo.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.service.SeoAuditService;
import com.growlyt.module.seo.service.SeoHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/seo")
@RequiredArgsConstructor
@Tag(name = "SEO Health", description = "Site health monitoring and SEO audit APIs")
public class SeoHealthController {

    private final SeoHealthService healthService;
    private final SeoAuditService auditService;

    // ============================================
    // Health Endpoints
    // ============================================

    @GetMapping("/health/{websiteId}")
    @Operation(summary = "Get SEO health report for a website")
    public ResponseEntity<ApiResponse<SeoHealthResponse>> getHealthReport(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(healthService.getHealthReport(websiteId)));
    }

    @GetMapping("/health/{websiteId}/history")
    @Operation(summary = "Get SEO health history")
    public ResponseEntity<ApiResponse<List<SeoHealthHistoryResponse>>> getHealthHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(healthService.getHealthHistory(websiteId, startDate, endDate)));
    }

    @GetMapping("/health/{websiteId}/recent")
    @Operation(summary = "Get recent SEO health history")
    public ResponseEntity<ApiResponse<List<SeoHealthHistoryResponse>>> getRecentHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(healthService.getRecentHistory(websiteId, days)));
    }

    // ============================================
    // Audit Endpoints
    // ============================================

    @PostMapping("/audits")
    @Operation(summary = "Start a new SEO audit")
    public ResponseEntity<ApiResponse<SeoAuditResponse>> startAudit(
            @PathVariable UUID organizationId,
            @Valid @RequestBody StartAuditRequest request) {
        return ResponseEntity.accepted().body(ApiResponse.success(auditService.startAudit(organizationId, request)));
    }

    @GetMapping("/audits")
    @Operation(summary = "Get all audits for organization")
    public ResponseEntity<ApiResponse<Page<SeoAuditResponse>>> getAudits(
            @PathVariable UUID organizationId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(auditService.getAudits(organizationId, pageable)));
    }

    @GetMapping("/audits/website/{websiteId}")
    @Operation(summary = "Get audits for a website")
    public ResponseEntity<ApiResponse<Page<SeoAuditResponse>>> getWebsiteAudits(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(auditService.getWebsiteAudits(websiteId, pageable)));
    }

    @GetMapping("/audits/{auditId}")
    @Operation(summary = "Get a specific audit")
    public ResponseEntity<ApiResponse<SeoAuditResponse>> getAudit(
            @PathVariable UUID organizationId,
            @PathVariable UUID auditId) {
        return ResponseEntity.ok(ApiResponse.success(auditService.getAudit(auditId)));
    }

    @GetMapping("/audits/website/{websiteId}/latest")
    @Operation(summary = "Get latest completed audit for a website")
    public ResponseEntity<ApiResponse<SeoAuditResponse>> getLatestAudit(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        SeoAuditResponse response = auditService.getLatestAudit(websiteId);
        return response != null
                ? ResponseEntity.ok(ApiResponse.success(response))
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/audits/{auditId}/crawl-results")
    @Operation(summary = "Get crawl results for an audit")
    public ResponseEntity<ApiResponse<List<CrawlResultResponse>>> getCrawlResults(
            @PathVariable UUID organizationId,
            @PathVariable UUID auditId) {
        return ResponseEntity.ok(ApiResponse.success(auditService.getCrawlResults(auditId)));
    }
}
