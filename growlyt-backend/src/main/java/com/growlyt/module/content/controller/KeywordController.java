package com.growlyt.module.content.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.KeywordPriority;
import com.growlyt.module.content.entity.SearchIntent;
import com.growlyt.module.content.service.KeywordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/keywords")
@RequiredArgsConstructor
@Tag(name = "Keywords", description = "Keyword research and management APIs")
public class KeywordController {

    private final KeywordService keywordService;

    @GetMapping
    @Operation(summary = "Get keywords for an organization")
    public ResponseEntity<ApiResponse<Page<KeywordResponse>>> getKeywords(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) UUID clusterId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SearchIntent intent,
            @RequestParam(required = false) KeywordPriority priority,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.getKeywords(organizationId, clusterId, search, intent, priority, pageable)));
    }

    @GetMapping("/{keywordId}")
    @Operation(summary = "Get a specific keyword")
    public ResponseEntity<ApiResponse<KeywordResponse>> getKeyword(@PathVariable UUID keywordId) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.getKeyword(keywordId)));
    }

    @GetMapping("/quick-wins")
    @Operation(summary = "Get quick win keywords (low difficulty, high volume)")
    public ResponseEntity<ApiResponse<List<KeywordResponse>>> getQuickWins(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.getQuickWins(organizationId)));
    }

    @GetMapping("/tracked")
    @Operation(summary = "Get tracked keywords")
    public ResponseEntity<ApiResponse<List<KeywordResponse>>> getTrackedKeywords(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.getTrackedKeywords(organizationId)));
    }

    @GetMapping("/unclustered")
    @Operation(summary = "Get keywords without a cluster")
    public ResponseEntity<ApiResponse<List<KeywordResponse>>> getUnclusteredKeywords(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.getUnclusteredKeywords(organizationId)));
    }

    @PutMapping("/{keywordId}")
    @Operation(summary = "Update a keyword")
    public ResponseEntity<ApiResponse<KeywordResponse>> updateKeyword(
            @PathVariable UUID keywordId,
            @Valid @RequestBody UpdateKeywordRequest request) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.updateKeyword(keywordId, request)));
    }

    @DeleteMapping("/{keywordId}")
    @Operation(summary = "Delete a keyword")
    public ResponseEntity<ApiResponse<Void>> deleteKeyword(@PathVariable UUID keywordId) {
        keywordService.deleteKeyword(keywordId);
        return ResponseEntity.ok(ApiResponse.success("Keyword deleted"));
    }

    @PatchMapping("/{keywordId}/position")
    @Operation(summary = "Update keyword SERP position")
    public ResponseEntity<ApiResponse<Void>> updatePosition(
            @PathVariable UUID keywordId,
            @RequestParam Integer position) {
        keywordService.updateKeywordPosition(keywordId, position);
        return ResponseEntity.ok(ApiResponse.success("Position updated"));
    }

    @PostMapping("/research")
    @Operation(summary = "Start keyword research", description = "Initiate AI-powered keyword research based on seed keywords")
    public ResponseEntity<ApiResponse<KeywordResearchResponse>> startResearch(
            @PathVariable UUID organizationId,
            @Valid @RequestBody KeywordResearchRequest request) {
        KeywordResearchResponse response = keywordService.startKeywordResearch(organizationId, request);
        return ResponseEntity.accepted()
                .body(ApiResponse.success(response, "Keyword research started"));
    }

    @GetMapping("/research/{taskId}")
    @Operation(summary = "Get keyword research status", description = "Check the status of a keyword research task")
    public ResponseEntity<ApiResponse<KeywordResearchResponse>> getResearchStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID taskId) {
        return ResponseEntity.ok(ApiResponse.success(keywordService.getKeywordResearchStatus(organizationId, taskId)));
    }
}
