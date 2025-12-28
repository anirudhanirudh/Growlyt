package com.growlyt.module.localseo.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.localseo.dto.*;
import com.growlyt.module.localseo.entity.Review;
import com.growlyt.module.localseo.entity.ReviewResponse;
import com.growlyt.module.localseo.repository.ReviewRepository;
import com.growlyt.module.localseo.repository.ReviewResponseRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Review operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewResponseRepository reviewResponseRepository;
    private final ReviewResponseAiService reviewResponseAiService;

    /**
     * Get reviews with filtering and pagination.
     */
    @Transactional(readOnly = true)
    public ReviewListResponse getReviews(
            UUID organizationId,
            String platform,
            String sentiment,
            String status,
            BigDecimal minRating,
            BigDecimal maxRating,
            Pageable pageable) {

        Specification<Review> spec = buildReviewSpecification(organizationId, platform, sentiment, status, minRating, maxRating);
        Page<Review> page = reviewRepository.findAll(spec, pageable);

        List<com.growlyt.module.localseo.dto.ReviewResponse> items = page.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        BigDecimal avgRating = reviewRepository.getAverageRating(organizationId);
        long totalReviews = reviewRepository.countByOrganizationId(organizationId);
        long pendingResponses = reviewRepository.countPendingResponses(organizationId);

        Map<String, Long> bySentiment = new HashMap<>();
        List<Object[]> sentimentCounts = reviewRepository.countBySentiment(organizationId);
        for (Object[] row : sentimentCounts) {
            String s = (String) row[0];
            Long count = (Long) row[1];
            if (s != null) {
                bySentiment.put(s, count);
            }
        }

        return ReviewListResponse.builder()
                .items(items)
                .pagination(ReviewListResponse.Pagination.builder()
                        .page(page.getNumber())
                        .size(page.getSize())
                        .total(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .summary(ReviewListResponse.Summary.builder()
                        .averageRating(avgRating != null ? avgRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                        .totalReviews(totalReviews)
                        .pendingResponses(pendingResponses)
                        .bySentiment(bySentiment)
                        .build())
                .build();
    }

    /**
     * Get a specific review.
     */
    @Transactional(readOnly = true)
    public com.growlyt.module.localseo.dto.ReviewResponse getReview(UUID organizationId, UUID reviewId) {
        Review review = reviewRepository.findByOrganizationIdAndId(organizationId, reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return mapToResponse(review);
    }

    /**
     * Get review analytics.
     */
    @Transactional(readOnly = true)
    public ReviewAnalyticsResponse getAnalytics(UUID organizationId) {
        BigDecimal avgRating = reviewRepository.getAverageRating(organizationId);
        long totalReviews = reviewRepository.countByOrganizationId(organizationId);

        Instant oneMonthAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        long reviewsThisMonth = reviewRepository.countReviewsSince(organizationId, oneMonthAgo);

        long respondedReviews = totalReviews - reviewRepository.countPendingResponses(organizationId);
        BigDecimal responseRate = totalReviews > 0
                ? BigDecimal.valueOf(respondedReviews).divide(BigDecimal.valueOf(totalReviews), 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        // Platform stats
        List<Object[]> platformData = reviewRepository.getStatsByPlatform(organizationId);
        List<ReviewAnalyticsResponse.PlatformStats> platformStats = platformData.stream()
                .map(row -> ReviewAnalyticsResponse.PlatformStats.builder()
                        .platform((String) row[0])
                        .count((Long) row[1])
                        .averageRating(row[2] != null ? ((Number) row[2]).doubleValue() > 0 ? BigDecimal.valueOf(((Number) row[2]).doubleValue()).setScale(1, RoundingMode.HALF_UP) : null : null)
                        .trend("stable")
                        .build())
                .collect(Collectors.toList());

        // Rating distribution
        Map<Integer, Long> ratingDistribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            ratingDistribution.put(i, 0L);
        }

        return ReviewAnalyticsResponse.builder()
                .overview(ReviewAnalyticsResponse.Overview.builder()
                        .averageRating(avgRating != null ? avgRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                        .totalReviews(totalReviews)
                        .reviewsThisMonth(reviewsThisMonth)
                        .ratingTrend("stable")
                        .responseRate(responseRate)
                        .avgResponseTime("24h")
                        .build())
                .ratingDistribution(ratingDistribution)
                .byPlatform(platformStats)
                .sentimentTrend(new ArrayList<>())
                .topKeywords(new ArrayList<>())
                .competitorComparison(ReviewAnalyticsResponse.CompetitorComparison.builder()
                        .yourRating(avgRating != null ? avgRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                        .localAverage(BigDecimal.valueOf(4.2))
                        .industryAverage(BigDecimal.valueOf(4.1))
                        .build())
                .build();
    }

    /**
     * Mark review as read.
     */
    @Transactional
    public com.growlyt.module.localseo.dto.ReviewResponse markAsRead(UUID organizationId, UUID reviewId) {
        Review review = reviewRepository.findByOrganizationIdAndId(organizationId, reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if ("new".equals(review.getStatus())) {
            review.setStatus("read");
            review = reviewRepository.save(review);
        }

        return mapToResponse(review);
    }

    /**
     * Toggle featured status.
     */
    @Transactional
    public com.growlyt.module.localseo.dto.ReviewResponse toggleFeatured(UUID organizationId, UUID reviewId) {
        Review review = reviewRepository.findByOrganizationIdAndId(organizationId, reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        review.setIsFeatured(!review.getIsFeatured());
        review = reviewRepository.save(review);

        return mapToResponse(review);
    }

    /**
     * Flag a review.
     */
    @Transactional
    public com.growlyt.module.localseo.dto.ReviewResponse flagReview(UUID organizationId, UUID reviewId, String reason) {
        Review review = reviewRepository.findByOrganizationIdAndId(organizationId, reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        review.setIsFlagged(true);
        review.setFlagReason(reason);
        review = reviewRepository.save(review);

        return mapToResponse(review);
    }

    /**
     * Generate AI response suggestion.
     */
    @Transactional
    public GeneratedReviewResponseResult generateResponse(UUID organizationId, UUID reviewId, GenerateReviewResponseRequest request) {
        Review review = reviewRepository.findByOrganizationIdAndId(organizationId, reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        GeneratedReviewResponseResult result = reviewResponseAiService.generateResponse(review, request);

        // Save as drafted response
        review.setDraftedResponse(result.getSuggestedResponse());
        review.setDraftedResponseTone(request.getTone());
        review.setDraftedResponseGeneratedAt(Instant.now());
        review.setResponseDrafted(true);
        reviewRepository.save(review);

        return result;
    }

    /**
     * Submit a response to a review.
     */
    @Transactional
    public com.growlyt.module.localseo.dto.ReviewResponse respondToReview(
            UUID organizationId,
            UUID reviewId,
            RespondToReviewRequest request,
            UUID userId) {

        Review review = reviewRepository.findByOrganizationIdAndId(organizationId, reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        // Create response record
        ReviewResponse response = ReviewResponse.builder()
                .reviewId(reviewId)
                .responseType(Boolean.TRUE.equals(request.getPublishImmediately()) ? "published" : "draft")
                .responseText(request.getResponseText())
                .tone(review.getDraftedResponseTone())
                .isAiGenerated(review.getResponseDrafted() && request.getResponseText().equals(review.getDraftedResponse()))
                .publishedAt(Boolean.TRUE.equals(request.getPublishImmediately()) ? Instant.now() : null)
                .publishedToPlatform(Boolean.TRUE.equals(request.getPublishImmediately()))
                .createdBy(userId)
                .build();

        reviewResponseRepository.save(response);

        // Update review
        if (Boolean.TRUE.equals(request.getPublishImmediately())) {
            review.setResponseText(request.getResponseText());
            review.setResponseDate(Instant.now());
            review.setStatus("responded");
        }
        review.setDraftedResponse(request.getResponseText());
        review.setResponseDrafted(true);
        review = reviewRepository.save(review);

        log.info("Responded to review {}", reviewId);
        return mapToResponse(review);
    }

    /**
     * Get needs attention reviews.
     */
    @Transactional(readOnly = true)
    public List<com.growlyt.module.localseo.dto.ReviewResponse> getNeedsAttention(UUID organizationId) {
        return reviewRepository.findNeedsAttention(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Specification<Review> buildReviewSpecification(
            UUID organizationId,
            String platform,
            String sentiment,
            String status,
            BigDecimal minRating,
            BigDecimal maxRating) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("organizationId"), organizationId));

            if (platform != null && !platform.isBlank()) {
                predicates.add(cb.equal(root.get("platform"), platform));
            }
            if (sentiment != null && !sentiment.isBlank()) {
                predicates.add(cb.equal(root.get("sentiment"), sentiment));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), minRating));
            }
            if (maxRating != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("rating"), maxRating));
            }

            query.orderBy(cb.desc(root.get("reviewDate")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private com.growlyt.module.localseo.dto.ReviewResponse mapToResponse(Review review) {
        String platformIcon = switch (review.getPlatform().toLowerCase()) {
            case "google" -> "google";
            case "yelp" -> "yelp";
            case "facebook" -> "facebook";
            case "tripadvisor" -> "tripadvisor";
            default -> "star";
        };

        return com.growlyt.module.localseo.dto.ReviewResponse.builder()
                .id(review.getId())
                .platform(review.getPlatform())
                .platformIcon(platformIcon)
                .reviewerName(review.getReviewerName())
                .reviewerAvatarUrl(review.getReviewerAvatarUrl())
                .reviewerProfileUrl(review.getReviewerProfileUrl())
                .rating(review.getRating())
                .reviewText(review.getReviewText())
                .reviewDate(review.getReviewDate())
                .photos(review.getPhotos())
                .sentiment(review.getSentiment())
                .sentimentScore(review.getSentimentScore())
                .keywords(review.getKeywords())
                .status(review.getStatus())
                .hasResponse(review.getResponseText() != null)
                .responseText(review.getResponseText())
                .responseDate(review.getResponseDate())
                .responseAuthor(review.getResponseAuthor())
                .hasDraftedResponse(review.getResponseDrafted())
                .draftedResponse(review.getDraftedResponse())
                .draftedResponseTone(review.getDraftedResponseTone())
                .isFeatured(review.getIsFeatured())
                .isFlagged(review.getIsFlagged())
                .flagReason(review.getFlagReason())
                .needsAttention(review.getNeedsAttention())
                .attentionReason(review.getAttentionReason())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
