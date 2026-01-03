package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.FreeToolsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for free public tools.
 * BE-187: Free Tools Service
 *
 * These are public endpoints that provide free SEO/content tools
 * to attract potential customers (freemium model).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tools")
@RequiredArgsConstructor
@Tag(name = "Free Tools", description = "Free public SEO and content tools APIs")
public class FreeToolsController {

    private final FreeToolsService freeToolsService;

    /**
     * Run SEO audit on a URL.
     */
    @PostMapping("/seo-audit")
    @Operation(summary = "SEO Audit", description = "Run a free SEO audit on a URL")
    public ResponseEntity<ApiResponse<SeoAuditResponse>> runSeoAudit(
            @Valid @RequestBody SeoAuditRequest request,
            HttpServletRequest httpRequest) {
        SeoAuditResponse result = freeToolsService.runSeoAudit(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Grade content quality.
     */
    @PostMapping("/content-grader")
    @Operation(summary = "Content Grader", description = "Grade content quality and get improvement suggestions")
    public ResponseEntity<ApiResponse<ContentGraderResponse>> gradeContent(
            @Valid @RequestBody ContentGraderRequest request,
            HttpServletRequest httpRequest) {
        ContentGraderResponse result = freeToolsService.gradeContent(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Analyze headlines.
     */
    @PostMapping("/headline-analyzer")
    @Operation(summary = "Headline Analyzer", description = "Analyze headline effectiveness and get suggestions")
    public ResponseEntity<ApiResponse<HeadlineAnalyzerResponse>> analyzeHeadline(
            @Valid @RequestBody HeadlineAnalyzerRequest request,
            HttpServletRequest httpRequest) {
        HeadlineAnalyzerResponse result = freeToolsService.analyzeHeadline(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Check keyword difficulty.
     */
    @PostMapping("/keyword-checker")
    @Operation(summary = "Keyword Checker", description = "Check keyword difficulty and search metrics")
    public ResponseEntity<ApiResponse<KeywordCheckerResponse>> checkKeyword(
            @Valid @RequestBody KeywordCheckerRequest request,
            HttpServletRequest httpRequest) {
        KeywordCheckerResponse result = freeToolsService.checkKeyword(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
