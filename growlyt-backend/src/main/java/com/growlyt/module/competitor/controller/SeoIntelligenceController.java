package com.growlyt.module.competitor.controller;

import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.competitor.service.analysis.*;
import com.growlyt.module.competitor.service.crawler.*;
import com.growlyt.module.competitor.service.gap.*;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller for SEO Intelligence System operations.
 * Provides endpoints for crawling, content analysis, gap detection, and roadmap generation.
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "SEO Intelligence", description = "APIs for open-source competitor SEO analysis")
public class SeoIntelligenceController {

    private final CompetitorCrawlOrchestratorService crawlOrchestrator;
    private final ContentAnalysisService contentAnalysisService;
    private final TopicClusteringService topicClusteringService;
    private final InternalLinkAnalysisService linkAnalysisService;
    private final FreshnessAnalysisService freshnessAnalysisService;
    private final GapDetectionService gapDetectionService;
    private final SeoRoadmapService roadmapService;

    private final CompetitorRepository competitorRepository;
    private final CompetitorCrawlJobRepository crawlJobRepository;
    private final TopicClusterRepository topicClusterRepository;
    private final ContentLinkAuthorityRepository authorityRepository;
    private final ComparisonGapRepository gapRepository;
    private final SeoRoadmapRepository roadmapRepository;
    private final OrganizationRepository organizationRepository;
    private final UserService userService;

    // ==================== Crawl Endpoints ====================

    @PostMapping("/competitors/{competitorId}/crawl")
    @Operation(summary = "Start competitor crawl", description = "Start a new crawl job for a competitor")
    public ResponseEntity<CrawlJobResponse> startCrawl(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @Valid @RequestBody(required = false) CrawlJobRequest request) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Map<String, Object> options = new HashMap<>();
        if (request != null) {
            if (request.getMaxPages() != null) {
                options.put("maxPages", request.getMaxPages());
            }
            if (request.getRespectRobotsTxt() != null) {
                options.put("respectRobotsTxt", request.getRespectRobotsTxt());
            }
            if (request.getCrawlDelayMs() != null) {
                options.put("crawlDelayMs", request.getCrawlDelayMs());
            }
            if (request.getForceFresh() != null) {
                options.put("forceFresh", request.getForceFresh());
            }
            if (request.getRunAnalysis() != null) {
                options.put("runAnalysis", request.getRunAnalysis());
            }
        }

