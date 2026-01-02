package com.growlyt.module.differentiation.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.service.IndustryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for industry verticals and templates.
 * BE-180: Industry Verticals & Templates Service
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/industries")
@RequiredArgsConstructor
@Tag(name = "Industries", description = "Industry verticals and templates APIs")
public class IndustryController {

    private final IndustryService industryService;

    /**
     * List all active industries (public endpoint).
     */
    @GetMapping
    @Operation(summary = "List industries", description = "Get all active industry verticals")
    public ResponseEntity<ApiResponse<List<IndustryVerticalResponse>>> listIndustries() {
        List<IndustryVerticalResponse> industries = industryService.listIndustries();
        return ResponseEntity.ok(ApiResponse.success(industries));
    }

    /**
     * Get industry by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get industry", description = "Get industry vertical details by ID")
    public ResponseEntity<ApiResponse<IndustryVerticalResponse>> getIndustry(
            @PathVariable UUID id) {
        IndustryVerticalResponse industry = industryService.getIndustry(id);
        return ResponseEntity.ok(ApiResponse.success(industry));
    }

    /**
     * Get industry by code.
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "Get industry by code", description = "Get industry vertical by code")
    public ResponseEntity<ApiResponse<IndustryVerticalResponse>> getIndustryByCode(
            @PathVariable String code) {
        IndustryVerticalResponse industry = industryService.getIndustryByCode(code);
        return ResponseEntity.ok(ApiResponse.success(industry));
    }

    /**
     * List templates for an industry.
     */
    @GetMapping("/{id}/templates")
    @Operation(summary = "List templates", description = "Get templates for an industry vertical")
    public ResponseEntity<ApiResponse<List<IndustryTemplateResponse>>> listTemplates(
            @PathVariable UUID id,
            @RequestParam(required = false) String templateType,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        List<IndustryTemplateResponse> templates = industryService.listTemplates(id, templateType, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * Get a specific template.
     */
    @GetMapping("/{id}/templates/{templateId}")
    @Operation(summary = "Get template", description = "Get a specific template by ID")
    public ResponseEntity<ApiResponse<IndustryTemplateResponse>> getTemplate(
            @PathVariable UUID id,
            @PathVariable UUID templateId) {
        IndustryTemplateResponse template = industryService.getTemplate(id, templateId);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    /**
     * Use a template to create content.
     */
    @PostMapping("/{id}/templates/{templateId}/use")
    @Operation(summary = "Use template", description = "Use a template to create content")
    public ResponseEntity<ApiResponse<Map<String, Object>>> useTemplate(
            @PathVariable UUID id,
            @PathVariable UUID templateId,
            @Valid @RequestBody UseTemplateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> result = industryService.useTemplate(id, templateId, request, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(result, "Template applied successfully"));
    }

    /**
     * Get seed keywords for an industry.
     */
    @GetMapping("/{id}/keywords")
    @Operation(summary = "Get keywords", description = "Get seed keywords for an industry")
    public ResponseEntity<ApiResponse<List<IndustryKeywordResponse>>> getKeywords(
            @PathVariable UUID id,
            @RequestParam(required = false) Integer minVolume,
            @RequestParam(required = false) Integer maxDifficulty,
            @PageableDefault(size = 50) Pageable pageable) {
        List<IndustryKeywordResponse> keywords = industryService.getIndustryKeywords(id, minVolume, maxDifficulty, pageable);
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }

    /**
     * Get popular templates for an industry.
     */
    @GetMapping("/{id}/templates/popular")
    @Operation(summary = "Get popular templates", description = "Get most used templates for an industry")
    public ResponseEntity<ApiResponse<List<IndustryTemplateResponse>>> getPopularTemplates(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "10") int limit) {
        List<IndustryTemplateResponse> templates = industryService.getPopularTemplates(id, limit);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * Get featured templates for an industry.
     */
    @GetMapping("/{id}/templates/featured")
    @Operation(summary = "Get featured templates", description = "Get featured templates for an industry")
    public ResponseEntity<ApiResponse<List<IndustryTemplateResponse>>> getFeaturedTemplates(
            @PathVariable UUID id) {
        List<IndustryTemplateResponse> templates = industryService.getFeaturedTemplates(id);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }
}
