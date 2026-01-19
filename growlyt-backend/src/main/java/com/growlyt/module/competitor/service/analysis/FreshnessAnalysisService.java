package com.growlyt.module.competitor.service.analysis;

import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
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
 * Service for analyzing content publishing cadence and freshness.
 * Tracks publishing velocity, trends, and consistency.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FreshnessAnalysisService {

    private final CompetitorContentRepository contentRepository;
    private final ContentFreshnessAnalysisRepository freshnessRepository;
    private final TopicClusterRepository clusterRepository;

    private static final int DEFAULT_ANALYSIS_PERIOD_DAYS = 90;

    /**
     * Analyze content freshness for a competitor.
     *
     * @param competitor The competitor to analyze
     * @return Freshness analysis result
     */
    @Transactional
    public ContentFreshnessAnalysis analyze(Competitor competitor) {
        log.info("Starting freshness analysis for competitor: {}", competitor.getDomain());

        LocalDate today = LocalDate.now();
        LocalDate periodStart = today.minusDays(DEFAULT_ANALYSIS_PERIOD_DAYS);
        LocalDate periodEnd = today;

        // Get all content for this competitor
        List<CompetitorContent> allContent = contentRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitor.getId(), Pageable.unpaged())
                .getContent();

        // Get content with publish dates in analysis period
        Instant periodStartInstant = periodStart.atStartOfDay(ZoneOffset.UTC).toInstant();
        List<CompetitorContent> periodContent = allContent.stream()
                .filter(c -> c.getPublishedAt() != null)
                .filter(c -> c.getPublishedAt().isAfter(periodStartInstant))
                .collect(Collectors.toList());

        // Create or update analysis
        ContentFreshnessAnalysis analysis = freshnessRepository
                .findByCompetitorIdAndAnalysisDate(competitor.getId(), today)
                .orElseGet(() -> ContentFreshnessAnalysis.builder()
                        .competitor(competitor)
                        .analysisDate(today)
                        .build());

        analysis.setPeriodStart(periodStart);
        analysis.setPeriodEnd(periodEnd);
        analysis.setTotalContentCount(allContent.size());

        // Calculate publishing cadence
        List<Instant> publishDates = periodContent.stream()
                .map(CompetitorContent::getPublishedAt)
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());

        analysis.calculateCadence(publishDates);

        // Calculate velocity trend compared to previous period
        Optional<ContentFreshnessAnalysis> previousAnalysis = freshnessRepository
                .findFirstByCompetitorIdOrderByAnalysisDateDesc(competitor.getId());

        if (previousAnalysis.isPresent() &&
            !previousAnalysis.get().getAnalysisDate().equals(today)) {
            analysis.calculateVelocityTrend(previousAnalysis.get().getPostsPerWeek());
        }

        // Calculate cluster refresh rates
        calculateClusterRefreshRates(analysis, competitor, periodContent);

        analysis = freshnessRepository.save(analysis);

        log.info("Freshness analysis complete for {}: {}/week posts, {} trend",
                competitor.getDomain(), analysis.getPostsPerWeek(), analysis.getVelocityTrend());

        return analysis;
    }

    /**
     * Calculate refresh rates for each topic cluster.
     */
    private void calculateClusterRefreshRates(ContentFreshnessAnalysis analysis,
            Competitor competitor, List<CompetitorContent> periodContent) {

        List<TopicCluster> clusters = clusterRepository.findByCompetitorIdOrderByClusterIndex(competitor.getId());

        Set<UUID> periodContentIds = periodContent.stream()
                .map(CompetitorContent::getId)
                .collect(Collectors.toSet());

        for (TopicCluster cluster : clusters) {
            if (cluster.getContentIds() == null || cluster.getContentIds().isEmpty()) {
                continue;
            }

            // Count how many cluster content items were published in this period
            long refreshedCount = cluster.getContentIds().stream()
                    .filter(periodContentIds::contains)
                    .count();

            // Calculate refresh rate (posts per month in this cluster)
            double months = (double) DEFAULT_ANALYSIS_PERIOD_DAYS / 30.0;
            double refreshRate = refreshedCount / months;

            analysis.addClusterRefreshRate(
                    cluster.getId(),
                    cluster.getLabel(),
                    refreshRate
            );
        }
    }

    /**
     * Get freshness comparison across competitors.
     */
    public FreshnessComparisonResult compareCompetitors(List<Competitor> competitors) {
        FreshnessComparisonResult result = new FreshnessComparisonResult();
        LocalDate today = LocalDate.now();

        for (Competitor competitor : competitors) {
            Optional<ContentFreshnessAnalysis> analysis = freshnessRepository
                    .findFirstByCompetitorIdOrderByAnalysisDateDesc(competitor.getId());

            if (analysis.isPresent()) {
                ContentFreshnessAnalysis fa = analysis.get();
                result.addCompetitor(
                        competitor.getId(),
                        competitor.getName(),
                        fa.getPostsPerWeek(),
                        fa.getPostsPerMonth(),
                        fa.getVelocityTrend(),
                        fa.getConsistencyScore()
                );
            }
        }

        result.calculateAverages();
        return result;
    }

    /**
     * Get publishing velocity history for a competitor.
     */
    public List<VelocityDataPoint> getVelocityHistory(UUID competitorId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        List<ContentFreshnessAnalysis> analyses = freshnessRepository
                .findByCompetitorIdAndDateRange(competitorId, startDate, endDate);

        return analyses.stream()
                .map(a -> new VelocityDataPoint(
                        a.getAnalysisDate(),
                        a.getPostsPerWeek(),
                        a.getVelocityTrend()
                ))
                .sorted(Comparator.comparing(VelocityDataPoint::date))
                .collect(Collectors.toList());
    }

    /**
     * Detect publishing patterns.
     */
    public PublishingPatterns detectPatterns(UUID competitorId) {
        Optional<ContentFreshnessAnalysis> latestAnalysis = freshnessRepository
                .findFirstByCompetitorIdOrderByAnalysisDateDesc(competitorId);

        if (latestAnalysis.isEmpty()) {
            return PublishingPatterns.empty();
        }

        ContentFreshnessAnalysis analysis = latestAnalysis.get();
        PublishingPatterns patterns = new PublishingPatterns();

        patterns.preferredDay = analysis.getPreferredPublishDay();
        patterns.consistencyScore = analysis.getConsistencyScore();
        patterns.longestGap = analysis.getLongestGapDays();
        patterns.averagePostsPerWeek = analysis.getPostsPerWeek();
        patterns.trend = analysis.getVelocityTrend();

        // Analyze day distribution
        Map<String, Integer> dayDist = analysis.getPublishDayDistribution();
        if (dayDist != null && !dayDist.isEmpty()) {
            int weekdayTotal = 0;
            int weekendTotal = 0;

            for (Map.Entry<String, Integer> entry : dayDist.entrySet()) {
                if ("Saturday".equals(entry.getKey()) || "Sunday".equals(entry.getKey())) {
                    weekendTotal += entry.getValue();
                } else {
                    weekdayTotal += entry.getValue();
                }
            }

            patterns.weekdayPercentage = (weekdayTotal + weekendTotal) > 0 ?
                    (weekdayTotal * 100.0) / (weekdayTotal + weekendTotal) : 0;
        }

        return patterns;
    }

    /**
     * Freshness comparison result across competitors.
     */
    public static class FreshnessComparisonResult {
        public List<CompetitorFreshness> competitors = new ArrayList<>();
        public BigDecimal avgPostsPerWeek;
        public BigDecimal avgPostsPerMonth;
        public int avgConsistencyScore;

        public void addCompetitor(UUID id, String name, BigDecimal postsPerWeek,
                BigDecimal postsPerMonth, String trend, Integer consistency) {
            competitors.add(new CompetitorFreshness(
                    id, name, postsPerWeek, postsPerMonth, trend, consistency
            ));
        }

        public void calculateAverages() {
            if (competitors.isEmpty()) return;

            double totalWeek = 0, totalMonth = 0;
            int totalConsistency = 0;

            for (CompetitorFreshness c : competitors) {
                totalWeek += c.postsPerWeek != null ? c.postsPerWeek.doubleValue() : 0;
                totalMonth += c.postsPerMonth != null ? c.postsPerMonth.doubleValue() : 0;
                totalConsistency += c.consistencyScore != null ? c.consistencyScore : 0;
            }

            avgPostsPerWeek = BigDecimal.valueOf(totalWeek / competitors.size());
            avgPostsPerMonth = BigDecimal.valueOf(totalMonth / competitors.size());
            avgConsistencyScore = totalConsistency / competitors.size();
        }
    }

    public record CompetitorFreshness(
            UUID id,
            String name,
            BigDecimal postsPerWeek,
            BigDecimal postsPerMonth,
            String trend,
            Integer consistencyScore
    ) {}

    public record VelocityDataPoint(
            LocalDate date,
            BigDecimal postsPerWeek,
            String trend
    ) {}

    public static class PublishingPatterns {
        public String preferredDay;
        public Integer consistencyScore;
        public Integer longestGap;
        public BigDecimal averagePostsPerWeek;
        public String trend;
        public double weekdayPercentage;

        public static PublishingPatterns empty() {
            return new PublishingPatterns();
        }
    }
}
