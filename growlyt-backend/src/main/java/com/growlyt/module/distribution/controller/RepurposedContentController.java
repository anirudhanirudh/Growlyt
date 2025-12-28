package com.growlyt.module.distribution.controller;

import com.growlyt.module.distribution.dto.RepurposedContentDto;
import com.growlyt.module.distribution.service.ContentRepurposingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Content Repurposing Engine (BE-192).
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/distribution/repurposing")
@RequiredArgsConstructor
@Tag(name = "Content Repurposing", description = "AI-powered content repurposing and transformation")
public class RepurposedContentController {

    private final ContentRepurposingService repurposingService;

    @GetMapping("/suggestions")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get repurposing suggestions", description = "Get AI-generated content suggestions")
    public ResponseEntity<List<RepurposedContentDto.Response>> getSuggestions(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return ResponseEntity.ok(repurposingService.getSuggestions(organizationId, status, pageRequest));
    }

    @GetMapping("/suggestions/{suggestionId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get suggestion by ID", description = "Get a specific repurposing suggestion")
    public ResponseEntity<RepurposedContentDto.Response> getSuggestion(
            @PathVariable UUID organizationId,
            @PathVariable UUID suggestionId) {
        return ResponseEntity.ok(repurposingService.getSuggestion(organizationId, suggestionId));
    }

    @GetMapping("/suggestions/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get suggestions summary", description = "Get summary of repurposing suggestions")
    public ResponseEntity<RepurposedContentDto.SuggestionsSummary> getSuggestionsSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(repurposingService.getSuggestionsSummary(organizationId));
    }

    @PostMapping("/generate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Generate repurposed content", description = "Generate content for specified platforms from source content")
    public ResponseEntity<List<RepurposedContentDto.Response>> generateContent(
            @PathVariable UUID organizationId,
            @Valid @RequestBody RepurposedContentDto.GenerateRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(repurposingService.generateContent(organizationId, request, userId));
    }

    @PostMapping("/generate/from-page")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Generate from page", description = "Generate repurposed content from a website page")
    public ResponseEntity<List<RepurposedContentDto.Response>> generateFromPage(
            @PathVariable UUID organizationId,
            @Valid @RequestBody RepurposedContentDto.GenerateFromPageRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(repurposingService.generateFromPage(organizationId, request, userId));
    }

    @PostMapping("/suggestions/{suggestionId}/approve")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Approve suggestion", description = "Approve a repurposing suggestion for publishing")
    public ResponseEntity<RepurposedContentDto.Response> approveSuggestion(
            @PathVariable UUID organizationId,
            @PathVariable UUID suggestionId,
            @Valid @RequestBody RepurposedContentDto.ApproveRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(repurposingService.approveSuggestion(organizationId, suggestionId, request, userId));
    }

    @PostMapping("/suggestions/{suggestionId}/reject")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Reject suggestion", description = "Reject a repurposing suggestion")
    public ResponseEntity<RepurposedContentDto.Response> rejectSuggestion(
            @PathVariable UUID organizationId,
            @PathVariable UUID suggestionId,
            @RequestBody(required = false) RepurposedContentDto.RejectRequest request,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(repurposingService.rejectSuggestion(organizationId, suggestionId, request, userId));
    }

    @PutMapping("/suggestions/{suggestionId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update suggestion", description = "Edit a repurposing suggestion before approval")
    public ResponseEntity<RepurposedContentDto.Response> updateSuggestion(
            @PathVariable UUID organizationId,
            @PathVariable UUID suggestionId,
            @Valid @RequestBody RepurposedContentDto.UpdateRequest request) {
        return ResponseEntity.ok(repurposingService.updateSuggestion(organizationId, suggestionId, request));
    }

    @DeleteMapping("/suggestions/{suggestionId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Delete suggestion", description = "Delete a repurposing suggestion")
    public ResponseEntity<Void> deleteSuggestion(
            @PathVariable UUID organizationId,
            @PathVariable UUID suggestionId) {
        repurposingService.deleteSuggestion(organizationId, suggestionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/suggestions/{suggestionId}/regenerate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Regenerate suggestion", description = "Regenerate content for a suggestion using AI")
    public ResponseEntity<RepurposedContentDto.Response> regenerateSuggestion(
            @PathVariable UUID organizationId,
            @PathVariable UUID suggestionId,
            @RequestBody(required = false) RepurposedContentDto.RegenerateRequest request) {
        return ResponseEntity.ok(repurposingService.regenerateSuggestion(organizationId, suggestionId, request));
    }

    @GetMapping("/content-types")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get content types", description = "Get available content types for repurposing")
    public ResponseEntity<List<RepurposedContentDto.ContentTypeInfo>> getContentTypes(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(repurposingService.getContentTypes());
    }
}
