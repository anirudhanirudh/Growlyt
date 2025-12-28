package com.growlyt.module.cro.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.CroRecommendationResponse;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for CRO recommendations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CroRecommendationService {

    private final CroRecommendationRepository recommendationRepository;
    private final FormAnalyticsRepository formAnalyticsRepository;
    private final SessionRecordingRepository sessionRepository;
    private final HeatmapDataRepository heatmapRepository;
    private final ExperimentRepository experimentRepository;

    /**
     * Get recommendations for a website.
     */
    @Transactional(readOnly = true)
    public Page<CroRecommendationResponse> getRecommendations(UUID organizationId, UUID websiteId,
            RecommendationStatus status, Pageable pageable) {
        Page<CroRecommendation> recommendations;
        if (status != null) {
            recommendations = recommendationRepository.findByWebsiteIdOrderByPriorityDesc(websiteId, pageable);
        } else {
            recommendations = recommendationRepository.findByWebsiteIdOrderByPriorityDesc(websiteId, pageable);
        }
        return recommendations.map(this::mapToResponse);
    }

    /**
     * Get top pending recommendations.
     */
    @Transactional(readOnly = true)
    public List<CroRecommendationResponse> getTopRecommendations(UUID websiteId, int limit) {
        List<CroRecommendation> recommendations = recommendationRepository.findPendingByWebsite(
                websiteId, PageRequest.of(0, limit));
        return recommendations.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Get a single recommendation.
     */
    @Transactional(readOnly = true)
    public CroRecommendationResponse getRecommendation(UUID organizationId, UUID recommendationId) {
        CroRecommendation recommendation = recommendationRepository.findByIdAndOrganizationId(recommendationId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));
        return mapToResponse(recommendation);
    }

    /**
     * Mark recommendation as testing (creates experiment).
     */
    @Transactional
    public CroRecommendationResponse startTesting(UUID organizationId, UUID recommendationId, UUID experimentId) {
        CroRecommendation recommendation = recommendationRepository.findByIdAndOrganizationId(recommendationId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));

        recommendation.startTesting(experimentId);
        recommendation = recommendationRepository.save(recommendation);

        log.info("Started testing recommendation {} with experiment {}", recommendationId, experimentId);
        return mapToResponse(recommendation);
    }

    /**
     * Mark recommendation as implemented.
     */
    @Transactional
    public CroRecommendationResponse markImplemented(UUID organizationId, UUID recommendationId, UUID userId) {
        CroRecommendation recommendation = recommendationRepository.findByIdAndOrganizationId(recommendationId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));

        recommendation.markImplemented(userId);
        recommendation = recommendationRepository.save(recommendation);

        log.info("Marked recommendation {} as implemented", recommendationId);
        return mapToResponse(recommendation);
    }

    /**
     * Dismiss a recommendation.
     */
    @Transactional
    public CroRecommendationResponse dismissRecommendation(UUID organizationId, UUID recommendationId, UUID userId, String reason) {
        CroRecommendation recommendation = recommendationRepository.findByIdAndOrganizationId(recommendationId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));

        recommendation.dismiss(userId, reason);
        recommendation = recommendationRepository.save(recommendation);

        log.info("Dismissed recommendation {} with reason: {}", recommendationId, reason);
        return mapToResponse(recommendation);
    }

    /**
     * Get recommendation statistics.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getRecommendationStats(UUID websiteId) {
        Map<String, Object> stats = new HashMap<>();

        long pending = recommendationRepository.countByWebsiteIdAndStatus(websiteId, RecommendationStatus.PENDING);
        long testing = recommendationRepository.countByWebsiteIdAndStatus(websiteId, RecommendationStatus.TESTING);
        long implemented = recommendationRepository.countByWebsiteIdAndStatus(websiteId, RecommendationStatus.IMPLEMENTED);
        long highImpact = recommendationRepository.countHighImpactPending(websiteId);

        stats.put("pending", pending);
        stats.put("testing", testing);
        stats.put("implemented", implemented);
        stats.put("highImpactPending", highImpact);

        List<Object[]> byType = recommendationRepository.countByType(websiteId);
        Map<String, Long> typeCounts = byType.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> ((Number) row[1]).longValue()
                ));
        stats.put("byType", typeCounts);

        return stats;
    }

    /**
     * Generate recommendations based on analytics (scheduled job).
     */
    @Scheduled(cron = "0 0 4 * * ?") // 4 AM daily
    @Transactional
    public void generateRecommendations() {
        log.info("Starting CRO recommendation generation");

        // Get all websites with recent activity
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        Instant thirtyDaysAgoInstant = Instant.now().minus(30, ChronoUnit.DAYS);

        // Generate form optimization recommendations
        generateFormRecommendations(thirtyDaysAgo);

        // Generate UX recommendations from session recordings
        generateUxRecommendations(thirtyDaysAgoInstant);

        // Generate heatmap-based recommendations
        generateHeatmapRecommendations(thirtyDaysAgo);

        log.info("Completed CRO recommendation generation");
    }

    /**
     * Manually trigger recommendation generation for a website.
     */
    @Transactional
    public List<CroRecommendationResponse> generateRecommendationsForWebsite(UUID organizationId, UUID websiteId) {
        List<CroRecommendation> recommendations = new ArrayList<>();

        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        Instant thirtyDaysAgoInstant = Instant.now().minus(30, ChronoUnit.DAYS);

        // Form recommendations
        recommendations.addAll(generateFormRecommendationsForWebsite(organizationId, websiteId, thirtyDaysAgo));

        // UX recommendations
        recommendations.addAll(generateUxRecommendationsForWebsite(organizationId, websiteId, thirtyDaysAgoInstant));

        return recommendations.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // Private helper methods

    private void generateFormRecommendations(LocalDate since) {
        List<FormAnalytics> allAnalytics = formAnalyticsRepository.findAll();

        Map<String, List<FormAnalytics>> byWebsiteForm = allAnalytics.stream()
                .filter(a -> a.getDateBucket().isAfter(since))
                .collect(Collectors.groupingBy(a -> a.getWebsiteId() + "|" + a.getFormId()));

        for (Map.Entry<String, List<FormAnalytics>> entry : byWebsiteForm.entrySet()) {
            List<FormAnalytics> analytics = entry.getValue();
            if (analytics.isEmpty()) continue;

            FormAnalytics sample = analytics.get(0);

            int totalViews = analytics.stream().mapToInt(FormAnalytics::getTotalViews).sum();
            int totalSubmissions = analytics.stream().mapToInt(FormAnalytics::getTotalSubmissions).sum();
            int totalAbandons = analytics.stream().mapToInt(FormAnalytics::getTotalAbandons).sum();

            if (totalViews < 100) continue; // Need enough data

            double conversionRate = (double) totalSubmissions / totalViews;
            double abandonRate = totalViews > 0 ? (double) totalAbandons / totalViews : 0;

            // Low conversion rate recommendation
            if (conversionRate < 0.05) {
                createRecommendation(
                        sample.getOrganizationId(),
                        sample.getWebsiteId(),
                        sample.getPageUrl(),
                        RecommendationType.FORM,
                        "Improve Form Conversion Rate",
                        String.format("Form '%s' has a conversion rate of %.1f%%, which is below the 5%% benchmark. " +
                                "Consider simplifying the form, reducing required fields, or improving the value proposition.",
                                sample.getFormId(), conversionRate * 100),
                        String.format("Based on %d views and %d submissions over 30 days", totalViews, totalSubmissions),
                        ImpactLevel.HIGH,
                        ImpactLevel.MEDIUM,
                        80
                );
            }

            // High abandonment rate recommendation
            if (abandonRate > 0.4) {
                createRecommendation(
                        sample.getOrganizationId(),
                        sample.getWebsiteId(),
                        sample.getPageUrl(),
                        RecommendationType.FORM,
                        "Reduce Form Abandonment",
                        String.format("Form '%s' has a %.1f%% abandonment rate. " +
                                "Analyze drop-off points and consider breaking into multiple steps or adding progress indicators.",
                                sample.getFormId(), abandonRate * 100),
                        String.format("%d abandons out of %d form views", totalAbandons, totalViews),
                        ImpactLevel.HIGH,
                        ImpactLevel.MEDIUM,
                        75
                );
            }
        }
    }

    private List<CroRecommendation> generateFormRecommendationsForWebsite(UUID organizationId, UUID websiteId, LocalDate since) {
        List<CroRecommendation> recommendations = new ArrayList<>();
        List<FormAnalytics> analytics = formAnalyticsRepository.findByWebsiteAndDateRange(websiteId, since, LocalDate.now());

        Map<String, List<FormAnalytics>> byForm = analytics.stream()
                .collect(Collectors.groupingBy(FormAnalytics::getFormId));

        for (Map.Entry<String, List<FormAnalytics>> entry : byForm.entrySet()) {
            List<FormAnalytics> formAnalytics = entry.getValue();
            if (formAnalytics.isEmpty()) continue;

            FormAnalytics sample = formAnalytics.get(0);
            int totalViews = formAnalytics.stream().mapToInt(FormAnalytics::getTotalViews).sum();
            int totalSubmissions = formAnalytics.stream().mapToInt(FormAnalytics::getTotalSubmissions).sum();

            if (totalViews < 50) continue;

            double conversionRate = (double) totalSubmissions / totalViews;

            if (conversionRate < 0.05) {
                CroRecommendation rec = createRecommendation(
                        organizationId,
                        websiteId,
                        sample.getPageUrl(),
                        RecommendationType.FORM,
                        "Improve Form Conversion Rate",
                        String.format("Form '%s' has a low conversion rate of %.1f%%. Consider A/B testing form length and layout.",
                                entry.getKey(), conversionRate * 100),
                        String.format("Based on %d views and %d submissions", totalViews, totalSubmissions),
                        ImpactLevel.HIGH,
                        ImpactLevel.MEDIUM,
                        80
                );
                recommendations.add(rec);
            }
        }

        return recommendations;
    }

    private void generateUxRecommendations(Instant since) {
        // Find websites with high frustration sessions
        // Implementation would query session recordings with high frustration scores
        // and generate recommendations based on patterns
    }

    private List<CroRecommendation> generateUxRecommendationsForWebsite(UUID organizationId, UUID websiteId, Instant since) {
        List<CroRecommendation> recommendations = new ArrayList<>();

        long frustratedCount = sessionRepository.countFrustratedSince(websiteId, 50, since);
        Double avgDuration = sessionRepository.avgDurationSince(websiteId, since);
        long convertedCount = sessionRepository.countConvertedSince(websiteId, since);

        // Recommendation for high frustration
        if (frustratedCount > 10) {
            CroRecommendation rec = createRecommendation(
                    organizationId,
                    websiteId,
                    null,
                    RecommendationType.LAYOUT,
                    "Address User Frustration",
                    String.format("Found %d sessions with high frustration scores in the past 30 days. " +
                            "Review session recordings to identify and fix UX issues like rage clicks or navigation problems.",
                            frustratedCount),
                    "Based on session recording frustration analysis",
                    ImpactLevel.HIGH,
                    ImpactLevel.HIGH,
                    90
            );
            recommendations.add(rec);
        }

        // Recommendation for low session duration
        if (avgDuration != null && avgDuration < 30) {
            CroRecommendation rec = createRecommendation(
                    organizationId,
                    websiteId,
                    null,
                    RecommendationType.COPY,
                    "Improve Content Engagement",
                    String.format("Average session duration is only %.0f seconds. " +
                            "Consider improving above-the-fold content or adding engaging elements.",
                            avgDuration),
                    "Based on session duration analysis",
                    ImpactLevel.MEDIUM,
                    ImpactLevel.MEDIUM,
                    65
            );
            recommendations.add(rec);
        }

        return recommendations;
    }

    private void generateHeatmapRecommendations(LocalDate since) {
        // Analyze heatmap data for click patterns and generate recommendations
        // Implementation would look for low-click areas on CTAs, scroll depth issues, etc.
    }

    private CroRecommendation createRecommendation(UUID organizationId, UUID websiteId, String pageUrl,
            RecommendationType type, String title, String description, String evidence,
            ImpactLevel impact, ImpactLevel effort, int priority) {

        CroRecommendation recommendation = CroRecommendation.builder()
                .organizationId(organizationId)
                .websiteId(websiteId)
                .pageUrl(pageUrl)
                .recommendationType(type)
                .title(title)
                .description(description)
                .evidence(evidence)
                .expectedImpact(impact)
                .effortLevel(effort)
                .priority(priority)
                .status(RecommendationStatus.PENDING)
                .build();

        return recommendationRepository.save(recommendation);
    }

    private CroRecommendationResponse mapToResponse(CroRecommendation recommendation) {
        return CroRecommendationResponse.builder()
                .id(recommendation.getId())
                .websiteId(recommendation.getWebsiteId())
                .pageUrl(recommendation.getPageUrl())
                .recommendationType(recommendation.getRecommendationType())
                .title(recommendation.getTitle())
                .description(recommendation.getDescription())
                .evidence(recommendation.getEvidence())
                .suggestedChanges(recommendation.getSuggestedChanges())
                .expectedImpact(recommendation.getExpectedImpact())
                .effortLevel(recommendation.getEffortLevel())
                .priority(recommendation.getPriority())
                .status(recommendation.getStatus())
                .relatedExperimentId(recommendation.getRelatedExperimentId())
                .generatedAt(recommendation.getGeneratedAt())
                .actionedAt(recommendation.getActionedAt())
                .dismissedReason(recommendation.getDismissedReason())
                .build();
    }
}
