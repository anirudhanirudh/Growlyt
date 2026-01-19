package com.growlyt.module.ads.controller;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.service.AdAudienceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{orgId}/ads/audiences")
@RequiredArgsConstructor
@Tag(name = "Ad Audiences", description = "Audience management APIs")
public class AdAudienceController {

    private final AdAudienceService audienceService;

    @GetMapping
    @Operation(summary = "List audiences", description = "Get paginated list of audiences with optional filters")
    public ResponseEntity<Page<AdAudienceResponse>> getAudiences(
            @PathVariable UUID orgId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(audienceService.getAudiences(orgId, type, search, pageable));
    }

    @GetMapping("/{audienceId}")
    @Operation(summary = "Get audience", description = "Get audience details by ID")
    public ResponseEntity<AdAudienceResponse> getAudience(
            @PathVariable UUID orgId,
            @PathVariable UUID audienceId) {
        return ResponseEntity.ok(audienceService.getAudience(orgId, audienceId));
    }

    @PostMapping
    @Operation(summary = "Create audience", description = "Create a new audience")
    public ResponseEntity<AdAudienceResponse> createAudience(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateAudienceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(audienceService.createAudience(orgId, request));
    }

    @PutMapping("/{audienceId}")
    @Operation(summary = "Update audience", description = "Update an existing audience")
    public ResponseEntity<AdAudienceResponse> updateAudience(
            @PathVariable UUID orgId,
            @PathVariable UUID audienceId,
            @Valid @RequestBody CreateAudienceRequest request) {
        return ResponseEntity.ok(audienceService.updateAudience(orgId, audienceId, request));
    }

    @DeleteMapping("/{audienceId}")
    @Operation(summary = "Delete audience", description = "Delete an audience")
    public ResponseEntity<Void> deleteAudience(
            @PathVariable UUID orgId,
            @PathVariable UUID audienceId) {
        audienceService.deleteAudience(orgId, audienceId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{audienceId}/lookalike")
    @Operation(summary = "Create lookalike", description = "Create a lookalike audience from source")
    public ResponseEntity<AdAudienceResponse> createLookalike(
            @PathVariable UUID orgId,
            @PathVariable UUID audienceId,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") Integer percentage) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(audienceService.createLookalike(orgId, audienceId, name, percentage));
    }

    @PostMapping("/suggest")
    @Operation(summary = "Suggest audiences", description = "Get AI-powered audience suggestions")
    public ResponseEntity<List<AdAudienceResponse>> suggestAudiences(
            @PathVariable UUID orgId,
            @RequestParam(required = false) String businessType,
            @RequestParam(required = false) String targetMarket) {
        return ResponseEntity.ok(audienceService.suggestAudiences(orgId, businessType, targetMarket));
    }
}
