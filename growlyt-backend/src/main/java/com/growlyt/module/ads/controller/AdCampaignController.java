package com.growlyt.module.ads.controller;

import com.growlyt.module.ads.dto.*;
import com.growlyt.module.ads.service.AdCampaignService;
import com.growlyt.module.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{orgId}/ads/campaigns")
@RequiredArgsConstructor
@Tag(name = "Ad Campaigns", description = "Campaign management APIs")
public class AdCampaignController {

    private final AdCampaignService campaignService;

    @GetMapping
    @Operation(summary = "List campaigns", description = "Get paginated list of campaigns with optional filters")
    public ResponseEntity<Page<AdCampaignResponse>> getCampaigns(
            @PathVariable UUID orgId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(campaignService.getCampaigns(orgId, status, platform, search, pageable));
    }

    @GetMapping("/{campaignId}")
    @Operation(summary = "Get campaign", description = "Get campaign details by ID")
    public ResponseEntity<AdCampaignResponse> getCampaign(
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId) {
        return ResponseEntity.ok(campaignService.getCampaign(orgId, campaignId));
    }

    @PostMapping
    @Operation(summary = "Create campaign", description = "Create a new ad campaign")
    public ResponseEntity<AdCampaignResponse> createCampaign(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateCampaignRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(campaignService.createCampaign(orgId, request, user));
    }

    @PutMapping("/{campaignId}")
    @Operation(summary = "Update campaign", description = "Update an existing campaign")
    public ResponseEntity<AdCampaignResponse> updateCampaign(
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId,
            @Valid @RequestBody UpdateCampaignRequest request) {
        return ResponseEntity.ok(campaignService.updateCampaign(orgId, campaignId, request));
    }

    @DeleteMapping("/{campaignId}")
    @Operation(summary = "Delete campaign", description = "Delete a campaign")
    public ResponseEntity<Void> deleteCampaign(
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId) {
        campaignService.deleteCampaign(orgId, campaignId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{campaignId}/launch")
    @Operation(summary = "Launch campaign", description = "Launch a draft campaign for review")
    public ResponseEntity<AdCampaignResponse> launchCampaign(
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId) {
        return ResponseEntity.ok(campaignService.launchCampaign(orgId, campaignId));
    }

    @PostMapping("/{campaignId}/pause")
    @Operation(summary = "Pause campaign", description = "Pause an active campaign")
    public ResponseEntity<AdCampaignResponse> pauseCampaign(
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId) {
        return ResponseEntity.ok(campaignService.pauseCampaign(orgId, campaignId));
    }

    @PostMapping("/{campaignId}/resume")
    @Operation(summary = "Resume campaign", description = "Resume a paused campaign")
    public ResponseEntity<AdCampaignResponse> resumeCampaign(
            @PathVariable UUID orgId,
            @PathVariable UUID campaignId) {
        return ResponseEntity.ok(campaignService.resumeCampaign(orgId, campaignId));
    }
}
