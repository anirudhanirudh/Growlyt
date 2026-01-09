package com.growlyt.module.external.controller;

import com.growlyt.module.external.dto.InfluencerDto;
import com.growlyt.module.external.service.InfluencerToolkitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Influencer Toolkit (BE-346).
 * Handles influencer profiles, hashtag research, trending topics, and content ideas.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/influencer")
@RequiredArgsConstructor
@Tag(name = "Influencer Toolkit", description = "Influencer profile, hashtag research, trending topics, and content ideas")
public class InfluencerController {

    private final InfluencerToolkitService influencerService;

    // ===== PROFILE ENDPOINTS =====

    @GetMapping("/profile")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get influencer profile", description = "Get or create the current user's influencer profile")
    public ResponseEntity<InfluencerDto.ProfileResponse> getProfile(
            @PathVariable UUID organizationId,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(influencerService.getOrCreateProfile(organizationId, userId));
    }

    @PutMapping("/profile")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update influencer profile", description = "Update the current user's influencer profile")
    public ResponseEntity<InfluencerDto.ProfileResponse> updateProfile(
            @PathVariable UUID organizationId,
            @RequestAttribute("userId") UUID userId,
            @Valid @RequestBody InfluencerDto.UpdateProfileRequest request) {
        return ResponseEntity.ok(influencerService.updateProfile(organizationId, userId, request));
    }

    // ===== HASHTAG ENDPOINTS =====

    @GetMapping("/hashtags")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Search hashtags", description = "Search hashtags with optional filters")
    public ResponseEntity<List<InfluencerDto.HashtagResponse>> searchHashtags(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean trendingOnly,
            @RequestParam(defaultValue = "50") Integer limit) {

        InfluencerDto.HashtagSearchRequest request = InfluencerDto.HashtagSearchRequest.builder()
                .query(query)
                .platform(platform)
                .category(category)
                .trendingOnly(trendingOnly)
                .limit(limit)
                .build();

        return ResponseEntity.ok(influencerService.searchHashtags(organizationId, request));
    }

    @PostMapping("/hashtags/suggest")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get hashtag suggestions", description = "Get AI-powered hashtag suggestions for content")
    public ResponseEntity<InfluencerDto.HashtagSuggestionResponse> suggestHashtags(
            @PathVariable UUID organizationId,
            @Valid @RequestBody InfluencerDto.HashtagSuggestionRequest request) {
        return ResponseEntity.ok(influencerService.suggestHashtags(organizationId, request));
    }

    // ===== TRENDING ENDPOINTS =====

    @GetMapping("/trends")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get trending topics", description = "Get current trending topics across platforms")
    public ResponseEntity<List<InfluencerDto.TrendingTopicResponse>> getTrendingTopics(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(defaultValue = "50") Integer limit) {

        InfluencerDto.TrendingFilters filters = InfluencerDto.TrendingFilters.builder()
                .platform(platform)
                .region(region)
                .minScore(minScore)
                .limit(limit)
                .build();

        return ResponseEntity.ok(influencerService.getTrendingTopics(filters));
    }

    // ===== CONTENT IDEAS ENDPOINTS =====

    @GetMapping("/ideas")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "List content ideas", description = "Get paginated list of content ideas")
    public ResponseEntity<Page<InfluencerDto.ContentIdeaResponse>> getContentIdeas(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(influencerService.getContentIdeas(organizationId, pageRequest));
    }

    @GetMapping("/ideas/summary")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get ideas summary", description = "Get summary of content ideas by status")
    public ResponseEntity<InfluencerDto.IdeasSummary> getIdeasSummary(
            @PathVariable UUID organizationId) {
        return ResponseEntity.ok(influencerService.getIdeasSummary(organizationId));
    }

    @PostMapping("/ideas")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Create content idea", description = "Create a new content idea manually")
    public ResponseEntity<InfluencerDto.ContentIdeaResponse> createContentIdea(
            @PathVariable UUID organizationId,
            @RequestAttribute("userId") UUID userId,
            @Valid @RequestBody InfluencerDto.CreateIdeaRequest request) {
        return ResponseEntity.ok(influencerService.createContentIdea(organizationId, userId, request));
    }

    @PostMapping("/ideas/generate")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Generate content ideas", description = "Generate AI-powered content ideas")
    public ResponseEntity<List<InfluencerDto.ContentIdeaResponse>> generateContentIdeas(
            @PathVariable UUID organizationId,
            @RequestAttribute("userId") UUID userId,
            @Valid @RequestBody InfluencerDto.GenerateIdeasRequest request) {
        return ResponseEntity.ok(influencerService.generateContentIdeas(organizationId, userId, request));
    }

    @PutMapping("/ideas/{ideaId}")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_WRITE')")
    @Operation(summary = "Update content idea", description = "Update an existing content idea")
    public ResponseEntity<InfluencerDto.ContentIdeaResponse> updateContentIdea(
            @PathVariable UUID organizationId,
            @PathVariable UUID ideaId,
            @Valid @RequestBody InfluencerDto.UpdateIdeaRequest request) {
        return ResponseEntity.ok(influencerService.updateContentIdea(organizationId, ideaId, request));
    }

    // ===== ANALYTICS ENDPOINTS =====

    @GetMapping("/analytics")
    @PreAuthorize("@authz.hasOrgAccess(#organizationId, 'DISTRIBUTION_READ')")
    @Operation(summary = "Get cross-platform analytics", description = "Get aggregated analytics across all connected platforms")
    public ResponseEntity<InfluencerDto.CrossPlatformAnalytics> getCrossPlatformAnalytics(
            @PathVariable UUID organizationId,
            @RequestAttribute("userId") UUID userId) {
        return ResponseEntity.ok(influencerService.getCrossPlatformAnalytics(organizationId, userId));
    }
}
