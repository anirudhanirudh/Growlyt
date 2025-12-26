package com.growlyt.module.content.controller;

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
    public ResponseEntity<Page<KeywordResponse>> getKeywords(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) UUID clusterId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SearchIntent intent,
            @RequestParam(required = false) KeywordPriority priority,
            Pageable pageable) {
        return ResponseEntity.ok(keywordService.getKeywords(organizationId, clusterId, search, intent, priority, pageable));
    }

    @GetMapping("/{keywordId}")
    @Operation(summary = "Get a specific keyword")
    public ResponseEntity<KeywordResponse> getKeyword(@PathVariable UUID keywordId) {
        return ResponseEntity.ok(keywordService.getKeyword(keywordId));
    }

    @GetMapping("/quick-wins")
    @Operation(summary = "Get quick win keywords (low difficulty, high volume)")
    public ResponseEntity<List<KeywordResponse>> getQuickWins(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(keywordService.getQuickWins(organizationId));
    }

    @GetMapping("/tracked")
    @Operation(summary = "Get tracked keywords")
    public ResponseEntity<List<KeywordResponse>> getTrackedKeywords(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(keywordService.getTrackedKeywords(organizationId));
    }

    @GetMapping("/unclustered")
    @Operation(summary = "Get keywords without a cluster")
    public ResponseEntity<List<KeywordResponse>> getUnclusteredKeywords(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(keywordService.getUnclusteredKeywords(organizationId));
    }

    @PutMapping("/{keywordId}")
    @Operation(summary = "Update a keyword")
    public ResponseEntity<KeywordResponse> updateKeyword(
            @PathVariable UUID keywordId,
            @Valid @RequestBody UpdateKeywordRequest request) {
        return ResponseEntity.ok(keywordService.updateKeyword(keywordId, request));
    }

    @DeleteMapping("/{keywordId}")
    @Operation(summary = "Delete a keyword")
    public ResponseEntity<Void> deleteKeyword(@PathVariable UUID keywordId) {
        keywordService.deleteKeyword(keywordId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{keywordId}/position")
    @Operation(summary = "Update keyword SERP position")
    public ResponseEntity<Void> updatePosition(
            @PathVariable UUID keywordId,
            @RequestParam Integer position) {
        keywordService.updateKeywordPosition(keywordId, position);
        return ResponseEntity.ok().build();
    }
}
