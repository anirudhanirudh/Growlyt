package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for market position analysis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketPositionService {

    private final MarketPositionSummaryRepository summaryRepository;
    private final CompetitorRepository competitorRepository;
    private final CompetitorMetricsRepository metricsRepository;
    private final CompetitorComparisonSnapshotRepository comparisonRepository;
    private final OrganizationRepository organizationRepository;

    /**
     * Get current market position.
     */
    @Transactional(readOnly = true)
    public MarketPositionResponse getCurrentMarketPosition(UUID organizationId) {
        return summaryRepository.findFirstByOrganizationIdOrderBySummaryDateDesc(organizationId)
                .map(MarketPositionResponse::fromEntity)
                .orElse(null);
    }

    /**
     * Get market position history.
     */
    @Transactional(readOnly = true)
    public List<MarketPositionResponse> getMarketPositionHistory(
            UUID organizationId, LocalDate startDate, LocalDate endDate) {

        List<MarketPositionSummary> summaries = summaryRepository.findByDateRange(
                organizationId, startDate, endDate);

        return summaries.stream()
                .map(MarketPositionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get competitor comparison.
     */
    @Transactional(readOnly = true)
    public CompetitorComparisonResponse getCompetitorComparison(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        return comparisonRepository
                .findFirstByOrganizationIdAndCompetitorIdOrderBySnapshotDateDesc(organizationId, competitorId)
                .map(snapshot -> CompetitorComparisonResponse.fromEntity(snapshot, competitor.getName()))
                .orElse(null);
    }

    /**
     * Get comparison history for a competitor.
     */
    @Transactional(readOnly = true)
    public List<CompetitorComparisonResponse> getComparisonHistory(
            UUID organizationId, UUID competitorId, LocalDate startDate, LocalDate endDate) {

        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        List<CompetitorComparisonSnapshot> snapshots = comparisonRepository.findByDateRange(
                organizationId, competitorId, startDate, endDate);

        return snapshots.stream()
                .map(s -> CompetitorComparisonResponse.fromEntity(s, competitor.getName()))
                .collect(Collectors.toList());
    }

    /**
     * Compare multiple competitors.
     */
    @Transactional(readOnly = true)
    public List<CompetitorComparisonResponse> compareCompetitors(UUID organizationId, List<UUID> competitorIds) {
        List<CompetitorComparisonResponse> comparisons = new ArrayList<>();

        for (UUID competitorId : competitorIds) {
            CompetitorComparisonResponse comparison = getCompetitorComparison(organizationId, competitorId);
            if (comparison != null) {
                comparisons.add(comparison);
            }
        }

        return comparisons;
    }

    /**
     * Calculate and store market position (called by analysis jobs).
     */
    @Transactional
    public void calculateMarketPosition(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        List<Competitor> competitors = competitorRepository.findActiveByOrganizationId(organizationId);
        LocalDate today = LocalDate.now();

        // Check if already calculated today
        if (summaryRepository.findByOrganizationIdAndSummaryDate(organizationId, today).isPresent()) {
            log.debug("Market position already calculated for today: {}", organizationId);
            return;
        }

        // Gather competitor metrics
        List<CompetitorData> competitorDataList = new ArrayList<>();
        long totalMarketTraffic = 0;
        int totalMarketKeywords = 0;

        for (Competitor competitor : competitors) {
            CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitor.getId())
                    .orElse(null);

            if (metrics != null) {
                CompetitorData data = new CompetitorData();
                data.competitor = competitor;
                data.traffic = metrics.getEstimatedMonthlyTraffic() != null ? metrics.getEstimatedMonthlyTraffic() : 0L;
                data.keywords = metrics.getTotalKeywords() != null ? metrics.getTotalKeywords() : 0;
                data.authority = metrics.getDomainAuthority() != null ? metrics.getDomainAuthority() : 0;
                data.contentCount = metrics.getContentCount() != null ? metrics.getContentCount() : 0;
                data.postsPerWeek = metrics.getPublishingFrequency() != null ?
                        metrics.getPublishingFrequency().doubleValue() : 0;

                competitorDataList.add(data);
                totalMarketTraffic += data.traffic;
                totalMarketKeywords += data.keywords;
            }
        }

        // Get our metrics (placeholder - would integrate with actual organization metrics)
        long ourTraffic = 50000; // TODO: Get from actual data
        int ourKeywords = 500;
        int ourAuthority = 45;
        int ourContentCount = 100;
        double ourPostsPerWeek = 3.0;

        totalMarketTraffic += ourTraffic;
        totalMarketKeywords += ourKeywords;

        // Calculate rankings
        competitorDataList.sort((a, b) -> Long.compare(b.traffic, a.traffic));
        int trafficRank = 1;
        for (int i = 0; i < competitorDataList.size(); i++) {
            if (ourTraffic > competitorDataList.get(i).traffic) {
                trafficRank = i + 1;
                break;
            }
            trafficRank = i + 2;
        }

        // Calculate share of voice
        BigDecimal shareOfVoice = totalMarketKeywords > 0 ?
                BigDecimal.valueOf((double) ourKeywords / totalMarketKeywords * 100) : BigDecimal.ZERO;

        // Calculate content velocity rank
        competitorDataList.sort((a, b) -> Double.compare(b.postsPerWeek, a.postsPerWeek));
        int contentVelocityRank = 1;
        for (int i = 0; i < competitorDataList.size(); i++) {
            if (ourPostsPerWeek > competitorDataList.get(i).postsPerWeek) {
                contentVelocityRank = i + 1;
                break;
            }
            contentVelocityRank = i + 2;
        }

        // Calculate authority rank
        competitorDataList.sort((a, b) -> Integer.compare(b.authority, a.authority));
        int authorityRank = 1;
        for (int i = 0; i < competitorDataList.size(); i++) {
            if (ourAuthority > competitorDataList.get(i).authority) {
                authorityRank = i + 1;
                break;
            }
            authorityRank = i + 2;
        }

        // Calculate industry average authority
        double avgAuthority = competitorDataList.stream()
                .mapToInt(d -> d.authority)
                .average()
                .orElse(0);

        double avgPostsPerWeek = competitorDataList.stream()
                .mapToDouble(d -> d.postsPerWeek)
                .average()
                .orElse(0);

        // Build competitor rankings
        List<Map<String, Object>> competitorRankings = new ArrayList<>();
        int rank = 1;
        for (CompetitorData data : competitorDataList) {
            Map<String, Object> ranking = new HashMap<>();
            ranking.put("competitor_id", data.competitor.getId().toString());
            ranking.put("name", data.competitor.getName());
            ranking.put("share_of_voice", totalMarketKeywords > 0 ?
                    BigDecimal.valueOf((double) data.keywords / totalMarketKeywords * 100) : BigDecimal.ZERO);
            ranking.put("rank", rank++);
            competitorRankings.add(ranking);
        }

        // Create summary
        MarketPositionSummary summary = MarketPositionSummary.builder()
                .organization(org)
                .summaryDate(today)
                .shareOfVoicePercent(shareOfVoice)
                .shareOfVoiceKeywords(ourKeywords)
                .shareOfVoiceRank(trafficRank) // Using traffic rank as proxy
                .ourPostsPerWeek(BigDecimal.valueOf(ourPostsPerWeek))
                .avgCompetitorPostsPerWeek(BigDecimal.valueOf(avgPostsPerWeek))
                .contentVelocityRank(contentVelocityRank)
                .ourAuthority(ourAuthority)
                .industryAvgAuthority(BigDecimal.valueOf(avgAuthority))
                .authorityRank(authorityRank)
                .ourTraffic(ourTraffic)
                .totalMarketTraffic(totalMarketTraffic)
                .trafficRank(trafficRank)
                .competitorCount(competitors.size())
                .competitorRankings(competitorRankings)
                .build();

        summary.calculateOverallRank();
        summaryRepository.save(summary);

        log.info("Calculated market position for organization: {}", organizationId);
    }

    /**
     * Calculate and store competitor comparisons (called by analysis jobs).
     */
    @Transactional
    public void calculateCompetitorComparisons(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        List<Competitor> competitors = competitorRepository.findActiveByOrganizationId(organizationId);
        LocalDate today = LocalDate.now();

        // Our metrics (placeholder - would integrate with actual data)
        long ourTraffic = 50000;
        int ourKeywords = 500;
        int ourTop10Keywords = 50;
        int ourAuthority = 45;
        int ourContentCount = 100;
        long ourBacklinks = 10000;

        for (Competitor competitor : competitors) {
            // Check if already calculated today
            if (comparisonRepository.findByOrganizationIdAndCompetitorIdAndSnapshotDate(
                    organizationId, competitor.getId(), today).isPresent()) {
                continue;
            }

            CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitor.getId())
                    .orElse(null);

            // Create comparison with available data (use defaults for missing metrics)
            CompetitorComparisonSnapshot snapshot = CompetitorComparisonSnapshot.builder()
                    .organization(org)
                    .competitor(competitor)
                    .snapshotDate(today)
                    .ourTraffic(ourTraffic)
                    .ourKeywords(ourKeywords)
                    .ourTop10Keywords(ourTop10Keywords)
                    .ourDomainAuthority(ourAuthority)
                    .ourContentCount(ourContentCount)
                    .ourBacklinks(ourBacklinks)
                    .theirTraffic(metrics != null ? metrics.getEstimatedMonthlyTraffic() : 0L)
                    .theirKeywords(metrics != null ? metrics.getTotalKeywords() : 0)
                    .theirTop10Keywords(metrics != null ? metrics.getTop10Keywords() : 0)
                    .theirDomainAuthority(metrics != null ? metrics.getDomainAuthority() : 0)
                    .theirContentCount(metrics != null ? metrics.getContentCount() : 0)
                    .theirBacklinks(metrics != null ? metrics.getTotalBacklinks() : 0L)
                    .build();

            snapshot.calculateDifferences();
            comparisonRepository.save(snapshot);
            log.debug("Created comparison snapshot for competitor: {}", competitor.getDomain());
        }

        log.info("Calculated competitor comparisons for organization: {}", organizationId);
    }

    /**
     * Calculate comparison for a single competitor (can be called immediately after crawl).
     */
    @Transactional
    public CompetitorComparisonSnapshot calculateSingleCompetitorComparison(UUID competitorId) {
        Competitor competitor = competitorRepository.findById(competitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        Organization org = competitor.getOrganization();
        LocalDate today = LocalDate.now();

        // Check if already calculated today
        Optional<CompetitorComparisonSnapshot> existing = comparisonRepository
                .findByOrganizationIdAndCompetitorIdAndSnapshotDate(org.getId(), competitorId, today);
        if (existing.isPresent()) {
            return existing.get();
        }

        // Our metrics (placeholder)
        long ourTraffic = 50000;
        int ourKeywords = 500;
        int ourTop10Keywords = 50;
        int ourAuthority = 45;
        int ourContentCount = 100;
        long ourBacklinks = 10000;

        CompetitorMetrics metrics = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(competitorId)
                .orElse(null);

        CompetitorComparisonSnapshot snapshot = CompetitorComparisonSnapshot.builder()
                .organization(org)
                .competitor(competitor)
                .snapshotDate(today)
                .ourTraffic(ourTraffic)
                .ourKeywords(ourKeywords)
                .ourTop10Keywords(ourTop10Keywords)
                .ourDomainAuthority(ourAuthority)
                .ourContentCount(ourContentCount)
                .ourBacklinks(ourBacklinks)
                .theirTraffic(metrics != null ? metrics.getEstimatedMonthlyTraffic() : 0L)
                .theirKeywords(metrics != null ? metrics.getTotalKeywords() : 0)
                .theirTop10Keywords(metrics != null ? metrics.getTop10Keywords() : 0)
                .theirDomainAuthority(metrics != null ? metrics.getDomainAuthority() : 0)
                .theirContentCount(metrics != null ? metrics.getContentCount() : 0)
                .theirBacklinks(metrics != null ? metrics.getTotalBacklinks() : 0L)
                .build();

        snapshot.calculateDifferences();
        snapshot = comparisonRepository.save(snapshot);

        log.info("Created single comparison snapshot for competitor: {}", competitor.getDomain());
        return snapshot;
    }

    // Helper class for sorting
    private static class CompetitorData {
        Competitor competitor;
        long traffic;
        int keywords;
        int authority;
        int contentCount;
        double postsPerWeek;
    }
}
