package com.growlyt.module.localseo.service;

import com.growlyt.module.localseo.dto.LocalSeoDashboardResponse;
import com.growlyt.module.localseo.entity.GbpProfile;
import com.growlyt.module.localseo.entity.Review;
import com.growlyt.module.localseo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Local SEO Dashboard aggregations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalSeoDashboardService {

    private final GbpProfileRepository gbpProfileRepository;
    private final ReviewRepository reviewRepository;
    private final CitationRepository citationRepository;
    private final LocationPageRepository locationPageRepository;

    /**
     * Get the Local SEO dashboard overview.
     */
    @Transactional(readOnly = true)
    public LocalSeoDashboardResponse getDashboard(UUID organizationId) {
        return LocalSeoDashboardResponse.builder()
                .overview(buildOverview(organizationId))
                .gbpProfile(buildGbpProfileSummary(organizationId))
                .reviewsSummary(buildReviewsSummary(organizationId))
                .citationsSummary(buildCitationsSummary(organizationId))
                .localContent(buildLocalContentSummary(organizationId))
                .build();
    }

    private LocalSeoDashboardResponse.Overview buildOverview(UUID organizationId) {
        Double avgOptimizationScore = gbpProfileRepository.getAverageOptimizationScore(organizationId);
        BigDecimal avgRating = reviewRepository.getAverageRating(organizationId);
        long totalReviews = reviewRepository.countByOrganizationId(organizationId);

        Instant oneMonthAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        long reviewsThisMonth = reviewRepository.countReviewsSince(organizationId, oneMonthAgo);

        Double avgNapScore = citationRepository.getAverageNapScore(organizationId);

        return LocalSeoDashboardResponse.Overview.builder()
                .gbpOptimizationScore(avgOptimizationScore != null ? avgOptimizationScore.intValue() : 0)
                .averageRating(avgRating != null ? avgRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .totalReviews(totalReviews)
                .reviewsThisMonth(reviewsThisMonth)
                .citationScore(avgNapScore != null ? avgNapScore.intValue() : 0)
                .localRankings(LocalSeoDashboardResponse.LocalRankings.builder()
                        .top3(5)  // Placeholder - would come from ranking tracking
                        .top10(12)
                        .build())
                .build();
    }

    private LocalSeoDashboardResponse.GbpProfileSummary buildGbpProfileSummary(UUID organizationId) {
        List<GbpProfile> profiles = gbpProfileRepository.findByOrganizationIdOrderByBusinessNameAsc(organizationId);

        if (profiles.isEmpty()) {
            return null;
        }

        GbpProfile primary = profiles.get(0);

        List<String> issues = new ArrayList<>();
        if (primary.getOptimizationIssues() != null) {
            for (Map<String, Object> issue : primary.getOptimizationIssues()) {
                if ("high".equals(issue.get("severity"))) {
                    issues.add((String) issue.get("issue"));
                }
            }
        }

        return LocalSeoDashboardResponse.GbpProfileSummary.builder()
                .id(primary.getId())
                .businessName(primary.getBusinessName())
                .verificationStatus(primary.getVerificationStatus())
                .lastSynced(primary.getLastSyncedAt())
                .optimizationScore(primary.getOptimizationScore())
                .issues(issues.subList(0, Math.min(3, issues.size())))
                .build();
    }

    private LocalSeoDashboardResponse.ReviewsSummary buildReviewsSummary(UUID organizationId) {
        BigDecimal avgRating = reviewRepository.getAverageRating(organizationId);
        long totalReviews = reviewRepository.countByOrganizationId(organizationId);
        long pendingResponses = reviewRepository.countPendingResponses(organizationId);

        // Platform stats
        List<Object[]> platformData = reviewRepository.getStatsByPlatform(organizationId);
        Map<String, LocalSeoDashboardResponse.PlatformStats> byPlatform = new HashMap<>();
        for (Object[] row : platformData) {
            String platform = (String) row[0];
            Long count = (Long) row[1];
            Double avgPlatformRating = row[2] != null ? ((Number) row[2]).doubleValue() : null;

            byPlatform.put(platform, LocalSeoDashboardResponse.PlatformStats.builder()
                    .count(count)
                    .avgRating(avgPlatformRating != null ? BigDecimal.valueOf(avgPlatformRating).setScale(1, RoundingMode.HALF_UP) : null)
                    .build());
        }

        // Recent reviews
        List<Review> recent = reviewRepository.findByOrganizationIdOrderByReviewDateDesc(
                organizationId, PageRequest.of(0, 5)).getContent();

        List<LocalSeoDashboardResponse.RecentReview> recentReviews = recent.stream()
                .map(r -> LocalSeoDashboardResponse.RecentReview.builder()
                        .id(r.getId())
                        .platform(r.getPlatform())
                        .rating(r.getRating().intValue())
                        .excerpt(r.getReviewText() != null && r.getReviewText().length() > 100
                                ? r.getReviewText().substring(0, 100) + "..."
                                : r.getReviewText())
                        .date(r.getReviewDate())
                        .reviewerName(r.getReviewerName())
                        .status(r.getStatus())
                        .build())
                .collect(Collectors.toList());

        return LocalSeoDashboardResponse.ReviewsSummary.builder()
                .averageRating(avgRating != null ? avgRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .totalReviews(totalReviews)
                .byPlatform(byPlatform)
                .recentReviews(recentReviews)
                .pendingResponses(pendingResponses)
                .build();
    }

    private LocalSeoDashboardResponse.CitationsSummary buildCitationsSummary(UUID organizationId) {
        Double avgNapScore = citationRepository.getAverageNapScore(organizationId);
        long totalCitations = citationRepository.countByOrganizationId(organizationId);
        long consistentCitations = citationRepository.countConsistentCitations(organizationId);
        long inconsistentCitations = citationRepository.countInconsistentCitations(organizationId);

        // Count recent submissions (last 30 days) - would need a proper query
        long recentSubmissions = 0;

        return LocalSeoDashboardResponse.CitationsSummary.builder()
                .napScore(avgNapScore != null ? avgNapScore.intValue() : 0)
                .totalCitations(totalCitations)
                .consistentCitations(consistentCitations)
                .issuesCitations(inconsistentCitations)
                .recentSubmissions(recentSubmissions)
                .build();
    }

    private LocalSeoDashboardResponse.LocalContentSummary buildLocalContentSummary(UUID organizationId) {
        long totalPages = locationPageRepository.countByOrganizationId(organizationId);
        long publishedPages = locationPageRepository.countPublishedPages(organizationId);
        Long totalTraffic = locationPageRepository.getTotalTraffic(organizationId);

        long avgTraffic = publishedPages > 0 && totalTraffic != null
                ? totalTraffic / publishedPages
                : 0L;

        return LocalSeoDashboardResponse.LocalContentSummary.builder()
                .locationPages(totalPages)
                .publishedPages(publishedPages)
                .avgLocalTraffic(avgTraffic)
                .build();
    }
}
