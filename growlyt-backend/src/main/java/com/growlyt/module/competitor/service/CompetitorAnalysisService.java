package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Service for competitor analysis operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompetitorAnalysisService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorMetricsRepository metricsRepository;
    private final CompetitorContentRepository contentRepository;
    private final CompetitorKeywordRepository keywordRepository;
    private final CompetitorBacklinkRepository backlinkRepository;
    private final ContentGapService contentGapService;
    private final StrategyRecommendationService recommendationService;
    private final MarketPositionService marketPositionService;
    private final CompetitorAlertService alertService;

    /**
     * Trigger manual analysis for a competitor.
     */
    @Transactional
    public void analyzeCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        log.info("Starting manual analysis for competitor: {}", competitor.getDomain());

        // In production, this would integrate with external APIs (SEMrush, Ahrefs, etc.)
        // For now, we'll simulate the analysis process

        // 1. Fetch and store metrics
        CompetitorMetrics metrics = fetchAndStoreMetrics(competitor);

        // 2. Discover content
        discoverContent(competitor);

        // 3. Update keyword rankings
        updateKeywordRankings(competitor);

        // 4. Update backlinks
        updateBacklinks(competitor);

        // 5. Mark competitor as analyzed
        competitor.markAnalyzed();
        competitorRepository.save(competitor);

        log.info("Completed analysis for competitor: {}", competitor.getDomain());
    }

    /**
     * Analyze all competitors for an organization.
     */
    @Transactional
    public void analyzeAllCompetitors(UUID organizationId) {
        List<Competitor> competitors = competitorRepository.findActiveByOrganizationId(organizationId);

        for (Competitor competitor : competitors) {
            try {
                analyzeCompetitor(organizationId, competitor.getId());
            } catch (Exception e) {
                log.error("Error analyzing competitor {}: {}", competitor.getDomain(), e.getMessage());
            }
        }

        // After analyzing all competitors, run cross-competitor analysis
        contentGapService.analyzeContentGaps(organizationId);
        recommendationService.generateRecommendations(organizationId);
        marketPositionService.calculateMarketPosition(organizationId);
        marketPositionService.calculateCompetitorComparisons(organizationId);
    }

    /**
     * Fetch and store competitor metrics.
     * In production, this would call external APIs.
     */
    private CompetitorMetrics fetchAndStoreMetrics(Competitor competitor) {
        LocalDate today = LocalDate.now();

        // Check if metrics already exist for today
        Optional<CompetitorMetrics> existing = metricsRepository.findByCompetitorIdAndSnapshotDate(
                competitor.getId(), today);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Get previous metrics for comparison
        Optional<CompetitorMetrics> previous = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(
                competitor.getId());

        // Simulate fetched data (in production, this comes from external APIs)
        Random random = new Random();
        long baseTraffic = 10000 + random.nextInt(90000);
        int baseKeywords = 100 + random.nextInt(900);
        int baseDa = 20 + random.nextInt(60);

        // Calculate changes from previous
        BigDecimal trafficChange = null;
        Integer daChange = null;
        int keywordsGained = 0;
        int keywordsLost = 0;

        if (previous.isPresent()) {
            CompetitorMetrics prev = previous.get();
            if (prev.getEstimatedMonthlyTraffic() != null && prev.getEstimatedMonthlyTraffic() > 0) {
                trafficChange = BigDecimal.valueOf(
                        ((double) baseTraffic - prev.getEstimatedMonthlyTraffic()) / prev.getEstimatedMonthlyTraffic() * 100
                );
            }
            if (prev.getDomainAuthority() != null) {
                daChange = baseDa - prev.getDomainAuthority();
            }
            if (prev.getTotalKeywords() != null) {
                int diff = baseKeywords - prev.getTotalKeywords();
                if (diff > 0) keywordsGained = diff;
                else keywordsLost = Math.abs(diff);
            }
        }

        CompetitorMetrics metrics = CompetitorMetrics.builder()
                .competitor(competitor)
                .snapshotDate(today)
                .estimatedMonthlyTraffic(baseTraffic)
                .trafficChangePercent(trafficChange)
                .trafficTrend(CompetitorMetrics.calculateTrafficTrend(trafficChange))
                .domainAuthority(baseDa)
                .domainAuthorityChange(daChange)
                .totalKeywords(baseKeywords)
                .top10Keywords((int) (baseKeywords * 0.1))
                .top3Keywords((int) (baseKeywords * 0.03))
                .keywordsGained(keywordsGained)
                .keywordsLost(keywordsLost)
                .totalBacklinks((long) (baseKeywords * 50))
                .referringDomains((int) (baseKeywords * 2))
                .contentCount(50 + random.nextInt(200))
                .contentPublishedThisWeek(random.nextInt(5))
                .publishingFrequency(BigDecimal.valueOf(0.5 + random.nextDouble() * 4))
                .build();

        metrics = metricsRepository.save(metrics);
        log.debug("Stored metrics for competitor: {} date: {}", competitor.getDomain(), today);

        // Check for alerts
        checkMetricsAlerts(competitor, metrics, previous.orElse(null));

        return metrics;
    }

    /**
     * Discover competitor content.
     */
    private void discoverContent(Competitor competitor) {
        // In production, this would crawl or use APIs to discover content
        // For now, simulate some discovered content

        long existingCount = contentRepository.countByCompetitorId(competitor.getId());

        if (existingCount < 10) {
            // Add some sample content
            List<String> samplePaths = Arrays.asList(
                    "/blog/getting-started",
                    "/blog/best-practices",
                    "/blog/case-study-1",
                    "/resources/guide",
                    "/features"
            );

            for (String path : samplePaths) {
                String url = "https://" + competitor.getDomain() + path;

                if (contentRepository.findByCompetitorIdAndUrl(competitor.getId(), url).isEmpty()) {
                    CompetitorContent content = CompetitorContent.builder()
                            .competitor(competitor)
                            .url(url)
                            .title("Sample content at " + path)
                            .contentType(CompetitorContent.detectContentType(url))
                            .wordCount(500 + new Random().nextInt(2000))
                            .estimatedTraffic(100 + new Random().nextInt(5000))
                            .publishedAt(Instant.now().minusSeconds(new Random().nextInt(365) * 24 * 3600L))
                            .build();

                    contentRepository.save(content);
                }
            }
        }
    }

    /**
     * Update competitor keyword rankings.
     */
    private void updateKeywordRankings(Competitor competitor) {
        // In production, this would fetch from keyword tracking APIs
        // For now, simulate some keywords

        long existingCount = keywordRepository.countByCompetitorId(competitor.getId());

        if (existingCount < 20) {
            List<String> sampleKeywords = Arrays.asList(
                    competitor.getIndustry() != null ? competitor.getIndustry().toLowerCase() + " software" : "business software",
                    "best " + competitor.getDomain().split("\\.")[0],
                    competitor.getDomain().split("\\.")[0] + " alternatives",
                    "how to " + competitor.getDomain().split("\\.")[0],
                    competitor.getDomain().split("\\.")[0] + " pricing",
                    competitor.getDomain().split("\\.")[0] + " reviews",
                    competitor.getDomain().split("\\.")[0] + " vs"
            );

            Random random = new Random();
            for (String keyword : sampleKeywords) {
                if (keywordRepository.findByCompetitorIdAndKeyword(competitor.getId(), keyword).isEmpty()) {
                    CompetitorKeyword kw = CompetitorKeyword.builder()
                            .competitor(competitor)
                            .keyword(keyword)
                            .searchVolume(100 + random.nextInt(9900))
                            .keywordDifficulty(10 + random.nextInt(80))
                            .currentPosition(1 + random.nextInt(50))
                            .rankingUrl("https://" + competitor.getDomain() + "/")
                            .build();

                    keywordRepository.save(kw);
                }
            }
        }

        // Update existing keywords (simulate position changes)
        List<CompetitorKeyword> keywords = keywordRepository.findByCompetitorId(competitor.getId(),
                org.springframework.data.domain.Pageable.ofSize(100)).getContent();

        Random random = new Random();
        for (CompetitorKeyword keyword : keywords) {
            int change = random.nextInt(11) - 5; // -5 to +5 position change
            int newPosition = Math.max(1, Math.min(100, keyword.getCurrentPosition() + change));
            keyword.updatePosition(newPosition);
            keywordRepository.save(keyword);
        }
    }

    /**
     * Update competitor backlinks.
     */
    private void updateBacklinks(Competitor competitor) {
        // In production, this would fetch from backlink APIs
        // For now, simulate some backlinks

        long existingCount = backlinkRepository.countByCompetitorId(competitor.getId());

        if (existingCount < 10) {
            List<String> sampleDomains = Arrays.asList(
                    "techcrunch.com",
                    "forbes.com",
                    "g2.com",
                    "capterra.com",
                    "producthunt.com"
            );

            Random random = new Random();
            for (String domain : sampleDomains) {
                String sourceUrl = "https://" + domain + "/article-" + random.nextInt(1000);
                String targetUrl = "https://" + competitor.getDomain() + "/";

                if (backlinkRepository.findByCompetitorIdAndSourceUrlAndTargetUrl(
                        competitor.getId(), sourceUrl, targetUrl).isEmpty()) {

                    CompetitorBacklink backlink = CompetitorBacklink.builder()
                            .competitor(competitor)
                            .sourceUrl(sourceUrl)
                            .sourceDomain(domain)
                            .targetUrl(targetUrl)
                            .anchorText(competitor.getName())
                            .domainRating(30 + random.nextInt(60))
                            .pageAuthority(20 + random.nextInt(50))
                            .isDofollow(random.nextBoolean())
                            .build();

                    backlink.calculateOpportunityScore();
                    backlinkRepository.save(backlink);

                    // Check for backlink alert
                    if (backlink.getDomainRating() >= 40) {
                        Map<String, Object> alertData = new HashMap<>();
                        alertData.put("sourceDomain", domain);
                        alertData.put("domainRating", backlink.getDomainRating());
                        alertData.put("value", backlink.getDomainRating());

                        alertService.triggerAlert(
                                competitor.getOrganization().getId(),
                                competitor.getId(),
                                AlertType.BACKLINK_ACQUIRED,
                                alertData
                        );
                    }
                }
            }
        }
    }

    /**
     * Check metrics for alert conditions.
     */
    private void checkMetricsAlerts(Competitor competitor, CompetitorMetrics current, CompetitorMetrics previous) {
        if (previous == null) return;

        UUID orgId = competitor.getOrganization().getId();

        // Check traffic change
        if (current.getTrafficChangePercent() != null) {
            double change = Math.abs(current.getTrafficChangePercent().doubleValue());
            if (change >= 20) {
                Map<String, Object> alertData = new HashMap<>();
                alertData.put("changePercent", current.getTrafficChangePercent());
                alertData.put("currentTraffic", current.getEstimatedMonthlyTraffic());
                alertData.put("previousTraffic", previous.getEstimatedMonthlyTraffic());
                alertData.put("value", change);

                alertService.triggerAlert(orgId, competitor.getId(), AlertType.TRAFFIC_CHANGE, alertData);
            }
        }
    }

    /**
     * Get competitors due for analysis.
     */
    public List<Competitor> getCompetitorsDueForAnalysis() {
        return competitorRepository.findDueForAnalysis(Instant.now());
    }
}
