package com.growlyt.module.content.controller;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.ContentType;
import com.growlyt.module.content.service.ContentBriefService;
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
@RequestMapping("/api/v1/organizations/{organizationId}/briefs")
@RequiredArgsConstructor
@Tag(name = "Content Briefs", description = "Content brief management APIs")
public class ContentBriefController {

    private final ContentBriefService briefService;

    @GetMapping
    @Operation(summary = "Get all content briefs for an organization")
    public ResponseEntity<Page<ContentBriefResponse>> getBriefs(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) ContentType contentType,
            Pageable pageable) {
        return ResponseEntity.ok(briefService.getBriefs(organizationId, status, contentType, pageable));
    }

    @GetMapping("/{briefId}")
    @Operation(summary = "Get a specific content brief")
    public ResponseEntity<ContentBriefResponse> getBrief(@PathVariable UUID briefId) {
        return ResponseEntity.ok(briefService.getBrief(briefId));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent content briefs")
    public ResponseEntity<List<ContentBriefResponse>> getRecentBriefs(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(briefService.getRecentBriefs(organizationId, limit));
    }

    @PostMapping
    @Operation(summary = "Create a new content brief")
    public ResponseEntity<ContentBriefResponse> createBrief(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateBriefRequest request) {
        return ResponseEntity.ok(briefService.createBrief(organizationId, request));
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate a content brief from a keyword")
    public ResponseEntity<ContentBriefResponse> generateBrief(
            @PathVariable UUID organizationId,
            @Valid @RequestBody GenerateBriefRequest request) {
        return ResponseEntity.ok(briefService.generateBrief(organizationId, request));
    }

    @PutMapping("/{briefId}")
    @Operation(summary = "Update a content brief")
    public ResponseEntity<ContentBriefResponse> updateBrief(
            @PathVariable UUID briefId,
            @Valid @RequestBody UpdateBriefRequest request) {
        return ResponseEntity.ok(briefService.updateBrief(briefId, request));
    }

    @PostMapping("/{briefId}/approve")
    @Operation(summary = "Approve a content brief")
    public ResponseEntity<ContentBriefResponse> approveBrief(@PathVariable UUID briefId) {
        return ResponseEntity.ok(briefService.approveBrief(briefId));
    }

    @DeleteMapping("/{briefId}")
    @Operation(summary = "Delete a content brief")
    public ResponseEntity<Void> deleteBrief(@PathVariable UUID briefId) {
        briefService.deleteBrief(briefId);
        return ResponseEntity.noContent().build();
    }
}
