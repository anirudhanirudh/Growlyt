package com.growlyt.module.agency.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.service.TemplateService;
import com.growlyt.module.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for template management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agency/templates")
@RequiredArgsConstructor
@Tag(name = "Agency Templates", description = "Template management APIs")
public class TemplateController {

    private final TemplateService templateService;

    /**
     * List templates.
     */
    @GetMapping
    @Operation(summary = "List templates", description = "List all templates for the agency")
    public ResponseEntity<ApiResponse<PagedResponse<TemplateResponse>>> listTemplates(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TemplateResponse> templates = templateService.listTemplates(
                principal.getOrganizationId(), type, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(templates)));
    }

    /**
     * Get template by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get template", description = "Get template details by ID")
    public ResponseEntity<ApiResponse<TemplateResponse>> getTemplate(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        TemplateResponse template = templateService.getTemplate(principal.getOrganizationId(), id);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    /**
     * Create a new template.
     */
    @PostMapping
    @Operation(summary = "Create template", description = "Create a new reusable template")
    public ResponseEntity<ApiResponse<TemplateResponse>> createTemplate(
            @Valid @RequestBody CreateTemplateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TemplateResponse template = templateService.createTemplate(
                principal.getOrganizationId(), principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(template, "Template created successfully"));
    }

    /**
     * Update template.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update template", description = "Update template details")
    public ResponseEntity<ApiResponse<TemplateResponse>> updateTemplate(
            @PathVariable UUID id,
            @Valid @RequestBody CreateTemplateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        TemplateResponse template = templateService.updateTemplate(
                principal.getOrganizationId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(template, "Template updated successfully"));
    }

    /**
     * Delete template.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete template", description = "Delete a template")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        templateService.deleteTemplate(principal.getOrganizationId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Template deleted successfully"));
    }

    /**
     * Apply template to clients.
     */
    @PostMapping("/{id}/apply")
    @Operation(summary = "Apply template", description = "Apply template to one or more clients")
    public ResponseEntity<ApiResponse<List<TemplateService.TemplateApplicationResult>>> applyTemplate(
            @PathVariable UUID id,
            @Valid @RequestBody ApplyTemplateRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {
        List<TemplateService.TemplateApplicationResult> results = templateService.applyTemplate(
                principal.getOrganizationId(), id, principal.getUserId(), request,
                getClientIp(httpRequest), httpRequest.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(results, "Template applied"));
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
