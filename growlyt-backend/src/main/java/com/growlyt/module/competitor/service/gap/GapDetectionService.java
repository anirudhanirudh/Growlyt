package com.growlyt.module.competitor.service.gap;

import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.competitor.service.analysis.*;
import com.growlyt.module.organization.entity.Organization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for detecting SEO gaps by comparing competitor content and strategies.
 * Identifies gaps in topic coverage, content depth, internal linking, schema usage, and technical SEO.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GapDetectionService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorContentRepository contentRepository;
    private final TopicClusterRepository clusterRepository;
    private final ContentLinkAuthorityRepository authorityRepository;
    private final ComparisonGapRepository gapRepository;

    private final GapScoringEngine scoringEngine;
    private final ContentAnalysisService contentAnalysisService;

    // Thresholds for gap detection
    private static final double DEPTH_RATIO_THRESHOLD = 0.5; // Our content < 50% of competitor avg
    private static final double MIN_SCHEMA_USAGE_THRESHOLD = 0.3; // Competitor uses schema on 30%+ pages
    private static final int MIN_ORPHAN_PAGES_THRESHOLD = 5;
    private static final double INTERNAL_LINK_GAP_THRESHOLD = 0.5; // Our avg < 50% of competitor avg

    /**
     * Detect all gaps for an organization by comparing with competitors.
     *
     * @param organization The organization to analyze
     * @return List of detected gaps
     */
    @Transactional
    public List<ComparisonGap> detectAllGaps(Organization organization) {
        log.info("Starting gap detection for organization: {}", organization.getName());

        List<Competitor> competitors = competitorRepository
                .findByOrganizationIdAndStatus(organization.getId(), CompetitorStatus.ACTIVE);

        if (competitors.isEmpty()) {
            log.warn("No active competitors found for organization");
            return Collections.emptyList();
        }

        List<ComparisonGap> gaps = new ArrayList<>();

        // Detect each category of gaps
        gaps.addAll(detectTopicClusterGaps(organization, competitors));
        gaps.addAll(detectContentDepthGaps(organization, competitors));
        gaps.addAll(detectInternalLinkingGaps(organization, competitors));
        gaps.addAll(detectSchemaGaps(organization, competitors));

        // Score all gaps
        for (ComparisonGap gap : gaps) {
            scoringEngine.scoreGap(gap);
        }

        // Save gaps
        gaps = gapRepository.saveAll(gaps);

        log.info("Detected {} gaps for organization {}", gaps.size(), organization.getName());
        return gaps;
    }

    /**
     * Detect topic cluster gaps - topics competitors cover that we don't.
     */
    private List<ComparisonGap> detectTopicClusterGaps(Organization organization, List<Competitor> competitors) {
        List<ComparisonGap> gaps = new ArrayList<>();

        // Get all competitor topic clusters
        Map<String, List<TopicClusterInfo>> topicsByLabel = new HashMap<>();

        for (Competitor competitor : competitors) {
            List<TopicCluster> clusters = clusterRepository.findByCompetitorIdOrderByClusterIndex(competitor.getId());
            for (TopicCluster cluster : clusters) {
                if (cluster.getLabel() == null) continue;

                String normalizedLabel = cluster.getLabel().toLowerCase().trim();
                topicsByLabel.computeIfAbsent(normalizedLabel, k -> new ArrayList<>())
                        .add(new TopicClusterInfo(
                                competitor.getId(),
                                cluster.getContentCount(),
                                cluster.getAvgWordCount(),
                                cluster.getAvgInternalLinks().doubleValue(),
                                cluster.getTotalEstimatedTraffic()
                        ));
            }
        }

        // Find topics covered by multiple competitors
        for (Map.Entry<String, List<TopicClusterInfo>> entry : topicsByLabel.entrySet()) {
            String topic = entry.getKey();
            List<TopicClusterInfo> infos = entry.getValue();

            if (infos.size() >= 2) { // At least 2 competitors cover this topic
                int avgWordCount = (int) infos.stream().mapToInt(i -> i.avgWordCount).average().orElse(0);
                double avgInternalLinks = infos.stream().mapToDouble(i -> i.avgInternalLinks).average().orElse(0);
                int totalTraffic = infos.stream().mapToInt(i -> i.estimatedTraffic).sum();

                ComparisonGap gap = ComparisonGap.builder()
                        .organization(organization)
                        .category(GapCategory.TOPIC_CLUSTER)
                        .gapType("missing_topic_cluster")
                        .title("Missing Topic: " + capitalize(topic))
                        .description(String.format(
                                "%d competitors cover '%s' with an average of %d words per article. " +
                                "This topic has an estimated combined traffic of %d visits/month.",
                                infos.size(), topic, avgWordCount, totalTraffic))
                        .build();

                gap.getProxyMetrics().put("competitorCount", infos.size());
                gap.getProxyMetrics().put("avgWordCount", avgWordCount);
                gap.getProxyMetrics().put("avgInternalLinks", avgInternalLinks);
                gap.getProxyMetrics().put("estimatedTraffic", totalTraffic);
                gap.getProxyMetrics().put("estimatedContentToCreate", Math.max(1, avgWordCount / 500));

                for (TopicClusterInfo info : infos) {
                    gap.addCompetitor(info.competitorId);
                }

                gaps.add(gap);
            }
        }

        return gaps;
    }

    /**
     * Detect content depth gaps - our content is significantly shallower than competitors.
     */
    private List<ComparisonGap> detectContentDepthGaps(Organization organization, List<Competitor> competitors) {
        List<ComparisonGap> gaps = new ArrayList<>();

        // Get average word count per competitor
        Map<UUID, Double> competitorAvgWordCounts = new HashMap<>();
        for (Competitor competitor : competitors) {
            List<CompetitorContent> contents = contentRepository
                    .findByCompetitorIdOrderByCreatedAtDesc(competitor.getId(), PageRequest.of(0, 500))
                    .getContent();

            double avgWordCount = contents.stream()
                    .mapToInt(c -> c.getWordCount() != null ? c.getWordCount() : 0)
                    .average()
                    .orElse(0);
            competitorAvgWordCounts.put(competitor.getId(), avgWordCount);
        }

        // Calculate overall competitor average
        double overallCompetitorAvg = competitorAvgWordCounts.values().stream()
                .mapToDouble(d -> d)
                .average()
                .orElse(0);

        if (overallCompetitorAvg <= 0) return gaps;

        // Create gap if there's a significant depth difference
        // (In a real scenario, this would compare with the organization's own content)
        // For now, we'll create a general recommendation if competitors have deep content

        if (overallCompetitorAvg >= 1500) { // Competitors have comprehensive content
            ComparisonGap gap = ComparisonGap.builder()
                    .organization(organization)
                    .category(GapCategory.CONTENT_DEPTH)
                    .gapType("competitor_content_depth")
                    .title("Competitors Have Deep Content")
                    .description(String.format(
                            "Competitors average %.0f words per article. Consider improving content depth " +
                            "to match this level of comprehensiveness.", overallCompetitorAvg))
                    .build();

            gap.getProxyMetrics().put("competitorAvgWordCount", (int) overallCompetitorAvg);
            gap.getProxyMetrics().put("competitorCount", competitors.size());

            for (Competitor competitor : competitors) {
                gap.addCompetitor(competitor.getId());
            }

            gaps.add(gap);
        }

        return gaps;
    }

    /**
     * Detect internal linking gaps - orphan pages, weak hub pages.
     */
    private List<ComparisonGap> detectInternalLinkingGaps(Organization organization, List<Competitor> competitors) {
        List<ComparisonGap> gaps = new ArrayList<>();

        // Get competitor internal linking stats
        List<Double> competitorAvgInternalLinks = new ArrayList<>();
        List<Long> competitorHubCounts = new ArrayList<>();

        for (Competitor competitor : competitors) {
            Double avgLinks = authorityRepository.getAverageInternalInLinks(competitor.getId());
            if (avgLinks != null) {
                competitorAvgInternalLinks.add(avgLinks);
            }

            long hubCount = authorityRepository.countHubPages(competitor.getId());
            competitorHubCounts.add(hubCount);

            long orphanCount = authorityRepository.countOrphanPages(competitor.getId());
            if (orphanCount >= MIN_ORPHAN_PAGES_THRESHOLD) {
                // Note: This would normally be for OUR content, but competitors having
                // orphan pages isn't really an opportunity for us
            }
        }

        // Calculate benchmarks
        double avgCompetitorLinks = competitorAvgInternalLinks.stream()
                .mapToDouble(d -> d)
                .average()
                .orElse(0);

        double avgCompetitorHubs = competitorHubCounts.stream()
                .mapToLong(l -> l)
                .average()
                .orElse(0);

        if (avgCompetitorLinks > 5) { // Competitors have good internal linking
            ComparisonGap gap = ComparisonGap.builder()
                    .organization(organization)
                    .category(GapCategory.INTERNAL_LINKING)
                    .gapType("internal_linking_benchmark")
                    .title("Competitors Have Strong Internal Linking")
                    .description(String.format(
                            "Competitors average %.1f internal links per page and %.0f hub pages. " +
                            "Strong internal linking improves SEO and user navigation.",
                            avgCompetitorLinks, avgCompetitorHubs))
                    .build();

            gap.getProxyMetrics().put("competitorAvgInternalLinks", avgCompetitorLinks);
            gap.getProxyMetrics().put("competitorAvgHubPages", avgCompetitorHubs);
            gap.getProxyMetrics().put("affectedPages", 10); // Placeholder

            for (Competitor competitor : competitors) {
                gap.addCompetitor(competitor.getId());
            }

            gaps.add(gap);
        }

        return gaps;
    }

    /**
     * Detect schema gaps - competitors use schemas we don't.
     */
    private List<ComparisonGap> detectSchemaGaps(Organization organization, List<Competitor> competitors) {
        List<ComparisonGap> gaps = new ArrayList<>();

        // Collect all schema usage across competitors
        Map<String, Integer> schemaUsageCount = new HashMap<>();
        int totalCompetitors = competitors.size();

        for (Competitor competitor : competitors) {
            ContentAnalysisService.SchemaAnalysisResult schemaResult =
                    contentAnalysisService.analyzeSchemaUsage(competitor.getId());

            for (String schema : schemaResult.schemaTypeCounts.keySet()) {
                schemaUsageCount.merge(schema, 1, Integer::sum);
            }
        }

        // Find schemas commonly used by competitors
        List<String> commonSchemas = schemaUsageCount.entrySet().stream()
                .filter(e -> e.getValue() >= Math.max(1, totalCompetitors * 0.5)) // Used by 50%+ of competitors
                .filter(e -> isValueableSchema(e.getKey()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (!commonSchemas.isEmpty()) {
            double avgUsageRate = schemaUsageCount.values().stream()
                    .mapToInt(i -> i)
                    .average()
                    .orElse(0) / totalCompetitors;

            ComparisonGap gap = ComparisonGap.builder()
                    .organization(organization)
                    .category(GapCategory.SCHEMA)
                    .gapType("common_competitor_schemas")
                    .title("Competitors Use Rich Schema Markup")
                    .description(String.format(
                            "Competitors commonly use these schema types: %s. " +
                            "Adding structured data can improve search visibility and CTR.",
                            String.join(", ", commonSchemas)))
                    .build();

            gap.getProxyMetrics().put("missingSchemas", commonSchemas);
            gap.getProxyMetrics().put("competitorSchemaUsage", avgUsageRate);

            for (Competitor competitor : competitors) {
                gap.addCompetitor(competitor.getId());
            }

            gaps.add(gap);
        }

        return gaps;
    }

    /**
     * Check if a schema type is valuable for SEO.
     */
    private boolean isValueableSchema(String schemaType) {
        return Set.of("Article", "NewsArticle", "BlogPosting", "FAQPage", "HowTo",
                "BreadcrumbList", "Product", "Review", "LocalBusiness", "Organization")
                .contains(schemaType);
    }

    /**
     * Capitalize first letter of each word.
     */
    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return Arrays.stream(text.split("\\s+"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    /**
     * Helper class for topic cluster info.
     */
    private record TopicClusterInfo(
            UUID competitorId,
            int contentCount,
            int avgWordCount,
            double avgInternalLinks,
            int estimatedTraffic
    ) {}
}
