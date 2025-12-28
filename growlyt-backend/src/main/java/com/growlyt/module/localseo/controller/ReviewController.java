package com.growlyt.module.localseo.controller;

import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Controller for Review management.
 */
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/local-seo/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Review management APIs")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    @Operation(summary = "List reviews", description = "Returns paginated reviews with filtering options")
    public ResponseEntity<ReviewListResponse> getReviews(
            @PathVariable("orgId") UUID organizationId,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) BigDecimal maxRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        ReviewListResponse response = reviewService.getReviews(
                organizationId, platform, sentiment, status, minRating, maxRating, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "Get review", description = "Returns a specific review")
    public ResponseEntity<com.growlyt.module.localseo.dto.ReviewResponse> getReview(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID reviewId) {
        com.growlyt.module.localseo.dto.ReviewResponse response = reviewService.getReview(organizationId, reviewId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get review analytics", description = "Returns review analytics and trends")
    public ResponseEntity<ReviewAnalyticsResponse> getAnalytics(
            @PathVariable("orgId") UUID organizationId) {
        ReviewAnalyticsResponse response = reviewService.getAnalytics(organizationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/needs-attention")
    @Operation(summary = "Get reviews needing attention", description = "Returns reviews that need attention (low rating, no response)")
    public ResponseEntity<List<com.growlyt.module.localseo.dto.ReviewResponse>> getNeedsAttention(
            @PathVariable("orgId") UUID organizationId) {
        List<com.growlyt.module.localseo.dto.ReviewResponse> reviews = reviewService.getNeedsAttention(organizationId);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/{reviewId}/mark-read")
    @Operation(summary = "Mark review as read", description = "Marks a review as read")
    public ResponseEntity<com.growlyt.module.localseo.dto.ReviewResponse> markAsRead(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID reviewId) {
        com.growlyt.module.localseo.dto.ReviewResponse response = reviewService.markAsRead(organizationId, reviewId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{reviewId}/toggle-featured")
    @Operation(summary = "Toggle featured status", description = "Toggles the featured status of a review")
    public ResponseEntity<com.growlyt.module.localseo.dto.ReviewResponse> toggleFeatured(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID reviewId) {
        com.growlyt.module.localseo.dto.ReviewResponse response = reviewService.toggleFeatured(organizationId, reviewId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{reviewId}/flag")
    @Operation(summary = "Flag review", description = "Flags a review for attention")
    public ResponseEntity<com.growlyt.module.localseo.dto.ReviewResponse> flagReview(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID reviewId,
            @RequestParam String reason) {
        com.growlyt.module.localseo.dto.ReviewResponse response = reviewService.flagReview(organizationId, reviewId, reason);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{reviewId}/generate-response")
    @Operation(summary = "Generate AI response", description = "Generates an AI-powered response suggestion")
    public ResponseEntity<GeneratedReviewResponseResult> generateResponse(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID reviewId,
            @Valid @RequestBody GenerateReviewResponseRequest request) {
        GeneratedReviewResponseResult result = reviewService.generateResponse(organizationId, reviewId, request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{reviewId}/respond")
    @Operation(summary = "Respond to review", description = "Submits a response to a review")
    public ResponseEntity<com.growlyt.module.localseo.dto.ReviewResponse> respondToReview(
            @PathVariable("orgId") UUID organizationId,
            @PathVariable UUID reviewId,
            @Valid @RequestBody RespondToReviewRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        com.growlyt.module.localseo.dto.ReviewResponse response = reviewService.respondToReview(
                organizationId, reviewId, request, user.getId());
        return ResponseEntity.ok(response);
    }
}
