package com.growlyt.module.localseo.controller;

import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.entity.NapAuditResult;
import com.growlyt.module.localseo.service.CitationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for Citation management.
 */
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/local-seo/citations")
@RequiredArgsConstructor
@Tag(name = "Citations", description = "Citation management APIs")
public class CitationController {

    private final CitationService citationService;

    // ==================== Directory Endpoints ====================

    @GetMapping("/directories")
    @Operation(summary = "List citation directories", description = "Returns available citation directories")
    public ResponseEntity<List<CitationDirectoryResponse>> getDirectories(
            @PathVariable("orgId") UUID organizationId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String industry) {
        List<CitationDirectoryResponse> directories = citationService.getDirectories(category, industry);
        return ResponseEntity.ok(directories);
    }

    @GetMapping("/directories/recommended")
    @Operation(summary = "Get recommended directories", description = "Returns directories where citations are missing")
    public ResponseEntity<List<CitationDirectoryResponse>> getRecommendedDirectories(
            @PathVariable("orgId") UUID organizationId,
            @RequestParam(defaultValue = "20") int limit) {
        List<CitationDirectoryResponse> directories = citationService.getRecommendedDirectories(organizationId, limit);
        return ResponseEntity.ok(directories);
    }

    // ==================== Citation Endpoints ====================

    @GetMapping
    @Operation(summary = "List citations", description = "Returns paginated citations with filtering options")
    public ResponseEntity<CitationListResponse> getCitations(
            @PathVariable("orgId") UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean hasIssues,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        CitationListResponse response = citationService.getCitations(organizationId, status, hasIssues, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{citationId}")
    @Operation(summary = "Get citation", description = "Returns a specific citation")
    public ResponseEntity<CitationResponse> getCitation(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID citationId) {
        CitationResponse response = citationService.getCitation(organizationId, citationId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create citation", description = "Creates a new citation")
    public ResponseEntity<CitationResponse> createCitation(
            @PathVariable("orgId") UUID organizationId,
            @Valid @RequestBody CreateCitationRequest request) {
        CitationResponse response = citationService.createCitation(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{citationId}")
    @Operation(summary = "Update citation", description = "Updates an existing citation")
    public ResponseEntity<CitationResponse> updateCitation(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID citationId,
            @Valid @RequestBody CreateCitationRequest request) {
        CitationResponse response = citationService.updateCitation(organizationId, citationId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{citationId}")
    @Operation(summary = "Delete citation", description = "Deletes a citation")
    public ResponseEntity<Void> deleteCitation(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID citationId) {
        citationService.deleteCitation(organizationId, citationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{citationId}/submit")
    @Operation(summary = "Submit citation", description = "Marks a citation as submitted to the directory")
    public ResponseEntity<CitationResponse> submitCitation(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID citationId) {
        CitationResponse response = citationService.submitCitation(organizationId, citationId);
        return ResponseEntity.ok(response);
    }

    // ==================== NAP Audit Endpoints ====================

    @PostMapping("/nap-audit")
    @Operation(summary = "Run NAP audit", description = "Runs a NAP consistency audit across all citations")
    public ResponseEntity<NapAuditResult> runNapAudit(
            @PathVariable("orgId") UUID organizationId) {
        NapAuditResult result = citationService.runNapAudit(organizationId);
        return ResponseEntity.ok(result);
    }
}
