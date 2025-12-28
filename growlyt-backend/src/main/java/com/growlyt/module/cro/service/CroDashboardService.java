package com.growlyt.module.cro.service;

import com.growlyt.module.cro.dto.*;
import com.growlyt.module.cro.entity.ExperimentStatus;
import com.growlyt.module.cro.entity.RecommendationStatus;
import com.growlyt.module.cro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for CRO dashboard data.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CroDashboardService {

    private final ExperimentRepository experimentRepository;
    private final SessionRecordingRepository sessionRepository;
    private final PersonalizationRuleRepository ruleRepository;
    private final CroRecommendationRepository recommendationRepository;
    private final FormAnalyticsRepository formAnalyticsRepository;
    private final ExperimentService experimentService;
    private final SessionRecordingService sessionService;
    private final CroRecommendationService recommendationService;
    private final FormAnalyticsService formAnalyticsService;

    /**
     * Get CRO dashboard data.
     */
    @Transactional(readOnly = true)
    public CroDashboardResponse getDashboard(UUID organizationId, UUID websiteId) {
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        LocalDate thirtyDaysAgoDate = LocalDate.now().minusDays(30);

        // Get summary metrics
        CroDashboardResponse.CroSummaryMetrics summary = calculateSummaryMetrics(websiteId, thirtyDaysAgo, thirtyDaysAgoDate);

        // Get active experiments
        List<ExperimentResponse> activeExperiments = experimentService.getRunningExperiments(websiteId);

        // Get recent sessions (highlighted ones)
        List<SessionRecordingResponse> recentSessions = getHighlightedSessions(websiteId);

        // Get top recommendations
        List<CroRecommendationResponse> topRecommendations = recommendationService.getTopRecommendations(websiteId, 5);

        // Get form performance
        List<FormAnalyticsResponse> formPerformance = formAnalyticsService.getFormAnalytics(
                websiteId, thirtyDaysAgoDate, LocalDate.now());

        return CroDashboardResponse.builder()
                .summary(summary)
                .activeExperiments(activeExperiments)
                .recentSessions(recentSessions)
                .topRecommendations(topRecommendations)
                .formPerformance(formPerformance)
                .build();
    }

    /**
     * Get summary metrics for the dashboard.
     */
    private CroDashboardResponse.CroSummaryMetrics calculateSummaryMetrics(UUID websiteId, Instant since, LocalDate sinceDate) {
        // Experiment metrics
        long runningExperiments = experimentRepository.countByOrganizationIdAndStatus(
                websiteId, ExperimentStatus.RUNNING);

        // Session metrics
        Double avgDuration = sessionRepository.avgDurationSince(websiteId, since);
        long convertedSessions = sessionRepository.countConvertedSince(websiteId, since);
        long frustratedSessions = sessionRepository.countFrustratedSince(websiteId, 50, since);

        // Calculate conversion rate (need total sessions)
        long totalSessions = sessionRepository.findByWebsiteIdOrderByStartedAtDesc(websiteId, PageRequest.of(0, 1))
                .getTotalElements();
        double conversionRate = totalSessions > 0 ? (double) convertedSessions / totalSessions : 0;

        // Personalization rules
        long activeRules = ruleRepository.countByWebsiteIdAndIsEnabledTrue(websiteId);

        // Recommendations
        long pendingRecommendations = recommendationRepository.countByWebsiteIdAndStatus(
                websiteId, RecommendationStatus.PENDING);
        long highImpactRecs = recommendationRepository.countHighImpactPending(websiteId);

        // Form metrics
        Map<String, Object> formSummary = formAnalyticsService.getFormPerformanceSummary(websiteId, sinceDate, LocalDate.now());
        Double formConversionRate = formSummary.get("overallConversionRate") != null
                ? (Double) formSummary.get("overallConversionRate")
                : 0.0;

        return CroDashboardResponse.CroSummaryMetrics.builder()
                .runningExperiments(runningExperiments)
                .experimentVisitors(0L) // Would need to aggregate from experiment events
                .totalSessions(totalSessions)
                .avgSessionDuration(avgDuration != null ? avgDuration : 0.0)
                .sessionConversionRate(conversionRate)
                .frustratedSessions(frustratedSessions)
                .activePersonalizationRules(activeRules)
                .pendingRecommendations(pendingRecommendations)
                .highImpactRecommendations(highImpactRecs)
                .formConversionRate(formConversionRate)
                .build();
    }

    /**
     * Get highlighted sessions (starred, frustrated, or converted).
     */
    private List<SessionRecordingResponse> getHighlightedSessions(UUID websiteId) {
        // Get starred sessions first
        List<SessionRecordingResponse> starred = sessionService.getStarredRecordings(websiteId);

        if (starred.size() >= 5) {
            return starred.subList(0, 5);
        }

        // Add frustrated sessions
        Instant sevenDaysAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        List<SessionRecordingResponse> frustrated = sessionRepository.findByFilters(
                websiteId, null, null, 50, null, sevenDaysAgo, null, PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(this::mapSessionToResponse)
                .collect(Collectors.toList());

        List<SessionRecordingResponse> combined = new ArrayList<>(starred);
        for (SessionRecordingResponse session : frustrated) {
            if (combined.size() >= 5) break;
            if (combined.stream().noneMatch(s -> s.getId().equals(session.getId()))) {
                combined.add(session);
            }
        }

        return combined;
    }

    private SessionRecordingResponse mapSessionToResponse(com.growlyt.module.cro.entity.SessionRecording recording) {
        return SessionRecordingResponse.builder()
                .id(recording.getId())
                .websiteId(recording.getWebsiteId())
                .visitorId(recording.getVisitorId())
                .sessionId(recording.getSessionId())
                .startedAt(recording.getStartedAt())
                .endedAt(recording.getEndedAt())
                .durationSeconds(recording.getDurationSeconds())
                .pageCount(recording.getPageCount())
                .entryPage(recording.getEntryPage())
                .exitPage(recording.getExitPage())
                .deviceType(recording.getDeviceType())
                .browser(recording.getBrowser())
                .os(recording.getOs())
                .country(recording.getCountry())
                .city(recording.getCity())
                .converted(recording.getConverted())
                .conversionValue(recording.getConversionValue())
                .frustrationScore(recording.getFrustrationScore())
                .isStarred(recording.getIsStarred())
                .tags(recording.getTags())
                .metadata(recording.getMetadata())
                .eventCount(recording.getEvents() != null ? recording.getEvents().size() : 0)
                .build();
    }
}
