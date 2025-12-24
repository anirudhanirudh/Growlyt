package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.SectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for section types and page sections.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Sections", description = "Section type registry and page section management APIs")
public class SectionController {

    private final SectionService sectionService;

    // ========== Section Type Registry ==========

    /**
     * List all available section types.
     */
    @GetMapping("/api/v1/section-types")
    @Operation(summary = "List section types", description = "Get all available section types")
    public ResponseEntity<ApiResponse<List<SectionTypeResponse>>> listSectionTypes() {
        List<SectionTypeResponse> types = sectionService.getAllSectionTypes();
        return ResponseEntity.ok(ApiResponse.success(types));
    }

    /**
     * Get section types grouped by category.
     */
    @GetMapping("/api/v1/section-types/grouped")
    @Operation(summary = "Get section types grouped", description = "Get section types grouped by category")
    public ResponseEntity<ApiResponse<Map<String, List<SectionTypeResponse>>>> getSectionTypesGrouped() {
        Map<String, List<SectionTypeResponse>> grouped = sectionService.getSectionTypesGroupedByCategory();
        return ResponseEntity.ok(ApiResponse.success(grouped));
    }

    /**
     * Get section types by category.
     */
    @GetMapping("/api/v1/section-types/category/{category}")
    @Operation(summary = "Get section types by category", description = "Get section types for a specific category")
    public ResponseEntity<ApiResponse<List<SectionTypeResponse>>> getSectionTypesByCategory(
            @PathVariable String category) {
        List<SectionTypeResponse> types = sectionService.getSectionTypesByCategory(category.toUpperCase());
        return ResponseEntity.ok(ApiResponse.success(types));
    }

    /**
     * Get section types allowed for a page type.
     */
    @GetMapping("/api/v1/section-types/page-type/{pageType}")
    @Operation(summary = "Get section types for page type", description = "Get section types allowed for a specific page type")
    public ResponseEntity<ApiResponse<List<SectionTypeResponse>>> getSectionTypesForPageType(
            @PathVariable String pageType) {
        List<SectionTypeResponse> types = sectionService.getSectionTypesForPageType(pageType.toUpperCase());
        return ResponseEntity.ok(ApiResponse.success(types));
    }

    /**
     * Get all section categories.
     */
    @GetMapping("/api/v1/section-types/categories")
    @Operation(summary = "List categories", description = "Get all section type categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories() {
        List<String> categories = sectionService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    /**
     * Get section type by key.
     */
    @GetMapping("/api/v1/section-types/{typeKey}")
    @Operation(summary = "Get section type", description = "Get section type details by key")
    public ResponseEntity<ApiResponse<SectionTypeResponse>> getSectionType(
            @PathVariable String typeKey) {
        SectionTypeResponse type = sectionService.getSectionType(typeKey.toUpperCase());
        return ResponseEntity.ok(ApiResponse.success(type));
    }

    // ========== Page Sections ==========

    /**
     * List all sections for a page.
     */
    @GetMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections")
    @Operation(summary = "List page sections", description = "Get all sections for a page")
    public ResponseEntity<ApiResponse<List<SectionResponse>>> listSections(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<SectionResponse> sections = sectionService.listSections(
                websiteId, pageId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(sections));
    }

    /**
     * Get a section by ID.
     */
    @GetMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections/{sectionId}")
    @Operation(summary = "Get section", description = "Get section details by ID")
    public ResponseEntity<ApiResponse<SectionResponse>> getSection(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @PathVariable UUID sectionId,
            @AuthenticationPrincipal UserPrincipal principal) {

        SectionResponse section = sectionService.getSection(
                websiteId, pageId, sectionId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(section));
    }

    /**
     * Create a new section.
     */
    @PostMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections")
    @Operation(summary = "Create section", description = "Add a new section to a page")
    public ResponseEntity<ApiResponse<SectionResponse>> createSection(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @Valid @RequestBody CreateSectionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        SectionResponse section = sectionService.createSection(
                websiteId, pageId, request, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(section, "Section created successfully"));
    }

    /**
     * Update a section.
     */
    @PutMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections/{sectionId}")
    @Operation(summary = "Update section", description = "Update section content and settings")
    public ResponseEntity<ApiResponse<SectionResponse>> updateSection(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @PathVariable UUID sectionId,
            @Valid @RequestBody UpdateSectionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        SectionResponse section = sectionService.updateSection(
                websiteId, pageId, sectionId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(section, "Section updated successfully"));
    }

    /**
     * Delete a section.
     */
    @DeleteMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections/{sectionId}")
    @Operation(summary = "Delete section", description = "Remove a section from a page")
    public ResponseEntity<ApiResponse<Void>> deleteSection(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @PathVariable UUID sectionId,
            @AuthenticationPrincipal UserPrincipal principal) {

        sectionService.deleteSection(websiteId, pageId, sectionId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(null, "Section deleted successfully"));
    }

    /**
     * Duplicate a section.
     */
    @PostMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections/{sectionId}/duplicate")
    @Operation(summary = "Duplicate section", description = "Create a copy of an existing section")
    public ResponseEntity<ApiResponse<SectionResponse>> duplicateSection(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @PathVariable UUID sectionId,
            @AuthenticationPrincipal UserPrincipal principal) {

        SectionResponse section = sectionService.duplicateSection(
                websiteId, pageId, sectionId, principal.getOrganizationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(section, "Section duplicated successfully"));
    }

    /**
     * Reorder sections.
     */
    @PutMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections/reorder")
    @Operation(summary = "Reorder sections", description = "Update section sort order")
    public ResponseEntity<ApiResponse<List<SectionResponse>>> reorderSections(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @Valid @RequestBody ReorderSectionsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<SectionResponse> sections = sectionService.reorderSections(
                websiteId, pageId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(sections, "Sections reordered successfully"));
    }

    /**
     * Toggle section visibility.
     */
    @PostMapping("/api/v1/websites/{websiteId}/pages/{pageId}/sections/{sectionId}/toggle-visibility")
    @Operation(summary = "Toggle visibility", description = "Toggle section visibility on/off")
    public ResponseEntity<ApiResponse<SectionResponse>> toggleVisibility(
            @PathVariable UUID websiteId,
            @PathVariable UUID pageId,
            @PathVariable UUID sectionId,
            @AuthenticationPrincipal UserPrincipal principal) {

        SectionResponse section = sectionService.toggleSectionVisibility(
                websiteId, pageId, sectionId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(section,
                section.getIsVisible() ? "Section is now visible" : "Section is now hidden"));
    }
}
