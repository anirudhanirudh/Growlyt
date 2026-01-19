package com.growlyt.module.ads.controller;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.service.AdCreativeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{orgId}/ads/creatives")
@RequiredArgsConstructor
@Tag(name = "Ad Creatives", description = "Creative management and AI generation APIs")
public class AdCreativeController {

    private final AdCreativeService creativeService;

    @GetMapping
    @Operation(summary = "List creatives", description = "Get paginated list of creatives with optional filters")
    public ResponseEntity<Page<AdCreativeResponse>> getCreatives(
            @PathVariable UUID orgId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(creativeService.getCreatives(orgId, type, search, pageable));
    }

    @GetMapping("/{creativeId}")
    @Operation(summary = "Get creative", description = "Get creative details by ID")
    public ResponseEntity<AdCreativeResponse> getCreative(
            @PathVariable UUID orgId,
            @PathVariable UUID creativeId) {
        return ResponseEntity.ok(creativeService.getCreative(orgId, creativeId));
    }

    @PostMapping
    @Operation(summary = "Create creative", description = "Create a new creative manually")
    public ResponseEntity<AdCreativeResponse> createCreative(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateCreativeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(creativeService.createCreative(orgId, request));
    }

    @PutMapping("/{creativeId}")
    @Operation(summary = "Update creative", description = "Update an existing creative")
    public ResponseEntity<AdCreativeResponse> updateCreative(
            @PathVariable UUID orgId,
            @PathVariable UUID creativeId,
            @Valid @RequestBody CreateCreativeRequest request) {
        return ResponseEntity.ok(creativeService.updateCreative(orgId, creativeId, request));
    }

    @DeleteMapping("/{creativeId}")
    @Operation(summary = "Delete creative", description = "Delete a creative")
    public ResponseEntity<Void> deleteCreative(
            @PathVariable UUID orgId,
            @PathVariable UUID creativeId) {
        creativeService.deleteCreative(orgId, creativeId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate creative with AI", description = "Generate ad copy or images using AI (FREE: Groq + Pollinations)")
    public ResponseEntity<GeneratedCreativeResponse> generateCreative(
            @PathVariable UUID orgId,
            @Valid @RequestBody GenerateCreativeRequest request) {
        return ResponseEntity.ok(creativeService.generateCreative(orgId, request));
    }

    @PostMapping("/generate/save")
    @Operation(summary = "Save generated creative", description = "Save AI-generated content as a creative")
    public ResponseEntity<AdCreativeResponse> saveGeneratedCreative(
            @PathVariable UUID orgId,
            @RequestBody GeneratedCreativeResponse generated,
            @RequestParam(required = false) String name) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(creativeService.saveGeneratedCreative(orgId, generated, name));
    }
}
