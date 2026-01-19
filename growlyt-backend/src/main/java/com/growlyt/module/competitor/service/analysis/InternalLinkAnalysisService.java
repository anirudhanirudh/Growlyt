package com.growlyt.module.competitor.service.analysis;

import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * Service for analyzing internal link structure of competitor content.
 * Builds link graph, identifies hub pages, and calculates authority scores.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class InternalLinkAnalysisService {

    private final ContentLinkRepository linkRepository;
    private final ContentLinkAuthorityRepository authorityRepository;
    private final CompetitorContentRepository contentRepository;

    // PageRank-like algorithm parameters
    private static final double DAMPING_FACTOR = 0.85;
    private static final int MAX_ITERATIONS = 50;
    private static final double CONVERGENCE_THRESHOLD = 0.0001;

    // Hub detection thresholds
    private static final int MIN_IN_LINKS_FOR_HUB = 3;
    private static final int MIN_OUT_LINKS_FOR_HUB = 3;
    private static final double HUB_AUTHORITY_PERCENTILE = 0.8;

    /**
     * Analyze internal link structure for a competitor.
     *
     * @param competitor The competitor to analyze
     * @return Analysis result
     */
    @Transactional
    public LinkAnalysisResult analyze(Competitor competitor) {
        log.info("Starting internal link analysis for competitor: {}", competitor.getDomain());

        UUID competitorId = competitor.getId();

        // Clear existing authority data
        authorityRepository.deleteByCompetitorId(competitorId);

        // Build the link graph
        LinkGraph graph = buildLinkGraph(competitorId);
        if (graph.nodeCount == 0) {
            log.warn("No content found for link analysis");
            return LinkAnalysisResult.empty();
        }

        // Calculate PageRank-like authority scores
        Map<UUID, Double> authorityScores = calculateAuthorityScores(graph);

        // Calculate HITS-like hub scores
        Map<UUID, Double> hubScores = calculateHubScores(graph);

        // Identify hub pages and orphan pages
        Set<UUID> hubPages = identifyHubPages(graph, authorityScores, hubScores);
        Set<UUID> orphanPages = findOrphanPages(graph);

        // Save authority data
        List<ContentLinkAuthority> authorities = new ArrayList<>();
        for (UUID contentId : graph.nodes) {
            ContentLinkAuthority authority = ContentLinkAuthority.builder()
                    .competitor(competitor)
                    .content(contentRepository.getReferenceById(contentId))
                    .inLinkCount(graph.inLinks.getOrDefault(contentId, Collections.emptySet()).size())
                    .outLinkCount(graph.outLinks.getOrDefault(contentId, Collections.emptySet()).size())
                    .internalInLinks(graph.inLinks.getOrDefault(contentId, Collections.emptySet()).size())
                    .internalOutLinks(graph.outLinks.getOrDefault(contentId, Collections.emptySet()).size())
                    .externalOutLinks(0) // Would need external link data
                    .authorityScore(BigDecimal.valueOf(authorityScores.getOrDefault(contentId, 0.0)))
                    .hubScore(BigDecimal.valueOf(hubScores.getOrDefault(contentId, 0.0)))
                    .isHubPage(hubPages.contains(contentId))
                    .isOrphanPage(orphanPages.contains(contentId))
                    .build();

            authorities.add(authority);
        }

        authorityRepository.saveAll(authorities);

        // Build result
        LinkAnalysisResult result = new LinkAnalysisResult();
        result.totalPages = graph.nodeCount;
        result.totalInternalLinks = graph.totalLinks;
        result.hubPageCount = hubPages.size();
        result.orphanPageCount = orphanPages.size();
        result.avgInternalLinks = graph.nodeCount > 0 ?
                (double) graph.totalLinks / graph.nodeCount : 0;
        result.hubPageIds = new ArrayList<>(hubPages);
        result.orphanPageIds = new ArrayList<>(orphanPages);

        log.info("Link analysis complete for {}: {} pages, {} links, {} hubs, {} orphans",
                competitor.getDomain(), result.totalPages, result.totalInternalLinks,
                result.hubPageCount, result.orphanPageCount);

        return result;
    }

    /**
     * Build the internal link graph.
     */
    private LinkGraph buildLinkGraph(UUID competitorId) {
        LinkGraph graph = new LinkGraph();

        // Get all internal links
        List<ContentLink> links = linkRepository.findInternalLinks(competitorId);

        for (ContentLink link : links) {
            UUID sourceId = link.getSourceContent().getId();
            UUID targetId = link.getTargetContent() != null ?
                    link.getTargetContent().getId() : null;

            if (targetId == null) continue;

            graph.nodes.add(sourceId);
            graph.nodes.add(targetId);

            graph.outLinks.computeIfAbsent(sourceId, k -> new HashSet<>()).add(targetId);
            graph.inLinks.computeIfAbsent(targetId, k -> new HashSet<>()).add(sourceId);
            graph.totalLinks++;
        }

        graph.nodeCount = graph.nodes.size();
        return graph;
    }

    /**
     * Calculate PageRank-like authority scores.
     */
    private Map<UUID, Double> calculateAuthorityScores(LinkGraph graph) {
        Map<UUID, Double> scores = new HashMap<>();
        double initialScore = 1.0 / graph.nodeCount;

        // Initialize scores
        for (UUID node : graph.nodes) {
            scores.put(node, initialScore);
        }

        // Iterate until convergence
        for (int iter = 0; iter < MAX_ITERATIONS; iter++) {
            Map<UUID, Double> newScores = new HashMap<>();
            double maxDiff = 0;

            for (UUID node : graph.nodes) {
                double score = (1 - DAMPING_FACTOR) / graph.nodeCount;

                Set<UUID> incomingNodes = graph.inLinks.getOrDefault(node, Collections.emptySet());
                for (UUID incoming : incomingNodes) {
                    int outCount = graph.outLinks.getOrDefault(incoming, Collections.emptySet()).size();
                    if (outCount > 0) {
                        score += DAMPING_FACTOR * scores.get(incoming) / outCount;
                    }
                }

                newScores.put(node, score);
                maxDiff = Math.max(maxDiff, Math.abs(score - scores.get(node)));
            }

            scores = newScores;

            if (maxDiff < CONVERGENCE_THRESHOLD) {
                log.debug("Authority scores converged after {} iterations", iter);
                break;
            }
        }

        // Normalize scores
        double maxScore = scores.values().stream().mapToDouble(d -> d).max().orElse(1);
        for (UUID node : graph.nodes) {
            scores.put(node, scores.get(node) / maxScore);
        }

        return scores;
    }

    /**
     * Calculate HITS-like hub scores (based on out-link quality).
     */
    private Map<UUID, Double> calculateHubScores(LinkGraph graph) {
        Map<UUID, Double> hubScores = new HashMap<>();
        Map<UUID, Double> authScores = new HashMap<>();

        // Initialize
        for (UUID node : graph.nodes) {
            hubScores.put(node, 1.0);
            authScores.put(node, 1.0);
        }

        // Iterate
        for (int iter = 0; iter < MAX_ITERATIONS; iter++) {
            // Update authority scores
            for (UUID node : graph.nodes) {
                double auth = 0;
                for (UUID incoming : graph.inLinks.getOrDefault(node, Collections.emptySet())) {
                    auth += hubScores.get(incoming);
                }
                authScores.put(node, auth);
            }

            // Update hub scores
            for (UUID node : graph.nodes) {
                double hub = 0;
                for (UUID outgoing : graph.outLinks.getOrDefault(node, Collections.emptySet())) {
                    hub += authScores.get(outgoing);
                }
                hubScores.put(node, hub);
            }

            // Normalize
            double hubNorm = Math.sqrt(hubScores.values().stream().mapToDouble(d -> d * d).sum());
            double authNorm = Math.sqrt(authScores.values().stream().mapToDouble(d -> d * d).sum());

            if (hubNorm > 0) {
                for (UUID node : graph.nodes) {
                    hubScores.put(node, hubScores.get(node) / hubNorm);
                }
            }
            if (authNorm > 0) {
                for (UUID node : graph.nodes) {
                    authScores.put(node, authScores.get(node) / authNorm);
                }
            }
        }

        return hubScores;
    }

    /**
     * Identify hub pages (high in-links AND out-links).
     */
    private Set<UUID> identifyHubPages(LinkGraph graph, Map<UUID, Double> authorityScores,
            Map<UUID, Double> hubScores) {
        Set<UUID> hubs = new HashSet<>();

        // Calculate thresholds
        List<Double> authValues = new ArrayList<>(authorityScores.values());
        Collections.sort(authValues);
        double authThreshold = authValues.isEmpty() ? 0 :
                authValues.get((int) (authValues.size() * HUB_AUTHORITY_PERCENTILE));

        List<Double> hubValues = new ArrayList<>(hubScores.values());
        Collections.sort(hubValues);
        double hubThreshold = hubValues.isEmpty() ? 0 :
                hubValues.get((int) (hubValues.size() * HUB_AUTHORITY_PERCENTILE));

        for (UUID node : graph.nodes) {
            int inCount = graph.inLinks.getOrDefault(node, Collections.emptySet()).size();
            int outCount = graph.outLinks.getOrDefault(node, Collections.emptySet()).size();

            boolean hasEnoughLinks = inCount >= MIN_IN_LINKS_FOR_HUB && outCount >= MIN_OUT_LINKS_FOR_HUB;
            boolean hasHighScores = authorityScores.getOrDefault(node, 0.0) >= authThreshold ||
                    hubScores.getOrDefault(node, 0.0) >= hubThreshold;

            if (hasEnoughLinks && hasHighScores) {
                hubs.add(node);
            }
        }

        return hubs;
    }

    /**
     * Find orphan pages (no internal in-links).
     */
    private Set<UUID> findOrphanPages(LinkGraph graph) {
        Set<UUID> orphans = new HashSet<>();

        for (UUID node : graph.nodes) {
            if (!graph.inLinks.containsKey(node) ||
                graph.inLinks.get(node).isEmpty()) {
                orphans.add(node);
            }
        }

        return orphans;
    }

    /**
     * Get link analysis statistics for a competitor.
     */
    public LinkAnalysisStats getStats(UUID competitorId) {
        LinkAnalysisStats stats = new LinkAnalysisStats();

        stats.totalPages = contentRepository.countByCompetitorId(competitorId);
        stats.totalInternalLinks = linkRepository.countInternalLinksByCompetitorId(competitorId);
        stats.orphanPageCount = authorityRepository.countOrphanPages(competitorId);
        stats.hubPageCount = authorityRepository.countHubPages(competitorId);

        Double avgAuthority = authorityRepository.getAverageAuthorityScore(competitorId);
        stats.avgAuthorityScore = avgAuthority != null ? avgAuthority : 0;

        Double avgInLinks = authorityRepository.getAverageInternalInLinks(competitorId);
        stats.avgInternalLinks = avgInLinks != null ? avgInLinks : 0;

        return stats;
    }

    /**
     * Internal link graph representation.
     */
    private static class LinkGraph {
        Set<UUID> nodes = new HashSet<>();
        Map<UUID, Set<UUID>> outLinks = new HashMap<>();
        Map<UUID, Set<UUID>> inLinks = new HashMap<>();
        int nodeCount = 0;
        int totalLinks = 0;
    }

    /**
     * Link analysis result.
     */
    public static class LinkAnalysisResult {
        public int totalPages;
        public int totalInternalLinks;
        public int hubPageCount;
        public int orphanPageCount;
        public double avgInternalLinks;
        public List<UUID> hubPageIds;
        public List<UUID> orphanPageIds;

        public static LinkAnalysisResult empty() {
            LinkAnalysisResult result = new LinkAnalysisResult();
            result.hubPageIds = Collections.emptyList();
            result.orphanPageIds = Collections.emptyList();
            return result;
        }
    }

    /**
     * Link analysis statistics.
     */
    public static class LinkAnalysisStats {
        public long totalPages;
        public long totalInternalLinks;
        public long orphanPageCount;
        public long hubPageCount;
        public double avgAuthorityScore;
        public double avgInternalLinks;
    }
}
