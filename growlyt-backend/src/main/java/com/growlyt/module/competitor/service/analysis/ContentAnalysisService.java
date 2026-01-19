package com.growlyt.module.competitor.service.analysis;

import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Main orchestrator for competitor content analysis.
 * Coordinates topic clustering, link analysis, freshness analysis, and schema analysis.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ContentAnalysisService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorContentRepository contentRepository;
    private final TopicClusterRepository clusterRepository;

    private final TopicClusteringService clusteringService;
    private final InternalLinkAnalysisService linkAnalysisService;
    private final FreshnessAnalysisService freshnessService;

    /**
     * Run complete content analysis for a competitor.
     *
     * @param competitorId The competitor ID
     * @return Analysis result summary
     */
    @Transactional
    public ContentAnalysisResult analyzeCompetitor(UUID competitorId) {
        Competitor competitor = competitorRepository.findById(competitorId)
                .orElseThrow(() -> new IllegalArgumentException("Competitor not found: " + competitorId));

        log.info("Starting comprehensive content analysis for: {}", competitor.getDomain());

        ContentAnalysisResult result = new ContentAnalysisResult();
        result.competitorId = competitorId;
        result.competitorName = competitor.getName();

        try {
            // 1. Topic Clustering
            log.debug("Running topic clustering...");
            List<TopicCluster> clusters = clusteringService.clusterContent(competitor);
            result.topicClusters = clusters.size();
            result.pillarTopics = (int) clusters.stream().filter(TopicCluster::getIsPillarTopic).count();

            // 2. Internal Link Analysis
            log.debug("Running internal link analysis...");
            InternalLinkAnalysisService.LinkAnalysisResult linkResult =
                    linkAnalysisService.analyze(competitor);
            result.hubPages = linkResult.hubPageCount;
            result.orphanPages = linkResult.orphanPageCount;
            result.avgInternalLinks = linkResult.avgInternalLinks;

            // 3. Freshness Analysis
            log.debug("Running freshness analysis...");
            ContentFreshnessAnalysis freshnessResult = freshnessService.analyze(competitor);
            result.postsPerWeek = freshnessResult.getPostsPerWeek().doubleValue();
            result.velocityTrend = freshnessResult.getVelocityTrend();
            result.consistencyScore = freshnessResult.getConsistencyScore();

            // 4. Schema Analysis
            log.debug("Running schema analysis...");
            SchemaAnalysisResult schemaResult = analyzeSchemaUsage(competitorId);
            result.schemaUsage = schemaResult;

            // 5. Content Format Distribution
            result.formatDistribution = getContentFormatDistribution(competitorId);

            // 6. Intent Distribution
            result.intentDistribution = getSearchIntentDistribution(competitorId);

            result.success = true;
            result.analyzedAt = java.time.Instant.now();

            log.info("Content analysis complete for {}: {} clusters, {} hubs, {} orphans",
                    competitor.getDomain(), result.topicClusters, result.hubPages, result.orphanPages);

        } catch (Exception e) {
            log.error("Error during content analysis for {}: {}", competitor.getDomain(), e.getMessage(), e);
            result.success = false;
            result.error = e.getMessage();
        }

        return result;
    }

    /**
     * Run content analysis asynchronously.
     */
    @Async("crawlerExecutor")
    public CompletableFuture<ContentAnalysisResult> analyzeCompetitorAsync(UUID competitorId) {
        return CompletableFuture.completedFuture(analyzeCompetitor(competitorId));
    }

    /**
     * Analyze schema.org usage across competitor content.
     */
    public SchemaAnalysisResult analyzeSchemaUsage(UUID competitorId) {
        List<CompetitorContent> contents = contentRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitorId, PageRequest.of(0, 1000))
                .getContent();

        SchemaAnalysisResult result = new SchemaAnalysisResult();
        result.totalPages = contents.size();

        Map<String, Integer> schemaCounts = new HashMap<>();
        int pagesWithSchema = 0;

        for (CompetitorContent content : contents) {
            if (content.getSchemaTypes() != null && !content.getSchemaTypes().isEmpty()) {
                pagesWithSchema++;
                for (String schema : content.getSchemaTypes()) {
                    schemaCounts.merge(schema, 1, Integer::sum);
                }
            }
        }

        result.pagesWithSchema = pagesWithSchema;
        result.schemaUsageRate = contents.isEmpty() ? 0 :
                (double) pagesWithSchema / contents.size();
        result.schemaTypeCounts = schemaCounts;

        // Identify most common schemas
        result.topSchemas = schemaCounts.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(10)
                .map(Map.Entry::getKey)
                .toList();

        // Check for specific valuable schemas
        result.hasFaqSchema = schemaCounts.containsKey("FAQPage");
        result.hasHowToSchema = schemaCounts.containsKey("HowTo");
        result.hasArticleSchema = schemaCounts.containsKey("Article") ||
                schemaCounts.containsKey("NewsArticle") ||
                schemaCounts.containsKey("BlogPosting");
        result.hasBreadcrumbSchema = schemaCounts.containsKey("BreadcrumbList");
        result.hasProductSchema = schemaCounts.containsKey("Product");

        return result;
    }

    /**
     * Get content format distribution.
     */
    public Map<String, Integer> getContentFormatDistribution(UUID competitorId) {
        List<CompetitorContent> contents = contentRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitorId, PageRequest.of(0, 1000))
                .getContent();

        Map<String, Integer> distribution = new HashMap<>();
        for (CompetitorContent content : contents) {
            String format = content.getContentFormat() != null ?
                    content.getContentFormat().name() : "OTHER";
            distribution.merge(format, 1, Integer::sum);
        }
        return distribution;
    }

    /**
     * Get search intent distribution.
     */
    public Map<String, Integer> getSearchIntentDistribution(UUID competitorId) {
        List<CompetitorContent> contents = contentRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitorId, PageRequest.of(0, 1000))
                .getContent();

        Map<String, Integer> distribution = new HashMap<>();
        for (CompetitorContent content : contents) {
            String intent = content.getSearchIntent() != null ?
                    content.getSearchIntent().name() : "UNKNOWN";
            distribution.merge(intent, 1, Integer::sum);
        }
        return distribution;
    }

    /**
     * Get winning patterns across competitor content.
     */
    public Map<String, Integer> getWinningPatterns(UUID competitorId) {
        List<CompetitorContent> contents = contentRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitorId, PageRequest.of(0, 1000))
                .getContent();

        Map<String, Integer> patterns = new HashMap<>();
        for (CompetitorContent content : contents) {
            if (content.getWinningPatterns() != null) {
                for (String pattern : content.getWinningPatterns()) {
                    patterns.merge(pattern, 1, Integer::sum);
                }
            }
        }
        return patterns;
    }

    /**
     * Get content analysis summary for a competitor.
     */
    public ContentAnalysisSummary getSummary(UUID competitorId) {
        ContentAnalysisSummary summary = new ContentAnalysisSummary();

        // Basic stats
        summary.totalContent = contentRepository.countByCompetitorId(competitorId);
        summary.topicClusters = clusterRepository.countByCompetitorId(competitorId);
        summary.pillarTopics = clusterRepository.countPillarTopics(competitorId);

        // Link stats
        InternalLinkAnalysisService.LinkAnalysisStats linkStats =
                linkAnalysisService.getStats(competitorId);
        summary.hubPages = linkStats.hubPageCount;
        summary.orphanPages = linkStats.orphanPageCount;
        summary.avgInternalLinks = linkStats.avgInternalLinks;

        // Schema usage
        SchemaAnalysisResult schemaResult = analyzeSchemaUsage(competitorId);
        summary.schemaUsageRate = schemaResult.schemaUsageRate;

        // Format distribution
        summary.formatDistribution = getContentFormatDistribution(competitorId);

        return summary;
    }

    /**
     * Content analysis result.
     */
    public static class ContentAnalysisResult {
        public UUID competitorId;
        public String competitorName;
        public boolean success;
        public String error;
        public java.time.Instant analyzedAt;

        // Clustering
        public int topicClusters;
        public int pillarTopics;

        // Link analysis
        public int hubPages;
        public int orphanPages;
        public double avgInternalLinks;

        // Freshness
        public double postsPerWeek;
        public String velocityTrend;
        public int consistencyScore;

        // Schema
        public SchemaAnalysisResult schemaUsage;

        // Distributions
        public Map<String, Integer> formatDistribution;
        public Map<String, Integer> intentDistribution;
    }

    /**
     * Schema analysis result.
     */
    public static class SchemaAnalysisResult {
        public int totalPages;
        public int pagesWithSchema;
        public double schemaUsageRate;
        public Map<String, Integer> schemaTypeCounts = new HashMap<>();
        public List<String> topSchemas = new ArrayList<>();
        public boolean hasFaqSchema;
        public boolean hasHowToSchema;
        public boolean hasArticleSchema;
        public boolean hasBreadcrumbSchema;
        public boolean hasProductSchema;
    }

    /**
     * Content analysis summary.
     */
    public static class ContentAnalysisSummary {
        public long totalContent;
        public long topicClusters;
        public long pillarTopics;
        public long hubPages;
        public long orphanPages;
        public double avgInternalLinks;
        public double schemaUsageRate;
        public Map<String, Integer> formatDistribution;
    }
}