        CompetitorCrawlJob job = crawlOrchestrator.startCrawl(competitorId, options);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapToCrawlJobResponse(job));
    }

    @GetMapping("/competitors/{competitorId}/crawl-status")
    @Operation(summary = "Get crawl status", description = "Get the status of the most recent crawl job")
    public ResponseEntity<CrawlJobResponse> getCrawlStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Optional<CompetitorCrawlJob> job = crawlJobRepository
                .findFirstByCompetitorIdOrderByCreatedAtDesc(competitorId);

        if (job.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapToCrawlJobResponse(job.get()));
    }

    @GetMapping("/competitors/{competitorId}/crawl-history")
    @Operation(summary = "Get crawl history", description = "Get the crawl job history for a competitor")
    public ResponseEntity<List<CrawlJobResponse>> getCrawlHistory(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @RequestParam(defaultValue = "10") int limit) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        List<CompetitorCrawlJob> jobs = crawlJobRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitorId);

        List<CrawlJobResponse> responses = jobs.stream()
                .limit(limit)
                .map(this::mapToCrawlJobResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/competitors/{competitorId}/crawl/{jobId}/cancel")
    @Operation(summary = "Cancel crawl job", description = "Cancel a running crawl job")
    public ResponseEntity<Void> cancelCrawl(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId,
            @PathVariable UUID jobId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);
        crawlOrchestrator.cancelCrawl(jobId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Topic Cluster Endpoints ====================

    @GetMapping("/competitors/{competitorId}/topic-clusters")
    @Operation(summary = "Get topic clusters", description = "Get topic clusters identified for a competitor")
    public ResponseEntity<List<TopicClusterResponse>> getTopicClusters(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        List<TopicCluster> clusters = topicClusterRepository
                .findByCompetitorIdOrderByClusterIndex(competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();

        List<TopicClusterResponse> responses = clusters.stream()
                .map(cluster -> mapToTopicClusterResponse(cluster, competitor))
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/competitors/{competitorId}/topic-clusters/refresh")
    @Operation(summary = "Refresh topic clusters", description = "Re-analyze and update topic clusters")
    public ResponseEntity<Void> refreshTopicClusters(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();
        topicClusteringService.clusterContent(competitor);

        return ResponseEntity.accepted().build();
    }

    // ==================== Link Analysis Endpoints ====================

    @GetMapping("/competitors/{competitorId}/link-analysis")
    @Operation(summary = "Get link analysis", description = "Get internal link analysis for a competitor")
    public ResponseEntity<LinkAnalysisResponse> getLinkAnalysis(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();
        InternalLinkAnalysisService.LinkAnalysisStats stats = linkAnalysisService.getStats(competitorId);

        LinkAnalysisResponse response = LinkAnalysisResponse.builder()
                .competitorId(competitorId)
                .competitorName(competitor.getName())
                .totalPages((int) stats.totalPages)
                .totalInternalLinks((int) stats.totalInternalLinks)
                .avgInternalLinksPerPage(stats.avgInternalLinks)
                .hubPageCount((int) stats.hubPageCount)
                .orphanPageCount((int) stats.orphanPageCount)
                .hubPages(getTopHubPages(competitorId))
                .orphanPages(getOrphanPages(competitorId))
                .authorityDistribution(getAuthorityDistribution(competitorId))
                .analyzedAt(Instant.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/competitors/{competitorId}/link-analysis/refresh")
    @Operation(summary = "Refresh link analysis", description = "Re-analyze internal link structure")
    public ResponseEntity<Void> refreshLinkAnalysis(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();
        linkAnalysisService.analyze(competitor);

        return ResponseEntity.accepted().build();
    }

    // ==================== Intent Analysis Endpoints ====================

    @GetMapping("/competitors/{competitorId}/intent-analysis")
    @Operation(summary = "Get intent analysis", description = "Get search intent and content format analysis")
    public ResponseEntity<IntentAnalysisResponse> getIntentAnalysis(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();

        Map<String, Integer> intentDist = contentAnalysisService.getSearchIntentDistribution(competitorId);
        Map<String, Integer> formatDist = contentAnalysisService.getContentFormatDistribution(competitorId);
        Map<String, Integer> patterns = contentAnalysisService.getWinningPatterns(competitorId);

        // Convert to enum maps
        Map<SearchIntent, Integer> intentMap = new HashMap<>();
        intentDist.forEach((k, v) -> {
            try {
                intentMap.put(SearchIntent.valueOf(k), v);
            } catch (IllegalArgumentException ignored) {}
        });

        Map<ContentFormat, Integer> formatMap = new HashMap<>();
        formatDist.forEach((k, v) -> {
            try {
                formatMap.put(ContentFormat.valueOf(k), v);
            } catch (IllegalArgumentException ignored) {}
        });

        // Find dominant values
        SearchIntent dominantIntent = intentMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        ContentFormat dominantFormat = formatMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        int totalContent = intentMap.values().stream().mapToInt(Integer::intValue).sum();

        // Build winning patterns list
        List<IntentAnalysisResponse.WinningPatternInfo> patternInfos = patterns.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(10)
                .map(e -> IntentAnalysisResponse.WinningPatternInfo.builder()
                        .pattern(e.getKey())
                        .occurrences(e.getValue())
                        .percentage(totalContent > 0 ? (double) e.getValue() / totalContent * 100 : 0)
                        .description(getPatternDescription(e.getKey()))
                        .build())
                .toList();

        IntentAnalysisResponse response = IntentAnalysisResponse.builder()
                .competitorId(competitorId)
                .competitorName(competitor.getName())
                .intentDistribution(intentMap)
                .dominantIntent(dominantIntent)
                .dominantIntentPercentage(dominantIntent != null && totalContent > 0
                        ? (double) intentMap.get(dominantIntent) / totalContent * 100 : 0)
                .formatDistribution(formatMap)
                .dominantFormat(dominantFormat)
                .dominantFormatPercentage(dominantFormat != null && totalContent > 0
                        ? (double) formatMap.get(dominantFormat) / totalContent * 100 : 0)
                .topWinningPatterns(patternInfos)
                .totalContentAnalyzed(totalContent)
                .analyzedAt(Instant.now())
                .build();

        return ResponseEntity.ok(response);
    }

    // ==================== Freshness Analysis Endpoints ====================

    @GetMapping("/competitors/{competitorId}/freshness-analysis")
    @Operation(summary = "Get freshness analysis", description = "Get publishing cadence and freshness analysis")
    public ResponseEntity<FreshnessAnalysisResponse> getFreshnessAnalysis(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();
        ContentFreshnessAnalysis analysis = freshnessAnalysisService.analyze(competitor);

        // Calculate days analyzed from period
        int daysAnalyzed = analysis.getPeriodStart() != null && analysis.getPeriodEnd() != null
                ? (int) java.time.temporal.ChronoUnit.DAYS.between(analysis.getPeriodStart(), analysis.getPeriodEnd()) + 1
                : 0;

        FreshnessAnalysisResponse response = FreshnessAnalysisResponse.builder()
                .competitorId(competitorId)
                .competitorName(competitor.getName())
                .postsPerWeek(analysis.getPostsPerWeek().doubleValue())
                .postsPerMonth(analysis.getPostsPerMonth().doubleValue())
                .velocityTrend(analysis.getVelocityTrend())
                .consistencyScore(analysis.getConsistencyScore())
                .daysAnalyzed(daysAnalyzed)
                .totalPostsInWindow(analysis.getPostsThisPeriod() != null ? analysis.getPostsThisPeriod() : 0)
                .lastPublishDate(null) // Not tracked in entity
                .daysSinceLastPost(0) // Not tracked in entity
                .avgContentAgeMonths(0) // Not tracked in entity
                .publishDayDistribution(analysis.getPublishDayDistribution())
                .recommendedCadence(getRecommendedCadence(analysis))
                .analyzedAt(analysis.getCreatedAt())
                .build();

        return ResponseEntity.ok(response);
    }

    // ==================== Full Content Analysis Endpoints ====================

    @GetMapping("/competitors/{competitorId}/content-analysis")
    @Operation(summary = "Get content analysis", description = "Get comprehensive content analysis results")
    public ResponseEntity<ContentAnalysisResponse> getContentAnalysis(
            @PathVariable UUID organizationId,
            @PathVariable UUID competitorId) {

        verifyCompetitorBelongsToOrg(organizationId, competitorId);

        ContentAnalysisService.ContentAnalysisResult result =
                contentAnalysisService.analyzeCompetitor(competitorId);

        Competitor competitor = competitorRepository.findById(competitorId).orElseThrow();

        ContentAnalysisResponse response = ContentAnalysisResponse.builder()
                .competitorId(competitorId)
                .competitorName(competitor.getName())
                .success(result.success)
                .error(result.error)
                .topicClusters(result.topicClusters)
                .pillarTopics(result.pillarTopics)
                .hubPages(result.hubPages)
                .orphanPages(result.orphanPages)
                .avgInternalLinks(result.avgInternalLinks)
                .postsPerWeek(result.postsPerWeek)
                .velocityTrend(result.velocityTrend)
                .consistencyScore(result.consistencyScore)
                .schemaUsage(mapSchemaUsage(result.schemaUsage))
                .formatDistribution(result.formatDistribution)
                .intentDistribution(result.intentDistribution)
                .analyzedAt(result.analyzedAt)
                .build();

        return ResponseEntity.ok(response);
    }

    // ==================== Gap Analysis Endpoints ====================

    @GetMapping("/gaps")
    @Operation(summary = "Get all gaps", description = "Get all identified SEO gaps for the organization")
    public ResponseEntity<Page<ComparisonGapResponse>> getGaps(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) GapCategory category,
            @RequestParam(required = false) RoadmapCategory roadmapCategory,
            @RequestParam(required = false) GapStatus status,
            @RequestParam(required = false) Integer minPriorityScore,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ComparisonGap> gaps;

        if (category != null) {
            gaps = gapRepository.findByOrganizationIdAndCategory(organizationId, category, pageable);
        } else if (roadmapCategory != null) {
            List<ComparisonGap> gapList = gapRepository.findByOrganizationIdAndRoadmapCategoryOrderByPriorityScoreDesc(organizationId, roadmapCategory);
            gaps = new PageImpl<>(gapList, pageable, gapList.size());
        } else if (status != null) {
            List<ComparisonGap> gapList = gapRepository.findByOrganizationIdAndStatusOrderByPriorityScoreDesc(organizationId, status);
            gaps = new PageImpl<>(gapList, pageable, gapList.size());
        } else {
            gaps = gapRepository.findByOrganizationIdOrderByPriorityScoreDesc(organizationId, pageable);
        }

        Page<ComparisonGapResponse> responses = gaps.map(this::mapToComparisonGapResponse);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/gaps/quick-wins")
    @Operation(summary = "Get quick wins", description = "Get high-priority, low-effort gaps")
    public ResponseEntity<List<ComparisonGapResponse>> getQuickWins(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {

        List<ComparisonGap> gaps = roadmapService.getQuickWins(organizationId);

        List<ComparisonGapResponse> responses = gaps.stream()
                .limit(limit)
                .map(this::mapToComparisonGapResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/gaps/top-priority")
    @Operation(summary = "Get top priority gaps", description = "Get the highest priority gaps")
    public ResponseEntity<List<ComparisonGapResponse>> getTopPriorityGaps(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "10") int limit) {

        List<ComparisonGap> gaps = roadmapService.getTopPriorityGaps(organizationId, limit);

        List<ComparisonGapResponse> responses = gaps.stream()
                .map(this::mapToComparisonGapResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/gaps/{gapId}/status")
    @Operation(summary = "Update gap status", description = "Update the status of a gap")
    public ResponseEntity<ComparisonGapResponse> updateGapStatus(
            @PathVariable UUID organizationId,
            @PathVariable UUID gapId,
            @RequestParam GapStatus status) {

        ComparisonGap gap = gapRepository.findById(gapId)
                .orElseThrow(() -> new IllegalArgumentException("Gap not found: " + gapId));

        if (!gap.getOrganization().getId().equals(organizationId)) {
            return ResponseEntity.notFound().build();
        }

        gap.updateStatus(status);
        gap = gapRepository.save(gap);

        return ResponseEntity.ok(mapToComparisonGapResponse(gap));
    }

    @PostMapping("/comparison/refresh")
    @Operation(summary = "Refresh gap analysis", description = "Re-analyze gaps across all competitors")
    public ResponseEntity<Void> refreshComparison(
            @PathVariable UUID organizationId) {

        var org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        gapDetectionService.detectAllGaps(org);

        return ResponseEntity.accepted().build();
    }

    // ==================== Roadmap Endpoints ====================

    @GetMapping("/roadmap")
    @Operation(summary = "Get current roadmap", description = "Get the active SEO roadmap for the organization")
    public ResponseEntity<SeoRoadmapResponse> getCurrentRoadmap(
            @PathVariable UUID organizationId) {

        Optional<SeoRoadmap> roadmap = roadmapService.getActiveRoadmap(organizationId);

        if (roadmap.isEmpty()) {
            roadmap = roadmapService.getLatestRoadmap(organizationId);
        }

        if (roadmap.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapToSeoRoadmapResponse(roadmap.get()));
    }

    @PostMapping("/roadmap/generate")
    @Operation(summary = "Generate new roadmap", description = "Generate a new SEO roadmap based on current gaps")
    public ResponseEntity<SeoRoadmapResponse> generateRoadmap(
            @PathVariable UUID organizationId) {

        SeoRoadmap roadmap = roadmapService.generateRoadmap(organizationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToSeoRoadmapResponse(roadmap));
    }

    @PostMapping("/roadmap/{roadmapId}/activate")
    @Operation(summary = "Activate roadmap", description = "Activate a roadmap and archive existing active roadmap")
    public ResponseEntity<SeoRoadmapResponse> activateRoadmap(
            @PathVariable UUID organizationId,
            @PathVariable UUID roadmapId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        SeoRoadmap roadmap = roadmapService.activateRoadmap(roadmapId, user);
        return ResponseEntity.ok(mapToSeoRoadmapResponse(roadmap));
    }

    @PostMapping("/roadmap/{roadmapId}/items/{gapId}/complete")
    @Operation(summary = "Complete roadmap item", description = "Mark a roadmap item as completed")
    public ResponseEntity<SeoRoadmapResponse> completeRoadmapItem(
            @PathVariable UUID organizationId,
            @PathVariable UUID roadmapId,
            @PathVariable UUID gapId) {

        SeoRoadmap roadmap = roadmapService.markItemCompleted(roadmapId, gapId);
        return ResponseEntity.ok(mapToSeoRoadmapResponse(roadmap));
    }

    @PostMapping("/roadmap/refresh")
    @Operation(summary = "Refresh roadmap", description = "Archive current roadmap and generate a new one")
    public ResponseEntity<SeoRoadmapResponse> refreshRoadmap(
            @PathVariable UUID organizationId) {

        SeoRoadmap roadmap = roadmapService.refreshRoadmap(organizationId);
        return ResponseEntity.ok(mapToSeoRoadmapResponse(roadmap));
    }

    @GetMapping("/roadmap/stats")
    @Operation(summary = "Get roadmap stats", description = "Get statistics for the current roadmap")
    public ResponseEntity<SeoRoadmapService.RoadmapStats> getRoadmapStats(
            @PathVariable UUID organizationId) {

        SeoRoadmapService.RoadmapStats stats = roadmapService.getStats(organizationId);
        return ResponseEntity.ok(stats);
    }

    // ==================== Helper Methods ====================

    private void verifyCompetitorBelongsToOrg(UUID organizationId, UUID competitorId) {
        Competitor competitor = competitorRepository.findById(competitorId)
                .orElseThrow(() -> new IllegalArgumentException("Competitor not found: " + competitorId));

        if (!competitor.getOrganization().getId().equals(organizationId)) {
            throw new IllegalArgumentException("Competitor does not belong to organization");
        }
    }

    private CrawlJobResponse mapToCrawlJobResponse(CompetitorCrawlJob job) {
        Competitor competitor = job.getCompetitor();

        double progress = 0;
        if (job.getUrlsDiscovered() > 0) {
            progress = (double) job.getUrlsCrawled() / job.getUrlsDiscovered() * 100;
        }

        Long durationSeconds = null;
        if (job.getStartedAt() != null) {
            Instant end = job.getCompletedAt() != null ? job.getCompletedAt() : Instant.now();
            durationSeconds = Duration.between(job.getStartedAt(), end).getSeconds();
        }

        CrawlJobResponse.RobotsInfo robotsInfo = null;
        if (job.getRobotsInfo() != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> ri = job.getRobotsInfo();
            robotsInfo = CrawlJobResponse.RobotsInfo.builder()
                    .robotsTxtFound(Boolean.TRUE.equals(ri.get("robotsTxtFound")))
                    .sitemapCount(ri.get("sitemapCount") instanceof Number n ? n.intValue() : 0)
                    .disallowedPaths(ri.get("disallowedPaths") instanceof Number n ? n.intValue() : 0)
                    .crawlDelayMs(ri.get("crawlDelayMs") instanceof Number n ? n.intValue() : null)
                    .sitemapUrls(ri.get("sitemapUrls") instanceof List<?> l ? l.stream()
                            .map(Object::toString).toList() : null)
                    .build();
        }

        return CrawlJobResponse.builder()
                .id(job.getId())
                .competitorId(competitor.getId())
                .competitorName(competitor.getName())
                .competitorDomain(competitor.getDomain())
                .status(job.getStatus())
                .urlsDiscovered(job.getUrlsDiscovered())
                .urlsCrawled(job.getUrlsCrawled())
                .urlsFailed(job.getUrlsFailed())
                .contentItemsCreated(job.getContentItemsCreated())
                .progressPercentage(progress)
                .robotsInfo(robotsInfo)
                .options(job.getOptions())
                .errors(job.getErrors() != null ? job.getErrors().stream()
                        .map(e -> e.getOrDefault("message", e.toString()).toString())
                        .toList() : null)
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .createdAt(job.getCreatedAt())
                .durationSeconds(durationSeconds)
                .build();
    }

    private TopicClusterResponse mapToTopicClusterResponse(TopicCluster cluster, Competitor competitor) {
        return TopicClusterResponse.builder()
                .id(cluster.getId())
                .competitorId(competitor.getId())
                .competitorName(competitor.getName())
                .clusterIndex(cluster.getClusterIndex())
                .label(cluster.getLabel())
                .topKeywords(cluster.getTopKeywords())
                .contentCount(cluster.getContentCount())
                .totalEstimatedTraffic(cluster.getTotalEstimatedTraffic())
                .avgWordCount(cluster.getAvgWordCount())
                .avgInternalLinks(cluster.getAvgInternalLinks().intValue())
                .isPillarTopic(cluster.getIsPillarTopic())
                .depthScore(cluster.getDepthScore())
                .createdAt(cluster.getCreatedAt())
                .build();
    }

    private ComparisonGapResponse mapToComparisonGapResponse(ComparisonGap gap) {
        List<String> competitorNames = new ArrayList<>();
        if (gap.getCompetitorIds() != null) {
            for (UUID cid : gap.getCompetitorIds()) {
                competitorRepository.findById(cid).ifPresent(c -> competitorNames.add(c.getName()));
            }
        }

        ComparisonGapResponse.RecommendationSummary recSummary = null;
        if (gap.getRecommendation() != null) {
            recSummary = ComparisonGapResponse.RecommendationSummary.builder()
                    .id(gap.getRecommendation().getId())
                    .title(gap.getRecommendation().getTitle())
                    .actionItems(gap.getRecommendation().getActionItems())
                    .build();
        }

        return ComparisonGapResponse.builder()
                .id(gap.getId())
                .organizationId(gap.getOrganization().getId())
                .category(gap.getCategory())
                .gapType(gap.getGapType())
                .roadmapCategory(gap.getRoadmapCategory())
                .status(gap.getStatus())
                .title(gap.getTitle())
                .description(gap.getDescription())
                .opportunityScore(gap.getOpportunityScore())
                .effortScore(gap.getEffortScore())
                .priorityScore(gap.getPriorityScore())
                .estimatedTrafficGain(gap.getEstimatedTrafficGain())
                .estimatedTimeWeeks(gap.getEstimatedTimeWeeks())
                .competitorIds(gap.getCompetitorIds())
                .competitorNames(competitorNames)
                .proxyMetrics(gap.getProxyMetrics())
                .recommendation(recSummary)
                .identifiedAt(gap.getIdentifiedAt())
                .build();
    }

    private SeoRoadmapResponse mapToSeoRoadmapResponse(SeoRoadmap roadmap) {
        SeoRoadmapService.RoadmapDetails details = roadmapService.getRoadmapDetails(roadmap.getId());

        return SeoRoadmapResponse.builder()
                .id(roadmap.getId())
                .organizationId(roadmap.getOrganization().getId())
                .title(roadmap.getTitle())
                .executiveSummary(roadmap.getExecutiveSummary())
                .status(roadmap.getStatus())
                .quickWins(mapRoadmapItems(details.quickWinGaps))
                .midTermItems(mapRoadmapItems(details.midTermGaps))
                .longTermItems(mapRoadmapItems(details.longTermGaps))
                .totalGapsIdentified(roadmap.getTotalGapsIdentified())
                .quickWinsCount(roadmap.getQuickWinsCount())
                .midTermCount(roadmap.getMidTermCount())
                .longTermCount(roadmap.getLongTermCount())
                .completedItems(roadmap.getCompletedItems())
                .completionPercentage(roadmap.getCompletionPercentage())
                .totalEstimatedTrafficGain(roadmap.getTotalEstimatedTrafficGain())
                .gapsByCategory(details.gapsByCategory)
                .approvedByName(roadmap.getApprovedBy() != null ? roadmap.getApprovedBy().getFullName() : null)
                .approvedAt(roadmap.getApprovedAt())
                .generatedAt(roadmap.getGeneratedAt())
                .activatedAt(roadmap.getApprovedAt()) // Use approvedAt as activatedAt
                .build();
    }

    private List<SeoRoadmapResponse.RoadmapItemResponse> mapRoadmapItems(List<ComparisonGap> gaps) {
        if (gaps == null) return Collections.emptyList();

        return gaps.stream()
                .map(gap -> SeoRoadmapResponse.RoadmapItemResponse.builder()
                        .gapId(gap.getId())
                        .category(gap.getCategory())
                        .title(gap.getTitle())
                        .description(gap.getDescription())
                        .priorityScore(gap.getPriorityScore())
                        .effortScore(gap.getEffortScore())
                        .estimatedTrafficGain(gap.getEstimatedTrafficGain())
                        .estimatedTimeWeeks(gap.getEstimatedTimeWeeks())
                        .actionItems(gap.getRecommendation() != null
                                ? gap.getRecommendation().getActionItems() : null)
                        .status(gap.getStatus().name())
                        .build())
                .toList();
    }

    private List<LinkAnalysisResponse.HubPageInfo> getTopHubPages(UUID competitorId) {
        return authorityRepository.findTopHubPages(competitorId,
                        org.springframework.data.domain.PageRequest.of(0, 10))
                .stream()
                .map(auth -> LinkAnalysisResponse.HubPageInfo.builder()
                        .contentId(auth.getContent().getId())
                        .title(auth.getContent().getTitle())
                        .url(auth.getContent().getUrl())
                        .inLinkCount(auth.getInLinkCount())
                        .outLinkCount(auth.getOutLinkCount())
                        .authorityScore(auth.getAuthorityScore().doubleValue())
                        .hubScore(auth.getHubScore().doubleValue())
                        .build())
                .toList();
    }

    private List<LinkAnalysisResponse.OrphanPageInfo> getOrphanPages(UUID competitorId) {
        return authorityRepository.findOrphanPages(competitorId,
                        org.springframework.data.domain.PageRequest.of(0, 20))
                .stream()
                .map(auth -> LinkAnalysisResponse.OrphanPageInfo.builder()
                        .contentId(auth.getContent().getId())
                        .title(auth.getContent().getTitle())
                        .url(auth.getContent().getUrl())
                        .wordCount(auth.getContent().getWordCount() != null
                                ? auth.getContent().getWordCount() : 0)
                        .build())
                .toList();
    }

    private LinkAnalysisResponse.AuthorityDistribution getAuthorityDistribution(UUID competitorId) {
        long high = authorityRepository.countByCompetitorIdAndAuthorityScoreGreaterThanEqual(
                competitorId, java.math.BigDecimal.valueOf(0.7));
        long medium = authorityRepository.countByCompetitorIdAndAuthorityScoreBetween(
                competitorId, java.math.BigDecimal.valueOf(0.3), java.math.BigDecimal.valueOf(0.7));
        long low = authorityRepository.countByCompetitorIdAndAuthorityScoreLessThan(
                competitorId, java.math.BigDecimal.valueOf(0.3));

        return LinkAnalysisResponse.AuthorityDistribution.builder()
                .highAuthority((int) high)
                .mediumAuthority((int) medium)
                .lowAuthority((int) low)
                .build();
    }

    private ContentAnalysisResponse.SchemaUsageInfo mapSchemaUsage(
            ContentAnalysisService.SchemaAnalysisResult result) {
        if (result == null) return null;

        return ContentAnalysisResponse.SchemaUsageInfo.builder()
                .totalPages(result.totalPages)
                .pagesWithSchema(result.pagesWithSchema)
                .schemaUsageRate(result.schemaUsageRate)
                .topSchemas(result.topSchemas)
                .hasFaqSchema(result.hasFaqSchema)
                .hasHowToSchema(result.hasHowToSchema)
                .hasArticleSchema(result.hasArticleSchema)
                .hasBreadcrumbSchema(result.hasBreadcrumbSchema)
                .hasProductSchema(result.hasProductSchema)
                .build();
    }

    private String getPatternDescription(String pattern) {
        return switch (pattern) {
            case "X_VS_Y_COMPARISON" -> "Direct comparison content (e.g., 'Tool A vs Tool B')";
            case "BEST_ROUNDUP" -> "Best-of roundup lists (e.g., 'Best CRM Software 2024')";
            case "ALTERNATIVES_TO" -> "Alternative suggestions (e.g., 'Top Alternatives to Slack')";
            case "HOW_TO_GUIDE" -> "Step-by-step how-to guides";
            case "ULTIMATE_GUIDE" -> "Comprehensive ultimate/complete guides";
            case "LISTICLE" -> "Numbered list articles";
            case "CASE_STUDY" -> "Case study or success story content";
            case "TUTORIAL" -> "Tutorial or walkthrough content";
            default -> pattern.replace("_", " ").toLowerCase();
        };
    }

    private String getRecommendedCadence(ContentFreshnessAnalysis analysis) {
        double postsPerWeek = analysis.getPostsPerWeek().doubleValue();

        if (postsPerWeek >= 5) {
            return "Daily publishing (competitors publish 5+ times/week)";
        } else if (postsPerWeek >= 3) {
            return "3-5 posts per week to match competitor cadence";
        } else if (postsPerWeek >= 1) {
            return "1-3 posts per week to match competitor cadence";
        } else {
            return "Weekly publishing to stay competitive";
        }
    }
}
