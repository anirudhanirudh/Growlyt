package com.growlyt.module.competitor.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.competitor.service.analysis.ContentAnalysisService;
import com.growlyt.module.competitor.service.crawler.CompetitorCrawlOrchestratorService;
import com.growlyt.module.competitor.service.gap.GapDetectionService;
import com.growlyt.module.competitor.service.gap.SeoRoadmapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Service for competitor analysis operations.
 *
 * This service integrates with the open-source SEO Intelligence system for:
 * - Web crawling to discover competitor content
 * - Content analysis (topic clustering, link analysis, intent classification)
 * - Gap detection and roadmap generation
 *
 * For additional data (keyword rankings, backlinks), integrate with external APIs:
 * - DataForSEO API (Budget option, pay-per-use ~$0.001-0.01/request)
 * - SEMrush API ($119.95/month for API access)
 * - Ahrefs API ($499/month for API access)
 * - Moz API ($99/month)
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

    // New SEO Intelligence services
    private final CompetitorCrawlOrchestratorService crawlOrchestrator;
    private final ContentAnalysisService contentAnalysisService;
    private final GapDetectionService gapDetectionService;
    private final SeoRoadmapService roadmapService;

    /**
     * Trigger manual analysis for a competitor.
     */
    @Transactional
    public void analyzeCompetitor(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findByIdAndOrganizationId(competitorId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Competitor", competitorId));

        log.info("Starting manual analysis for competitor: {}", competitor.getDomain());

        // NOTE: External API integration required for real data
        // See class-level documentation for integration options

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

        // Run new SEO intelligence gap detection and roadmap generation
        runSeoIntelligenceAnalysis(organizationId);
    }

    /**
     * Run SEO Intelligence analysis for an organization.
     * Detects gaps across all competitors and generates a prioritized roadmap.
     */
    public void runSeoIntelligenceAnalysis(UUID organizationId) {
        log.info("Running SEO Intelligence analysis for organization: {}", organizationId);

        try {
            // Get organization
            var organization = competitorRepository.findActiveByOrganizationId(organizationId)
                    .stream()
                    .findFirst()
                    .map(Competitor::getOrganization)
                    .orElse(null);

            if (organization == null) {
                log.warn("No organization found for ID: {}", organizationId);
                return;
            }

            // Detect gaps across all competitors
            List<ComparisonGap> gaps = gapDetectionService.detectAllGaps(organization);
            log.info("Detected {} SEO gaps for organization: {}", gaps.size(), organizationId);

            // Generate/refresh roadmap
            if (!gaps.isEmpty()) {
                SeoRoadmap roadmap = roadmapService.refreshRoadmap(organizationId);
                log.info("Generated SEO roadmap {} with {} items for organization: {}",
                        roadmap.getId(), roadmap.getTotalGapsIdentified(), organizationId);
            }

        } catch (Exception e) {
            log.error("Error during SEO Intelligence analysis for organization {}: {}",
                    organizationId, e.getMessage());
        }
    }

    /**
     * Fetch and store competitor metrics.
     *
     * This method creates metrics from crawled content when external APIs are not configured.
     * For full metrics (traffic, keywords, backlinks), integrate with external APIs:
     * - DataForSEO API (Budget option, pay-per-use)
     * - SEMrush API ($119.95/month for API access)
     * - Ahrefs API ($499/month for API access)
     */
    private CompetitorMetrics fetchAndStoreMetrics(Competitor competitor) {
        LocalDate today = LocalDate.now();

        // Check if metrics already exist for today
        Optional<CompetitorMetrics> existing = metricsRepository.findByCompetitorIdAndSnapshotDate(
                competitor.getId(), today);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Get previous metrics for calculating changes
        Optional<CompetitorMetrics> previousOpt = metricsRepository.findFirstByCompetitorIdOrderBySnapshotDateDesc(
                competitor.getId());
        CompetitorMetrics previous = previousOpt.orElse(null);

        // Create metrics from crawled content data
        CompetitorMetrics metrics = createMetricsFromCrawledContent(competitor, previous);

        if (metrics != null) {
            metrics = metricsRepository.save(metrics);
            log.info("Created metrics from crawled content for competitor: {}", competitor.getDomain());
        }

        return metrics;
    }

    /**
     * Create metrics from crawled content data.
     * This provides basic metrics even without external API integration.
     */
    private CompetitorMetrics createMetricsFromCrawledContent(Competitor competitor, CompetitorMetrics previous) {
        LocalDate today = LocalDate.now();

        // Get content count and analysis
        long contentCount = contentRepository.countByCompetitorId(competitor.getId());

        if (contentCount == 0) {
            log.info("No crawled content found for competitor: {}. Metrics will be created after crawl completes.",
                    competitor.getDomain());
            return null;
        }

        // Get content for analysis
        List<CompetitorContent> allContent = contentRepository.findByCompetitorId(competitor.getId());

        // Calculate aggregate metrics from crawled content
        int totalWordCount = allContent.stream()
                .mapToInt(c -> c.getWordCount() != null ? c.getWordCount() : 0)
                .sum();
        double avgWordCount = allContent.isEmpty() ? 0 : (double) totalWordCount / allContent.size();

        int totalInternalLinks = allContent.stream()
                .mapToInt(c -> c.getInternalLinkCount() != null ? c.getInternalLinkCount() : 0)
                .sum();

        int totalExternalLinks = allContent.stream()
                .mapToInt(c -> c.getExternalLinkCount() != null ? c.getExternalLinkCount() : 0)
                .sum();

        // Estimate traffic from content (rough proxy without external APIs)
        // Use a tiered approach based on content quality indicators

        // High quality: good word count AND structure
        long highQualityPages = allContent.stream()
                .filter(c -> c.getWordCount() != null && c.getWordCount() > 500)
                .filter(c -> c.getH2Headings() != null && !c.getH2Headings().isEmpty())
                .count();

        // Medium quality: decent word count OR has structure
        long mediumQualityPages = allContent.stream()
                .filter(c -> (c.getWordCount() != null && c.getWordCount() > 200) ||
                            (c.getH2Headings() != null && !c.getH2Headings().isEmpty()))
                .count() - highQualityPages;

        // Basic pages: any indexed page with content
        long basicPages = contentCount - highQualityPages - Math.max(0, mediumQualityPages);

        // Rough traffic estimate based on page quality tiers
        // High quality: ~100 visits/month, Medium: ~30, Basic: ~10
        long estimatedTraffic = (highQualityPages * 100) +
                               (Math.max(0, mediumQualityPages) * 30) +
                               (Math.max(0, basicPages) * 10);

        // Minimum traffic based on content count (at least some organic reach)
        estimatedTraffic = Math.max(estimatedTraffic, contentCount * 5);

        // For quality pages calculation (used for keyword estimates), use total indexable pages
        long qualityPages = highQualityPages + Math.max(0, mediumQualityPages);

        // Count pages with schema markup
        long schemaCount = allContent.stream()
                .filter(c -> c.getSchemaTypes() != null && !c.getSchemaTypes().isEmpty())
                .count();

        // Calculate publishing frequency (posts per week) from recent content
        Instant thirtyDaysAgo = Instant.now().minusSeconds(30 * 24 * 60 * 60L);
        long recentPosts = allContent.stream()
                .filter(c -> c.getPublishedAt() != null && c.getPublishedAt().isAfter(thirtyDaysAgo))
                .count();
        double postsPerWeek = (recentPosts * 7.0) / 30.0;

        // Build metrics entity using only existing fields
        CompetitorMetrics metrics = CompetitorMetrics.builder()
                .competitor(competitor)
                .snapshotDate(today)
                .estimatedMonthlyTraffic(estimatedTraffic)
                .totalKeywords((int) qualityPages * 5) // Rough estimate
                .top10Keywords((int) (qualityPages / 2)) // Rough estimate
                .top3Keywords((int) (qualityPages / 5)) // Rough estimate
                .domainAuthority(calculateDomainAuthorityProxy(contentCount, totalInternalLinks, schemaCount))
                .contentCount((int) contentCount)
                .totalBacklinks((long) totalExternalLinks) // Using external link count as proxy
                .publishingFrequency(java.math.BigDecimal.valueOf(postsPerWeek))
                .contentPublishedThisWeek((int) recentPosts / 4) // Rough weekly estimate
                .build();

        // Calculate changes from previous metrics manually
        if (previous != null) {
            calculateMetricsChanges(metrics, previous);
        }

        return metrics;
    }

    /**
     * Calculate a proxy domain authority score based on content metrics.
     * This is a rough estimate - real DA requires backlink analysis.
     */
    private int calculateDomainAuthorityProxy(long contentCount, int totalInternalLinks, long schemaCount) {
        // Base score from content quantity
        int baseScore = Math.min(30, (int) (contentCount / 5));

        // Bonus for internal linking
        int linkBonus = Math.min(20, totalInternalLinks / 50);

        // Bonus for schema implementation
        int schemaBonus = Math.min(10, (int) (schemaCount / 2));

        // Total proxy score (0-60 range, real DA typically higher for established sites)
        return Math.min(60, baseScore + linkBonus + schemaBonus + 10); // +10 base
    }

    /**
     * Calculate changes between current and previous metrics.
     */
    private void calculateMetricsChanges(CompetitorMetrics current, CompetitorMetrics previous) {
        // Traffic change percentage
        if (previous.getEstimatedMonthlyTraffic() != null && previous.getEstimatedMonthlyTraffic() > 0) {
            long prevTraffic = previous.getEstimatedMonthlyTraffic();
            long currTraffic = current.getEstimatedMonthlyTraffic() != null ? current.getEstimatedMonthlyTraffic() : 0;
            double changePercent = ((double) (currTraffic - prevTraffic) / prevTraffic) * 100;
            current.setTrafficChangePercent(java.math.BigDecimal.valueOf(changePercent));
            current.setTrafficTrend(CompetitorMetrics.calculateTrafficTrend(current.getTrafficChangePercent()));
        }

        // Domain authority change
        if (previous.getDomainAuthority() != null && current.getDomainAuthority() != null) {
            current.setDomainAuthorityChange(current.getDomainAuthority() - previous.getDomainAuthority());
        }

        // Keywords gained/lost
        if (previous.getTotalKeywords() != null && current.getTotalKeywords() != null) {
            int diff = current.getTotalKeywords() - previous.getTotalKeywords();
            if (diff > 0) {
                current.setKeywordsGained(diff);
            } else if (diff < 0) {
                current.setKeywordsLost(Math.abs(diff));
            }
        }

        // Backlinks gained/lost
        if (previous.getTotalBacklinks() != null && current.getTotalBacklinks() != null) {
            int diff = (int) (current.getTotalBacklinks() - previous.getTotalBacklinks());
            if (diff > 0) {
                current.setBacklinksGained(diff);
            } else if (diff < 0) {
                current.setBacklinksLost(Math.abs(diff));
            }
        }
    }

    /**
     * Discover competitor content using the open-source web crawler.
     * Crawls the competitor's website via robots.txt/sitemaps and extracts content.
     *
     * NOTE: This method checks if content already exists or if a crawl was recently completed
     * to avoid triggering unnecessary crawls.
     */
    private void discoverContent(Competitor competitor) {
        // Check if content already exists for this competitor
        long existingContentCount = contentRepository.countByCompetitorId(competitor.getId());
        if (existingContentCount > 0) {
            log.info("Content already exists for competitor: {} ({} items). Skipping crawl.",
                    competitor.getDomain(), existingContentCount);
            return;
        }

        // Check if there's already an active or recent crawl job
        try {
            // This will throw if a crawl is already in progress
            log.info("Starting content discovery for competitor: {} using open-source crawler", competitor.getDomain());

            Map<String, Object> options = new HashMap<>();
            options.put("maxPages", 200);
            options.put("runAnalysis", true); // Run analysis after crawl

            CompetitorCrawlJob crawlJob = crawlOrchestrator.startCrawl(competitor.getId(), options);
            log.info("Started crawl job {} for competitor: {}", crawlJob.getId(), competitor.getDomain());

        } catch (IllegalStateException e) {
            // Crawl already in progress - this is expected
            log.info("Crawl already in progress for competitor: {}. Skipping.", competitor.getDomain());
        } catch (Exception e) {
            log.error("Failed to start content discovery for competitor {}: {}",
                    competitor.getDomain(), e.getMessage());
        }
    }

    /**
     * Run content analysis for a competitor.
     * Performs topic clustering, link analysis, intent classification, and freshness analysis.
     */
    public void runContentAnalysis(UUID competitorId) {
        log.info("Running content analysis for competitor: {}", competitorId);

        try {
            ContentAnalysisService.ContentAnalysisResult result =
                    contentAnalysisService.analyzeCompetitor(competitorId);

            if (result.success) {
                log.info("Content analysis completed for competitor {}: {} clusters, {} hubs, {} orphans",
                        competitorId, result.topicClusters, result.hubPages, result.orphanPages);
            } else {
                log.warn("Content analysis failed for competitor {}: {}", competitorId, result.error);
            }
        } catch (Exception e) {
            log.error("Error during content analysis for competitor {}: {}", competitorId, e.getMessage());
        }
    }

    /**
     * Update competitor keyword rankings.
     *
     * TODO: Integrate with keyword tracking API (SEMrush, Ahrefs, DataForSEO).
     * Currently no-op - does not generate mock data.
     *
     * When integrating:
     * 1. Fetch organic keywords for competitor domain
     * 2. Get search volume, keyword difficulty, current position
     * 3. Compare with previous data to calculate position changes
     */
    private void updateKeywordRankings(Competitor competitor) {
        log.info("Keyword ranking update skipped for competitor: {}. Configure an external API to fetch keyword data.", competitor.getDomain());
    }

    /**
     * Update competitor backlinks.
     *
     * TODO: Integrate with backlink API (Ahrefs, SEMrush, Moz, DataForSEO).
     * Currently no-op - does not generate mock data.
     *
     * When integrating:
     * 1. Fetch backlinks for competitor domain
     * 2. Get source URL, domain rating, anchor text, dofollow status
     * 3. Calculate opportunity scores for link building
     * 4. Trigger alerts for high-value new backlinks
     */
    private void updateBacklinks(Competitor competitor) {
        log.info("Backlink update skipped for competitor: {}. Configure an external API to fetch backlink data.", competitor.getDomain());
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
