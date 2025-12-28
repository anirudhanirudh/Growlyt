package com.growlyt.module.distribution.service;

import com.growlyt.module.distribution.dto.DistributionDashboardDto;
import com.growlyt.module.distribution.dto.RepurposedContentDto;
import com.growlyt.module.distribution.dto.SocialAccountDto;
import com.growlyt.module.distribution.dto.SocialPostDto;
import com.growlyt.module.distribution.entity.EmailIntegration;
import com.growlyt.module.distribution.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Distribution Dashboard.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DistributionDashboardService {

    private final SocialAccountService socialAccountService;
    private final SocialPostService postService;
    private final SocialAnalyticsService analyticsService;
    private final ContentRepurposingService repurposingService;
    private final EmailIntegrationService emailIntegrationService;
    private final NewsletterService newsletterService;
    private final SyndicationService syndicationService;

    private final SocialAccountRepository socialAccountRepository;
    private final SocialPostRepository socialPostRepository;
    private final SocialAnalyticsRepository analyticsRepository;
    private final RepurposedContentRepository repurposedContentRepository;
    private final EmailIntegrationRepository emailIntegrationRepository;
    private final NewsletterRepository newsletterRepository;
    private final SyndicationSubmissionRepository syndicationSubmissionRepository;

    /**
     * Get the distribution dashboard.
     */
    @Transactional(readOnly = true)
    public DistributionDashboardDto.DashboardResponse getDashboard(UUID organizationId) {
        // Build social metrics
        DistributionDashboardDto.SocialMetrics socialMetrics = buildSocialMetrics(organizationId);

        // Build email metrics
        DistributionDashboardDto.EmailMetrics emailMetrics = buildEmailMetrics(organizationId);

        // Build syndication metrics
        DistributionDashboardDto.SyndicationMetrics syndicationMetrics = buildSyndicationMetrics(organizationId);

        // Build repurposing metrics
        DistributionDashboardDto.RepurposingMetrics repurposingMetrics = buildRepurposingMetrics(organizationId);

        // Get connected accounts
        List<SocialAccountDto.Response> connectedAccounts = socialAccountService.getActiveAccounts(organizationId);

        // Get upcoming posts
        List<SocialPostDto.Response> upcomingPosts = postService.getUpcomingPosts(organizationId, 5);

        // Get pending suggestions
        List<RepurposedContentDto.Response> pendingSuggestions = repurposingService
                .getSuggestions(organizationId, "suggested", PageRequest.of(0, 5));

        // Get optimal times
        List<SocialPostDto.OptimalTimeSuggestion> optimalTimes = postService.getOptimalTimes(organizationId, null);

        return DistributionDashboardDto.DashboardResponse.builder()
                .social(socialMetrics)
                .email(emailMetrics)
                .syndication(syndicationMetrics)
                .repurposing(repurposingMetrics)
                .connectedAccounts(connectedAccounts)
                .upcomingPosts(upcomingPosts)
                .pendingSuggestions(pendingSuggestions)
                .optimalTimes(optimalTimes.stream().limit(3).toList())
                .build();
    }

    private DistributionDashboardDto.SocialMetrics buildSocialMetrics(UUID organizationId) {
        long connectedAccounts = socialAccountRepository.countActiveByOrganizationId(organizationId);
        long totalFollowers = socialAccountRepository.getTotalFollowers(organizationId);

        Instant monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        long publishedThisMonth = socialPostRepository.countPublishedSince(organizationId, monthStart);

        long scheduledPosts = socialPostRepository.findByOrganizationIdAndStatus(
                organizationId, "scheduled", PageRequest.of(0, 1)).getTotalElements();

        // Get analytics data
        LocalDate today = LocalDate.now();
        LocalDate monthAgo = today.minusDays(30);
        var analyticsData = analyticsService.getDashboard(organizationId, monthAgo, today);

        // Posts by platform
        Map<String, Integer> postsByPlatform = new HashMap<>();
        List<Object[]> platformCounts = socialPostRepository.countPublishedByPlatformSince(organizationId, monthStart);
        for (Object[] row : platformCounts) {
            postsByPlatform.put((String) row[0], ((Long) row[1]).intValue());
        }

        Map<String, Long> engagementsByPlatform = analyticsData.getByPlatform().stream()
                .collect(Collectors.toMap(
                        p -> p.getPlatform(),
                        p -> p.getEngagements()
                ));

        return DistributionDashboardDto.SocialMetrics.builder()
                .connectedAccounts((int) connectedAccounts)
                .totalFollowers(totalFollowers)
                .scheduledPosts((int) scheduledPosts)
                .publishedThisMonth((int) publishedThisMonth)
                .totalImpressions(analyticsData.getOverview().getTotalImpressions())
                .totalEngagements(analyticsData.getOverview().getTotalEngagements())
                .avgEngagementRate(analyticsData.getOverview().getAvgEngagementRate())
                .postsByPlatform(postsByPlatform)
                .engagementsByPlatform(engagementsByPlatform)
                .build();
    }

    private DistributionDashboardDto.EmailMetrics buildEmailMetrics(UUID organizationId) {
        List<EmailIntegration> integrations = emailIntegrationRepository.findByOrganizationIdAndIsActiveTrue(organizationId);

        int totalSubscribers = integrations.stream()
                .mapToInt(EmailIntegration::getTotalSubscribers)
                .sum();

        Instant monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        long newslettersSentThisMonth = newsletterRepository.countSentSince(organizationId, monthStart);

        long scheduledNewsletters = newsletterRepository.findByOrganizationIdAndStatus(
                organizationId, "scheduled", PageRequest.of(0, 1)).getTotalElements();

        return DistributionDashboardDto.EmailMetrics.builder()
                .connectedPlatforms(integrations.size())
                .totalSubscribers(totalSubscribers)
                .newslettersSentThisMonth((int) newslettersSentThisMonth)
                .scheduledNewsletters((int) scheduledNewsletters)
                .avgOpenRate(BigDecimal.valueOf(0.25)) // Placeholder
                .avgClickRate(BigDecimal.valueOf(0.05)) // Placeholder
                .totalOpens(0)
                .totalClicks(0)
                .build();
    }

    private DistributionDashboardDto.SyndicationMetrics buildSyndicationMetrics(UUID organizationId) {
        var summary = syndicationService.getSummary(organizationId);

        return DistributionDashboardDto.SyndicationMetrics.builder()
                .availableChannels(summary.getTotalChannels())
                .pendingSubmissions(summary.getPendingSubmissions())
                .publishedSubmissions(summary.getPublishedSubmissions())
                .totalTraffic(summary.getTotalTrafficGenerated())
                .totalBacklinks(summary.getTotalBacklinksGained())
                .haroOpportunities(syndicationService.getHaroQueries(organizationId).size())
                .build();
    }

    private DistributionDashboardDto.RepurposingMetrics buildRepurposingMetrics(UUID organizationId) {
        var summary = repurposingService.getSuggestionsSummary(organizationId);

        return DistributionDashboardDto.RepurposingMetrics.builder()
                .pendingSuggestions(summary.getPendingSuggestions())
                .approvedThisWeek(summary.getApprovedThisWeek())
                .publishedThisWeek(summary.getPublishedThisWeek())
                .byContentType(summary.getByContentType())
                .build();
    }
}
