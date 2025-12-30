package com.growlyt.module.reporting.service;

import com.growlyt.module.reporting.dto.*;
import com.growlyt.module.reporting.entity.*;
import com.growlyt.module.reporting.mapper.AiInsightMapper;
import com.growlyt.module.reporting.mapper.AnalyticsSnapshotMapper;
import com.growlyt.module.reporting.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for aggregating and providing unified analytics data.
 * Implements 5-minute caching for dashboard queries to ensure < 2s load time.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsAggregationService {

    private final AnalyticsSnapshotRepository snapshotRepository;
    private final KeywordRankingsHistoryRepository keywordHistoryRepository;
    private final ContentMetricsRepository contentMetricsRepository;
    private final GoalRepository goalRepository;
    private final AiInsightRepository aiInsightRepository;
    private final DashboardCacheRepository cacheRepository;
    private final AnalyticsSnapshotMapper snapshotMapper;
    private final AiInsightMapper insightMapper;

    private static final int CACHE_DURATION_MINUTES = 5;

    /**
     * Get unified dashboard data with caching.
     */
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        String cacheKey = buildCacheKey("dashboard", startDate, endDate);

        // Check cache first
        Optional<DashboardCache> cached = cacheRepository.findValidCache(
                organizationId, cacheKey, Instant.now());

        if (cached.isPresent() && !cached.get().isExpired()) {
            return buildDashboardFromCache(cached.get());
        }

        // Build fresh dashboard data
        DashboardResponse dashboard = buildDashboard(organizationId, startDate, endDate);

        // Save to cache
        saveToCache(organizationId, cacheKey, dashboard, startDate, endDate);

        return dashboard;
    }

    /**
     * Get traffic analytics for detailed traffic view.
     */
    @Transactional(readOnly = true)
    public TrafficAnalyticsResponse getTrafficAnalytics(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<AnalyticsSnapshot> snapshots = snapshotRepository.findByDateRange(
                organizationId, startDate, endDate);

        if (snapshots.isEmpty()) {
            return TrafficAnalyticsResponse.builder().build();
        }

        // Calculate totals
        long totalVisitors = snapshots.stream()
                .mapToLong(s -> s.getTotalVisitors() != null ? s.getTotalVisitors() : 0)
                .sum();
        long uniqueVisitors = snapshots.stream()
                .mapToLong(s -> s.getUniqueVisitors() != null ? s.getUniqueVisitors() : 0)
                .sum();
        long pageViews = snapshots.stream()
                .mapToLong(s -> s.getPageViews() != null ? s.getPageViews() : 0)
                .sum();

        // Calculate average session duration
        int avgDuration = (int) snapshots.stream()
                .filter(s -> s.getAvgSessionDuration() != null)
                .mapToInt(AnalyticsSnapshot::getAvgSessionDuration)
                .average()
                .orElse(0);

        // Calculate average bounce rate
        BigDecimal avgBounceRate = snapshots.stream()
                .filter(s -> s.getBounceRate() != null)
                .map(AnalyticsSnapshot::getBounceRate)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, snapshots.stream()
                        .filter(s -> s.getBounceRate() != null).count())), 4, RoundingMode.HALF_UP);

        // Build traffic by source
        List<TrafficAnalyticsResponse.SourceBreakdown> bySource = buildSourceBreakdown(snapshots, totalVisitors);

        // Build timeline
        List<TrafficAnalyticsResponse.TrafficTimePoint> timeline = snapshots.stream()
                .map(s -> TrafficAnalyticsResponse.TrafficTimePoint.builder()
                        .date(s.getSnapshotDate())
                        .visitors((long) (s.getTotalVisitors() != null ? s.getTotalVisitors() : 0))
                        .pageViews((long) (s.getPageViews() != null ? s.getPageViews() : 0))
                        .bounceRate(s.getBounceRate())
                        .build())
                .collect(Collectors.toList());

        // Calculate changes from previous period
        LocalDate prevStartDate = startDate.minusDays(ChronoUnit.DAYS.between(startDate, endDate) + 1);
        LocalDate prevEndDate = startDate.minusDays(1);
        List<AnalyticsSnapshot> prevSnapshots = snapshotRepository.findByDateRange(
                organizationId, prevStartDate, prevEndDate);

        long prevVisitors = prevSnapshots.stream()
                .mapToLong(s -> s.getTotalVisitors() != null ? s.getTotalVisitors() : 0)
                .sum();

        BigDecimal visitorChange = BigDecimal.valueOf(totalVisitors - prevVisitors);
        BigDecimal visitorChangePercent = prevVisitors > 0
                ? visitorChange.divide(BigDecimal.valueOf(prevVisitors), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        return TrafficAnalyticsResponse.builder()
                .totalVisitors(totalVisitors)
                .uniqueVisitors(uniqueVisitors)
                .pageViews(pageViews)
                .avgSessionDuration(avgDuration)
                .bounceRate(avgBounceRate)
                .pagesPerSession(uniqueVisitors > 0
                        ? BigDecimal.valueOf(pageViews).divide(BigDecimal.valueOf(uniqueVisitors), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO)
                .visitorChange(visitorChange)
                .visitorChangePercent(visitorChangePercent)
                .bySource(bySource)
                .timeline(timeline)
                .build();
    }

    /**
     * Get analytics snapshots for a date range.
     */
    @Transactional(readOnly = true)
    public List<AnalyticsSnapshotResponse> getSnapshots(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<AnalyticsSnapshot> snapshots = snapshotRepository.findByDateRange(
                organizationId, startDate, endDate);
        return snapshotMapper.toResponseList(snapshots);
    }

    /**
     * Get AI-generated insights.
     */
    @Transactional(readOnly = true)
    public List<AiInsightResponse> getInsights(UUID organizationId, int limit) {
        List<AiInsight> insights = aiInsightRepository.findActiveInsights(
                organizationId, Instant.now(), PageRequest.of(0, limit));
        return insightMapper.toResponseList(insights);
    }

    /**
     * Dismiss an insight.
     */
    @Transactional
    public void dismissInsight(UUID insightId, UUID userId) {
        aiInsightRepository.dismissInsight(insightId, userId, Instant.now());
    }

    /**
     * Invalidate dashboard cache for an organization.
     */
    @Transactional
    public void invalidateCache(UUID organizationId) {
        cacheRepository.invalidateByOrganization(organizationId);
        log.info("Invalidated dashboard cache for organization: {}", organizationId);
    }

    /**
     * Scheduled job to aggregate daily analytics at 2 AM UTC.
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void aggregateDailyAnalytics() {
        log.info("Starting daily analytics aggregation job");
        LocalDate yesterday = LocalDate.now().minusDays(1);

        // In a real implementation, this would:
        // 1. Fetch data from GA4, GSC, and internal databases
        // 2. Calculate aggregates
        // 3. Generate AI insights based on trends
        // For now, we'll log the job execution

        log.info("Daily analytics aggregation completed for date: {}", yesterday);
    }

    /**
     * Generate AI insights based on current data.
     */
    @Transactional
    public void generateInsights(UUID organizationId) {
        log.info("Generating AI insights for organization: {}", organizationId);

        // Get recent snapshots
        List<AnalyticsSnapshot> recentSnapshots = snapshotRepository.findRecentSnapshots(
                organizationId, PageRequest.of(0, 30));

        if (recentSnapshots.isEmpty()) {
            log.debug("No data available for insights generation");
            return;
        }

        // Calculate trends
        AnalyticsSnapshot latest = recentSnapshots.get(0);
        AnalyticsSnapshot oldest = recentSnapshots.get(recentSnapshots.size() - 1);

        // Traffic trend insight
        if (latest.getTotalVisitors() != null && oldest.getTotalVisitors() != null) {
            int trafficChange = latest.getTotalVisitors() - oldest.getTotalVisitors();
            BigDecimal changePercent = oldest.getTotalVisitors() > 0
                    ? BigDecimal.valueOf(trafficChange)
                            .divide(BigDecimal.valueOf(oldest.getTotalVisitors()), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            InsightType type = changePercent.compareTo(BigDecimal.valueOf(10)) > 0 ? InsightType.POSITIVE
                    : changePercent.compareTo(BigDecimal.valueOf(-10)) < 0 ? InsightType.WARNING
                    : InsightType.OPPORTUNITY;

            AiInsight trafficInsight = AiInsight.builder()
                    .organizationId(organizationId)
                    .insightType(type)
                    .insightCategory(InsightCategory.TRAFFIC)
                    .title(trafficChange >= 0 ? "Traffic Growing" : "Traffic Declining")
                    .description(String.format("Your website traffic has %s by %s%% over the past 30 days.",
                            trafficChange >= 0 ? "increased" : "decreased",
                            changePercent.abs().setScale(1, RoundingMode.HALF_UP)))
                    .priority(type == InsightType.POSITIVE ? 60 : type == InsightType.WARNING ? 80 : 50)
                    .expiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                    .dataSnapshot(Map.of(
                            "currentVisitors", latest.getTotalVisitors(),
                            "previousVisitors", oldest.getTotalVisitors(),
                            "changePercent", changePercent
                    ))
                    .build();

            aiInsightRepository.save(trafficInsight);
        }

        // Goal-based insights
        List<Goal> atRiskGoals = goalRepository.findAtRiskGoals(organizationId);
        for (Goal goal : atRiskGoals) {
            AiInsight goalInsight = AiInsight.builder()
                    .organizationId(organizationId)
                    .insightType(InsightType.WARNING)
                    .insightCategory(InsightCategory.GOALS)
                    .title("Goal at Risk: " + goal.getName())
                    .description(String.format("Your goal '%s' is at risk of not being achieved by %s. Current progress: %s%%",
                            goal.getName(),
                            goal.getEndDate(),
                            goal.getProgressPercentage().setScale(0, RoundingMode.HALF_UP)))
                    .actionText("View Goal")
                    .actionUrl("/analytics/goals/" + goal.getId())
                    .relatedEntityType("goal")
                    .relatedEntityId(goal.getId())
                    .priority(85)
                    .expiresAt(Instant.now().plus(3, ChronoUnit.DAYS))
                    .build();

            aiInsightRepository.save(goalInsight);
        }

        log.info("Generated insights for organization: {}", organizationId);
    }

    private DashboardResponse buildDashboard(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        // Get snapshots for the period
        List<AnalyticsSnapshot> snapshots = snapshotRepository.findByDateRange(
                organizationId, startDate, endDate);

        // Get previous period for comparison
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        LocalDate prevStartDate = startDate.minusDays(daysBetween);
        LocalDate prevEndDate = startDate.minusDays(1);
        List<AnalyticsSnapshot> prevSnapshots = snapshotRepository.findByDateRange(
                organizationId, prevStartDate, prevEndDate);

        // Calculate current period totals
        long totalVisitors = snapshots.stream()
                .mapToLong(s -> s.getTotalVisitors() != null ? s.getTotalVisitors() : 0)
                .sum();
        long prevVisitors = prevSnapshots.stream()
                .mapToLong(s -> s.getTotalVisitors() != null ? s.getTotalVisitors() : 0)
                .sum();

        // Calculate health score (latest)
        Integer healthScore = snapshots.isEmpty() ? null : snapshots.get(0).getOverallHealthScore();
        Integer prevHealthScore = prevSnapshots.isEmpty() ? null : prevSnapshots.get(0).getOverallHealthScore();
        Integer healthScoreChange = (healthScore != null && prevHealthScore != null)
                ? healthScore - prevHealthScore : null;

        // Build traffic summary
        DashboardResponse.TrafficSummary trafficSummary = buildTrafficSummary(snapshots, prevSnapshots);

        // Build SEO summary
        DashboardResponse.SeoSummary seoSummary = buildSeoSummary(snapshots, prevSnapshots);

        // Build content summary
        DashboardResponse.ContentSummary contentSummary = buildContentSummary(
                organizationId, startDate, endDate, snapshots);

        // Build lead summary
        DashboardResponse.LeadSummary leadSummary = buildLeadSummary(snapshots, prevSnapshots);

        // Build goal summary
        DashboardResponse.GoalSummary goalSummary = buildGoalSummary(organizationId);

        // Build traffic by source
        List<DashboardResponse.TrafficSourceData> trafficBySource = buildTrafficBySource(snapshots);

        // Get top content
        List<DashboardResponse.TopContentItem> topContent = getTopContent(organizationId, startDate, endDate);

        // Get AI insights
        List<AiInsight> insights = aiInsightRepository.findActiveInsights(
                organizationId, Instant.now(), PageRequest.of(0, 5));
        List<DashboardResponse.InsightItem> insightItems = insights.stream()
                .map(i -> DashboardResponse.InsightItem.builder()
                        .id(i.getId())
                        .type(i.getInsightType().name())
                        .category(i.getInsightCategory().name())
                        .title(i.getTitle())
                        .description(i.getDescription())
                        .actionText(i.getActionText())
                        .actionUrl(i.getActionUrl())
                        .priority(i.getPriority())
                        .build())
                .collect(Collectors.toList());

        // Build time series data
        List<DashboardResponse.TimeSeriesPoint> timeSeriesData = snapshots.stream()
                .map(s -> DashboardResponse.TimeSeriesPoint.builder()
                        .date(s.getSnapshotDate())
                        .visitors((long) (s.getTotalVisitors() != null ? s.getTotalVisitors() : 0))
                        .pageViews((long) (s.getPageViews() != null ? s.getPageViews() : 0))
                        .leads((long) (s.getLeadsCaptured() != null ? s.getLeadsCaptured() : 0))
                        .healthScore(s.getOverallHealthScore())
                        .build())
                .collect(Collectors.toList());

        String trend = healthScoreChange == null ? "stable"
                : healthScoreChange > 0 ? "up"
                : healthScoreChange < 0 ? "down" : "stable";

        return DashboardResponse.builder()
                .healthScore(healthScore)
                .healthScoreChange(healthScoreChange)
                .healthScoreTrend(trend)
                .trafficSummary(trafficSummary)
                .seoSummary(seoSummary)
                .contentSummary(contentSummary)
                .leadSummary(leadSummary)
                .goalSummary(goalSummary)
                .trafficBySource(trafficBySource)
                .topContent(topContent)
                .insights(insightItems)
                .timeSeriesData(timeSeriesData)
                .periodStart(startDate)
                .periodEnd(endDate)
                .cacheInfo(DashboardResponse.CacheInfo.builder()
                        .fromCache(false)
                        .cachedAt(Instant.now())
                        .expiresAt(Instant.now().plus(CACHE_DURATION_MINUTES, ChronoUnit.MINUTES))
                        .build())
                .build();
    }

    private DashboardResponse.TrafficSummary buildTrafficSummary(
            List<AnalyticsSnapshot> snapshots, List<AnalyticsSnapshot> prevSnapshots) {
        long totalVisitors = snapshots.stream()
                .mapToLong(s -> s.getTotalVisitors() != null ? s.getTotalVisitors() : 0)
                .sum();
        long uniqueVisitors = snapshots.stream()
                .mapToLong(s -> s.getUniqueVisitors() != null ? s.getUniqueVisitors() : 0)
                .sum();
        long pageViews = snapshots.stream()
                .mapToLong(s -> s.getPageViews() != null ? s.getPageViews() : 0)
                .sum();

        long prevVisitors = prevSnapshots.stream()
                .mapToLong(s -> s.getTotalVisitors() != null ? s.getTotalVisitors() : 0)
                .sum();

        BigDecimal visitorChange = prevVisitors > 0
                ? BigDecimal.valueOf(totalVisitors - prevVisitors)
                        .divide(BigDecimal.valueOf(prevVisitors), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        BigDecimal avgBounceRate = snapshots.stream()
                .filter(s -> s.getBounceRate() != null)
                .map(AnalyticsSnapshot::getBounceRate)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, snapshots.stream()
                        .filter(s -> s.getBounceRate() != null).count())), 4, RoundingMode.HALF_UP);

        int avgDuration = (int) snapshots.stream()
                .filter(s -> s.getAvgSessionDuration() != null)
                .mapToInt(AnalyticsSnapshot::getAvgSessionDuration)
                .average()
                .orElse(0);

        return DashboardResponse.TrafficSummary.builder()
                .totalVisitors(totalVisitors)
                .uniqueVisitors(uniqueVisitors)
                .pageViews(pageViews)
                .bounceRate(avgBounceRate)
                .avgSessionDuration(avgDuration)
                .visitorChange(visitorChange)
                .visitorTrend(visitorChange.compareTo(BigDecimal.ZERO) > 0 ? "up"
                        : visitorChange.compareTo(BigDecimal.ZERO) < 0 ? "down" : "stable")
                .build();
    }

    private DashboardResponse.SeoSummary buildSeoSummary(
            List<AnalyticsSnapshot> snapshots, List<AnalyticsSnapshot> prevSnapshots) {
        if (snapshots.isEmpty()) {
            return DashboardResponse.SeoSummary.builder().build();
        }

        AnalyticsSnapshot latest = snapshots.get(0);
        AnalyticsSnapshot prevLatest = prevSnapshots.isEmpty() ? null : prevSnapshots.get(0);

        BigDecimal avgPosition = snapshots.stream()
                .filter(s -> s.getAvgPosition() != null)
                .map(AnalyticsSnapshot::getAvgPosition)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, snapshots.stream()
                        .filter(s -> s.getAvgPosition() != null).count())), 2, RoundingMode.HALF_UP);

        BigDecimal prevAvgPosition = prevSnapshots.stream()
                .filter(s -> s.getAvgPosition() != null)
                .map(AnalyticsSnapshot::getAvgPosition)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, prevSnapshots.stream()
                        .filter(s -> s.getAvgPosition() != null).count())), 2, RoundingMode.HALF_UP);

        BigDecimal positionChange = prevAvgPosition.compareTo(BigDecimal.ZERO) != 0
                ? prevAvgPosition.subtract(avgPosition) // Lower position is better
                : BigDecimal.ZERO;

        long impressions = snapshots.stream()
                .mapToLong(s -> s.getImpressions() != null ? s.getImpressions() : 0)
                .sum();
        long clicks = snapshots.stream()
                .mapToLong(s -> s.getClicks() != null ? s.getClicks() : 0)
                .sum();

        BigDecimal ctr = impressions > 0
                ? BigDecimal.valueOf(clicks).divide(BigDecimal.valueOf(impressions), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return DashboardResponse.SeoSummary.builder()
                .healthScore(latest.getSeoHealthScore())
                .totalKeywords(latest.getTotalKeywords())
                .top3Keywords(latest.getTop3Keywords())
                .top10Keywords(latest.getTop10Keywords())
                .avgPosition(avgPosition)
                .impressions(impressions)
                .clicks(clicks)
                .ctr(ctr)
                .positionChange(positionChange)
                .positionTrend(positionChange.compareTo(BigDecimal.ZERO) > 0 ? "up"
                        : positionChange.compareTo(BigDecimal.ZERO) < 0 ? "down" : "stable")
                .build();
    }

    private DashboardResponse.ContentSummary buildContentSummary(
            UUID organizationId, LocalDate startDate, LocalDate endDate,
            List<AnalyticsSnapshot> snapshots) {
        if (snapshots.isEmpty()) {
            return DashboardResponse.ContentSummary.builder().build();
        }

        AnalyticsSnapshot latest = snapshots.get(0);

        int published = snapshots.stream()
                .mapToInt(s -> s.getArticlesPublished() != null ? s.getArticlesPublished() : 0)
                .sum();

        BigDecimal totalRevenue = contentMetricsRepository.sumRevenueByDateRange(
                organizationId, startDate, endDate);

        long leadsFromContent = contentMetricsRepository.sumLeadsGeneratedByDateRange(
                organizationId, startDate, endDate);

        return DashboardResponse.ContentSummary.builder()
                .totalArticles(latest.getTotalArticles())
                .publishedThisPeriod(published)
                .avgContentScore(latest.getAvgContentScore())
                .totalViews(contentMetricsRepository.sumPageViewsByDateRange(
                        organizationId, startDate, endDate))
                .leadsFromContent((int) leadsFromContent)
                .revenueFromContent(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .build();
    }

    private DashboardResponse.LeadSummary buildLeadSummary(
            List<AnalyticsSnapshot> snapshots, List<AnalyticsSnapshot> prevSnapshots) {
        if (snapshots.isEmpty()) {
            return DashboardResponse.LeadSummary.builder().build();
        }

        AnalyticsSnapshot latest = snapshots.get(0);

        long newLeads = snapshots.stream()
                .mapToLong(s -> s.getLeadsCaptured() != null ? s.getLeadsCaptured() : 0)
                .sum();

        long prevLeads = prevSnapshots.stream()
                .mapToLong(s -> s.getLeadsCaptured() != null ? s.getLeadsCaptured() : 0)
                .sum();

        BigDecimal conversionRate = latest.getLeadConversionRate() != null
                ? latest.getLeadConversionRate() : BigDecimal.ZERO;

        AnalyticsSnapshot prevLatest = prevSnapshots.isEmpty() ? null : prevSnapshots.get(0);
        BigDecimal prevConversionRate = prevLatest != null && prevLatest.getLeadConversionRate() != null
                ? prevLatest.getLeadConversionRate() : BigDecimal.ZERO;

        return DashboardResponse.LeadSummary.builder()
                .totalLeads((long) (latest.getTotalLeads() != null ? latest.getTotalLeads() : 0))
                .newLeadsThisPeriod(newLeads)
                .conversionRate(conversionRate)
                .conversionRateChange(conversionRate.subtract(prevConversionRate))
                .build();
    }

    private DashboardResponse.GoalSummary buildGoalSummary(UUID organizationId) {
        long activeGoals = goalRepository.countActiveGoals(organizationId);
        long onTrackGoals = goalRepository.countOnTrackGoals(organizationId);
        long achievedGoals = goalRepository.countAchievedGoals(organizationId);
        long atRiskGoals = activeGoals - onTrackGoals;

        List<Goal> goals = goalRepository.findActiveGoals(organizationId);
        BigDecimal overallProgress = goals.isEmpty() ? BigDecimal.ZERO
                : goals.stream()
                        .map(Goal::getProgressPercentage)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(goals.size()), 2, RoundingMode.HALF_UP);

        return DashboardResponse.GoalSummary.builder()
                .activeGoals((int) activeGoals)
                .onTrackGoals((int) onTrackGoals)
                .atRiskGoals((int) atRiskGoals)
                .achievedGoals((int) achievedGoals)
                .overallProgress(overallProgress)
                .build();
    }

    private List<DashboardResponse.TrafficSourceData> buildTrafficBySource(List<AnalyticsSnapshot> snapshots) {
        if (snapshots.isEmpty()) {
            return List.of();
        }

        long organic = snapshots.stream()
                .mapToLong(s -> s.getOrganicVisitors() != null ? s.getOrganicVisitors() : 0)
                .sum();
        long direct = snapshots.stream()
                .mapToLong(s -> s.getDirectVisitors() != null ? s.getDirectVisitors() : 0)
                .sum();
        long referral = snapshots.stream()
                .mapToLong(s -> s.getReferralVisitors() != null ? s.getReferralVisitors() : 0)
                .sum();
        long social = snapshots.stream()
                .mapToLong(s -> s.getSocialVisitors() != null ? s.getSocialVisitors() : 0)
                .sum();
        long paid = snapshots.stream()
                .mapToLong(s -> s.getPaidVisitors() != null ? s.getPaidVisitors() : 0)
                .sum();

        long total = organic + direct + referral + social + paid;
        if (total == 0) total = 1; // Avoid division by zero

        final long finalTotal = total;

        return List.of(
                DashboardResponse.TrafficSourceData.builder()
                        .source("Organic")
                        .visitors(organic)
                        .percentage(BigDecimal.valueOf(organic * 100.0 / finalTotal).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                DashboardResponse.TrafficSourceData.builder()
                        .source("Direct")
                        .visitors(direct)
                        .percentage(BigDecimal.valueOf(direct * 100.0 / finalTotal).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                DashboardResponse.TrafficSourceData.builder()
                        .source("Referral")
                        .visitors(referral)
                        .percentage(BigDecimal.valueOf(referral * 100.0 / finalTotal).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                DashboardResponse.TrafficSourceData.builder()
                        .source("Social")
                        .visitors(social)
                        .percentage(BigDecimal.valueOf(social * 100.0 / finalTotal).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                DashboardResponse.TrafficSourceData.builder()
                        .source("Paid")
                        .visitors(paid)
                        .percentage(BigDecimal.valueOf(paid * 100.0 / finalTotal).setScale(1, RoundingMode.HALF_UP))
                        .build()
        );
    }

    private List<DashboardResponse.TopContentItem> getTopContent(
            UUID organizationId, LocalDate startDate, LocalDate endDate) {
        // In production, this would join with articles table to get titles/URLs
        // For now, return empty list as placeholder
        return List.of();
    }

    private List<TrafficAnalyticsResponse.SourceBreakdown> buildSourceBreakdown(
            List<AnalyticsSnapshot> snapshots, long totalVisitors) {
        if (snapshots.isEmpty() || totalVisitors == 0) {
            return List.of();
        }

        long organic = snapshots.stream()
                .mapToLong(s -> s.getOrganicVisitors() != null ? s.getOrganicVisitors() : 0)
                .sum();
        long direct = snapshots.stream()
                .mapToLong(s -> s.getDirectVisitors() != null ? s.getDirectVisitors() : 0)
                .sum();
        long referral = snapshots.stream()
                .mapToLong(s -> s.getReferralVisitors() != null ? s.getReferralVisitors() : 0)
                .sum();
        long social = snapshots.stream()
                .mapToLong(s -> s.getSocialVisitors() != null ? s.getSocialVisitors() : 0)
                .sum();
        long paid = snapshots.stream()
                .mapToLong(s -> s.getPaidVisitors() != null ? s.getPaidVisitors() : 0)
                .sum();

        return List.of(
                TrafficAnalyticsResponse.SourceBreakdown.builder()
                        .source("Organic")
                        .visitors(organic)
                        .percentage(BigDecimal.valueOf(organic * 100.0 / totalVisitors).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                TrafficAnalyticsResponse.SourceBreakdown.builder()
                        .source("Direct")
                        .visitors(direct)
                        .percentage(BigDecimal.valueOf(direct * 100.0 / totalVisitors).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                TrafficAnalyticsResponse.SourceBreakdown.builder()
                        .source("Referral")
                        .visitors(referral)
                        .percentage(BigDecimal.valueOf(referral * 100.0 / totalVisitors).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                TrafficAnalyticsResponse.SourceBreakdown.builder()
                        .source("Social")
                        .visitors(social)
                        .percentage(BigDecimal.valueOf(social * 100.0 / totalVisitors).setScale(1, RoundingMode.HALF_UP))
                        .build(),
                TrafficAnalyticsResponse.SourceBreakdown.builder()
                        .source("Paid")
                        .visitors(paid)
                        .percentage(BigDecimal.valueOf(paid * 100.0 / totalVisitors).setScale(1, RoundingMode.HALF_UP))
                        .build()
        );
    }

    private String buildCacheKey(String prefix, LocalDate startDate, LocalDate endDate) {
        return String.format("%s_%s_%s", prefix, startDate, endDate);
    }

    private void saveToCache(UUID organizationId, String cacheKey, DashboardResponse dashboard,
                            LocalDate startDate, LocalDate endDate) {
        try {
            // Convert dashboard to map for JSON storage
            Map<String, Object> cacheData = new HashMap<>();
            cacheData.put("healthScore", dashboard.getHealthScore());
            cacheData.put("healthScoreChange", dashboard.getHealthScoreChange());
            cacheData.put("healthScoreTrend", dashboard.getHealthScoreTrend());
            // Add more fields as needed

            DashboardCache cache = DashboardCache.builder()
                    .organizationId(organizationId)
                    .cacheKey(cacheKey)
                    .cacheData(cacheData)
                    .periodStart(startDate)
                    .periodEnd(endDate)
                    .expiresAt(Instant.now().plus(CACHE_DURATION_MINUTES, ChronoUnit.MINUTES))
                    .build();

            // Try to find existing and update, or create new
            Optional<DashboardCache> existing = cacheRepository.findByOrganizationIdAndCacheKey(
                    organizationId, cacheKey);
            if (existing.isPresent()) {
                DashboardCache toUpdate = existing.get();
                toUpdate.setCacheData(cacheData);
                toUpdate.setExpiresAt(Instant.now().plus(CACHE_DURATION_MINUTES, ChronoUnit.MINUTES));
                cacheRepository.save(toUpdate);
            } else {
                cacheRepository.save(cache);
            }
        } catch (Exception e) {
            log.warn("Failed to save dashboard cache: {}", e.getMessage());
        }
    }

    private DashboardResponse buildDashboardFromCache(DashboardCache cache) {
        // Rebuild dashboard from cached data
        Map<String, Object> data = cache.getCacheData();

        return DashboardResponse.builder()
                .healthScore(data.get("healthScore") != null ? (Integer) data.get("healthScore") : null)
                .healthScoreChange(data.get("healthScoreChange") != null ? (Integer) data.get("healthScoreChange") : null)
                .healthScoreTrend((String) data.get("healthScoreTrend"))
                .periodStart(cache.getPeriodStart())
                .periodEnd(cache.getPeriodEnd())
                .cacheInfo(DashboardResponse.CacheInfo.builder()
                        .fromCache(true)
                        .cachedAt(cache.getCreatedAt())
                        .expiresAt(cache.getExpiresAt())
                        .build())
                .build();
    }
}
