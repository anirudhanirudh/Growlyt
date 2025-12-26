package com.growlyt.module.seo.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.IndexState;
import com.growlyt.module.seo.service.IndexStatusService;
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
@RequestMapping("/api/v1/organizations/{organizationId}/seo/index-status")
@RequiredArgsConstructor
@Tag(name = "Index Status", description = "Page indexation status monitoring APIs")
public class IndexStatusController {

    private final IndexStatusService indexStatusService;

    @GetMapping("/website/{websiteId}")
    @Operation(summary = "Get all index statuses for a website")
    public ResponseEntity<ApiResponse<Page<IndexStatusResponse>>> getIndexStatuses(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(required = false) IndexState state,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(indexStatusService.getIndexStatuses(websiteId, state, pageable)));
    }

    @GetMapping("/website/{websiteId}/url")
    @Operation(summary = "Get index status for a specific URL")
    public ResponseEntity<ApiResponse<IndexStatusResponse>> getStatusForUrl(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam String url) {
        IndexStatusResponse response = indexStatusService.getStatusForUrl(websiteId, url);
        return response != null
                ? ResponseEntity.ok(ApiResponse.success(response))
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/website/{websiteId}/summary")
    @Operation(summary = "Get index status summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getIndexSummary(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(indexStatusService.getIndexSummary(websiteId)));
    }

    @PostMapping("/website/{websiteId}/sync")
    @Operation(summary = "Sync index status from GSC")
    public ResponseEntity<ApiResponse<Void>> syncIndexStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        indexStatusService.syncIndexStatus(websiteId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/website/{websiteId}/request-indexing")
    @Operation(summary = "Request indexing for URLs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> requestIndexing(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody RequestIndexingRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                indexStatusService.requestIndexing(websiteId, request.getUrls())));
    }

    @GetMapping("/website/{websiteId}/needing-indexing")
    @Operation(summary = "Get pages needing indexing")
    public ResponseEntity<ApiResponse<List<IndexStatusResponse>>> getPagesNeedingIndexing(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                indexStatusService.getPagesNeedingIndexing(websiteId, limit)));
    }

    @GetMapping("/website/{websiteId}/not-indexed")
    @Operation(summary = "Get not indexed pages")
    public ResponseEntity<ApiResponse<List<IndexStatusResponse>>> getNotIndexedPages(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        return ResponseEntity.ok(ApiResponse.success(indexStatusService.getNotIndexedPages(websiteId)));
    }

    @PostMapping("/website/{websiteId}/check-url")
    @Operation(summary = "Check index status for a single URL")
    public ResponseEntity<ApiResponse<IndexStatusResponse>> checkUrl(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId,
            @RequestParam String url) {
        return ResponseEntity.ok(ApiResponse.success(indexStatusService.checkUrl(websiteId, url)));
    }

    @PostMapping("/website/{websiteId}/initialize")
    @Operation(summary = "Initialize index statuses for all pages")
    public ResponseEntity<ApiResponse<Void>> initializeStatuses(
            @PathVariable UUID organizationId,
            @PathVariable UUID websiteId) {
        indexStatusService.initializeIndexStatuses(websiteId);
        return ResponseEntity.accepted().body(ApiResponse.ok());
    }
}
