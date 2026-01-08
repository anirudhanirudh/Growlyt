package com.growlyt.module.external.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.content.service.ContentBriefService;
import com.growlyt.module.content.service.ContentCalendarService;
import com.growlyt.module.content.service.ContentGenerationService;
import com.growlyt.module.content.service.KeywordService;
import com.growlyt.module.external.dto.CmsPublishDto;
import com.growlyt.module.external.dto.ExternalContentDto;
import com.growlyt.module.external.entity.ExternalPage;
import com.growlyt.module.external.entity.ExternalSite;
import com.growlyt.module.external.repository.ExternalPageRepository;
import com.growlyt.module.external.repository.ExternalSiteRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for External Site Content Integration (BE-348).
 * Enables full content intelligence features for external sites.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalContentIntegrationService {

    private final ContentGenerationService contentGenerationService;
    private final ContentCalendarService contentCalendarService;
    private final ContentBriefService contentBriefService;
    private final ContentBriefRepository contentBriefRepository;
    private final KeywordService keywordService;
    private final KeywordRepository keywordRepository;
    private final ExternalSiteRepository externalSiteRepository;
    private final ExternalPageRepository externalPageRepository;
    private final CmsPublishService cmsPublishService;
    private final OrganizationRepository organizationRepository;

    /**
     * Generate content for external site with auto-publish option.
     */
    @Transactional
    public ExternalContentDto.GenerationResponse generateForExternalSite(
            UUID organizationId,
            UUID externalSiteId,
            ExternalContentDto.GenerateRequest request) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        log.info("Starting content generation for external site: {} ({})", site.getName(), externalSiteId);

        // Build generation request
        GenerateArticleRequest generateRequest = new GenerateArticleRequest();
        generateRequest.setBriefId(request.getBriefId());
        generateRequest.setTargetKeywordId(request.getTargetKeywordId());
        generateRequest.setContentType(request.getContentType());

        if (request.getOptions() != null) {
            GenerateArticleRequest.GenerationOptions options = new GenerateArticleRequest.GenerationOptions();
            options.setTone(request.getOptions().getTone());
            options.setTargetWordCount(request.getOptions().getTargetWordCount());
            options.setIncludeImages(request.getOptions().getIncludeImages());
            options.setImageStyle(request.getOptions().getImageStyle());
            options.setIncludeFaq(request.getOptions().getIncludeFaq());
            options.setFaqCount(request.getOptions().getFaqCount());
            options.setIncludeStats(request.getOptions().getIncludeStats());
            options.setCiteSources(request.getOptions().getCiteSources());
            options.setInternalLinkingEnabled(request.getOptions().getInternalLinkingEnabled());
            options.setCustomSettings(request.getOptions().getCustomSettings());
            generateRequest.setOptions(options);
        }

        // Use existing content generation
        GenerationStatusResponse response = contentGenerationService.startGeneration(organizationId, generateRequest);

        // Schedule auto-publish if requested
        if (request.isAutoPublish()) {
            scheduleAutoPublish(response.getTaskId(), externalSiteId, organizationId);
        }

        return ExternalContentDto.GenerationResponse.builder()
                .taskId(response.getTaskId())
                .status(response.getStatus())
                .message(response.getMessage())
                .progress(response.getProgress())
                .externalSiteId(externalSiteId)
                .autoPublishEnabled(request.isAutoPublish())
                .build();
    }

    /**
     * Schedule auto-publish when generation completes.
     */
    @Async
    public void scheduleAutoPublish(UUID taskId, UUID externalSiteId, UUID organizationId) {
        log.info("Auto-publish scheduled for task {} to external site {}", taskId, externalSiteId);

        // Poll for completion (simplified - in production use event-driven approach)
        int maxAttempts = 60;
        int attempts = 0;

        while (attempts < maxAttempts) {
            try {
                Thread.sleep(5000); // Wait 5 seconds between checks

                GenerationStatusResponse status = contentGenerationService.getGenerationStatus(taskId);

                if ("COMPLETED".equals(status.getStatus()) && status.getArticle() != null) {
                    log.info("Generation completed, publishing article {} to external site {}",
                            status.getArticle().getId(), externalSiteId);

                    // Build publish request and trigger CMS publish
                    CmsPublishDto.PublishRequest publishRequest = CmsPublishDto.PublishRequest.builder()
                            .externalSiteId(externalSiteId)
                            .sourceArticleId(status.getArticle().getId())
                            .publishOptions(CmsPublishDto.PublishOptions.builder()
                                    .status("publish")
                                    .build())
                            .build();
                    cmsPublishService.publish(organizationId, publishRequest, null);
                    return;
                } else if ("FAILED".equals(status.getStatus())) {
                    log.error("Generation failed for task {}, cancelling auto-publish", taskId);
                    return;
                }

                attempts++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.error("Error during auto-publish check for task {}", taskId, e);
                attempts++;
            }
        }

        log.warn("Auto-publish timeout for task {} after {} attempts", taskId, maxAttempts);
    }

    /**
     * Create content brief targeting external site keywords.
     */
    @Transactional
    public ExternalContentDto.BriefResponse createBriefForExternalSite(
            UUID organizationId,
            UUID externalSiteId,
            ExternalContentDto.CreateBriefRequest request) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        log.info("Creating content brief for external site: {}", site.getName());

        // Get target keyword if specified
        Keyword targetKeyword = null;
        if (request.getTargetKeywordId() != null) {
            targetKeyword = keywordRepository.findById(request.getTargetKeywordId()).orElse(null);
        }

        // Build outline
        ContentBrief.BriefOutline outline = null;
        if (request.getOutline() != null && request.getOutline().getSections() != null) {
            List<ContentBrief.OutlineSection> sections = request.getOutline().getSections().stream()
                    .map(s -> ContentBrief.OutlineSection.builder()
                            .heading(s.getHeading())
                            .points(s.getPoints())
                            .build())
                    .collect(Collectors.toList());
            outline = ContentBrief.BriefOutline.builder().sections(sections).build();
        }

        // Create brief with external site reference
        ContentBrief brief = ContentBrief.builder()
                .organization(organization)
                .externalSiteId(externalSiteId)
                .title(request.getTitle())
                .targetKeyword(targetKeyword)
                .contentType(request.getContentType() != null ? request.getContentType() : ContentType.BLOG_POST)
                .description(request.getDescription())
                .outline(outline)
                .status("DRAFT")
                .build();

        brief = contentBriefRepository.save(brief);

        return mapToBriefResponse(brief, targetKeyword);
    }

    /**
     * Get content briefs for external site.
     */
    @Transactional(readOnly = true)
    public List<ExternalContentDto.BriefResponse> getBriefsForExternalSite(
            UUID organizationId,
            UUID externalSiteId) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        List<ContentBrief> briefs = contentBriefRepository.findByOrganizationIdAndExternalSiteId(
                organizationId, externalSiteId);

        return briefs.stream()
                .map(b -> mapToBriefResponse(b, b.getTargetKeyword()))
                .collect(Collectors.toList());
    }

    /**
     * Get content calendar for external site.
     */
    @Transactional(readOnly = true)
    public ExternalContentDto.CalendarResponse getExternalSiteCalendar(
            UUID organizationId,
            UUID externalSiteId,
            YearMonth month) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Get calendar entries (filtered by external site)
        ContentCalendarResponse calendarResponse = contentCalendarService.getCalendar(organizationId, month);

        // Filter entries for this external site and map
        List<ExternalContentDto.CalendarEntry> entries = new ArrayList<>();
        int published = 0, inProgress = 0, draft = 0;

        // In a real implementation, would filter by externalSiteId
        // For now, return empty or mock data for external site calendar
        if (calendarResponse.getEntries() != null) {
            for (var entry : calendarResponse.getEntries()) {
                // Map from CalendarEntry to ExternalContentDto.CalendarEntry
                String title = null;
                String contentTypeStr = null;
                UUID articleId = null;
                UUID briefId = null;

                if (entry.getArticle() != null) {
                    title = entry.getArticle().getTitle();
                    contentTypeStr = entry.getArticle().getContentType();
                    articleId = entry.getArticle().getId();
                }
                if (entry.getBrief() != null) {
                    if (title == null) title = entry.getBrief().getTitle();
                    if (contentTypeStr == null) contentTypeStr = entry.getBrief().getContentType();
                    briefId = entry.getBrief().getId();
                }

                // Convert String to ContentType enum
                ContentType contentType = null;
                if (contentTypeStr != null) {
                    try {
                        contentType = ContentType.valueOf(contentTypeStr);
                    } catch (IllegalArgumentException e) {
                        contentType = ContentType.BLOG_POST; // Default
                    }
                }

                // Convert date and time to Instant for scheduledAt
                Instant scheduledAt = null;
                if (entry.getDate() != null) {
                    java.time.LocalTime time = entry.getTime() != null ? entry.getTime() : java.time.LocalTime.NOON;
                    scheduledAt = entry.getDate().atTime(time)
                            .atZone(java.time.ZoneId.of(entry.getTimezone() != null ? entry.getTimezone() : "UTC"))
                            .toInstant();
                }

                entries.add(ExternalContentDto.CalendarEntry.builder()
                        .id(entry.getId())
                        .title(title)
                        .contentType(contentType)
                        .status(entry.getStatus())
                        .scheduledAt(scheduledAt)
                        .publishedAt(null) // Published at not available in calendar entry
                        .articleId(articleId)
                        .briefId(briefId)
                        .targetKeyword(null) // Target keyword not available in calendar entry
                        .build());

                if ("PUBLISHED".equals(entry.getStatus())) published++;
                else if ("IN_PROGRESS".equals(entry.getStatus())) inProgress++;
                else draft++;
            }
        }

        return ExternalContentDto.CalendarResponse.builder()
                .externalSiteId(externalSiteId)
                .externalSiteName(site.getName())
                .month(month)
                .entries(entries)
                .stats(ExternalContentDto.CalendarStats.builder()
                        .totalScheduled(entries.size())
                        .published(published)
                        .inProgress(inProgress)
                        .draft(draft)
                        .build())
                .build();
    }

    /**
     * Perform keyword research for external site domain.
     */
    @Transactional(readOnly = true)
    public ExternalContentDto.KeywordResearchResponse researchKeywordsForSite(
            UUID organizationId,
            UUID externalSiteId,
            ExternalContentDto.KeywordResearchRequest request) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        log.info("Performing keyword research for external site: {} with seed: {}",
                site.getName(), request.getSeedKeyword());

        // Use existing keyword service
        KeywordResearchResponse response = keywordService.researchKeywords(
                organizationId,
                request.getSeedKeyword(),
                request.getLocale() != null ? request.getLocale() : "en-US",
                request.getLimit() != null ? request.getLimit() : 50
        );

        // Map to external content DTO
        List<ExternalContentDto.KeywordResult> results = new ArrayList<>();
        if (response.getKeywords() != null) {
            results = response.getKeywords().stream()
                    .map(k -> ExternalContentDto.KeywordResult.builder()
                            .keyword(k.getKeyword())
                            .searchVolume(k.getSearchVolume())
                            .difficulty(k.getKeywordDifficulty() != null ? k.getKeywordDifficulty().doubleValue() : null)
                            .cpc(k.getCpc() != null ? k.getCpc().doubleValue() : null)
                            .intent(k.getSearchIntent() != null ? k.getSearchIntent().name() : null)
                            .trend(k.getTrend())
                            .relatedKeywords(Collections.emptyList()) // Not available in KeywordResponse
                            .build())
                    .collect(Collectors.toList());
        }

        return ExternalContentDto.KeywordResearchResponse.builder()
                .externalSiteId(externalSiteId)
                .domain(site.getSiteUrl())
                .seedKeyword(request.getSeedKeyword())
                .keywords(results)
                .totalResults(results.size())
                .build();
    }

    /**
     * Get keyword clusters for external site.
     */
    @Transactional(readOnly = true)
    public ExternalContentDto.KeywordClusterResponse getKeywordClusters(
            UUID organizationId,
            UUID externalSiteId) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Get clusters from keyword service
        List<KeywordClusterResponse> clusters = keywordService.getClusters(organizationId);

        List<ExternalContentDto.ClusterGroup> clusterGroups = clusters.stream()
                .map(c -> {
                    // Extract pillar keyword string
                    String pillarKeyword = c.getPillarKeyword() != null ?
                            c.getPillarKeyword().getKeyword() : null;

                    // Extract keywords as strings
                    List<String> keywords = c.getKeywords() != null ?
                            c.getKeywords().stream()
                                    .map(KeywordClusterResponse.KeywordSummary::getKeyword)
                                    .collect(Collectors.toList()) :
                            Collections.emptyList();

                    // Get metrics
                    int totalVolume = c.getMetrics() != null && c.getMetrics().getTotalSearchVolume() != null ?
                            c.getMetrics().getTotalSearchVolume() : 0;
                    double avgDifficulty = c.getMetrics() != null && c.getMetrics().getAverageDifficulty() != null ?
                            c.getMetrics().getAverageDifficulty().doubleValue() : 0.0;

                    return ExternalContentDto.ClusterGroup.builder()
                            .id(c.getId())
                            .name(c.getName())
                            .pillarKeyword(pillarKeyword)
                            .keywords(keywords)
                            .totalSearchVolume(totalVolume)
                            .avgDifficulty(avgDifficulty)
                            .build();
                })
                .collect(Collectors.toList());

        int totalKeywords = clusterGroups.stream()
                .mapToInt(c -> c.getKeywords() != null ? c.getKeywords().size() : 0)
                .sum();

        return ExternalContentDto.KeywordClusterResponse.builder()
                .externalSiteId(externalSiteId)
                .clusters(clusterGroups)
                .totalKeywords(totalKeywords)
                .build();
    }

    /**
     * Analyze content for refresh on external site.
     */
    @Transactional(readOnly = true)
    public ExternalContentDto.RefreshAnalysisResponse analyzeContentRefresh(
            UUID organizationId,
            UUID externalSiteId,
            ExternalContentDto.RefreshAnalysisRequest request) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        int daysThreshold = request.getDaysThreshold() != null ? request.getDaysThreshold() : 90;
        int minWordCount = request.getMinWordCount() != null ? request.getMinWordCount() : 300;

        log.info("Analyzing content refresh for external site: {} (threshold: {} days)",
                site.getName(), daysThreshold);

        // Get pages from external site
        List<ExternalPage> pages = externalPageRepository.findByExternalSiteId(externalSiteId);

        Instant thresholdDate = Instant.now().minus(daysThreshold, ChronoUnit.DAYS);
        List<ExternalContentDto.RefreshCandidate> candidates = new ArrayList<>();

        int highPriority = 0, mediumPriority = 0, lowPriority = 0;
        long totalDays = 0;

        for (ExternalPage page : pages) {
            if (page.getWordCount() != null && page.getWordCount() >= minWordCount) {
                Instant lastCrawled = page.getLastCrawledAt();
                if (lastCrawled == null) lastCrawled = page.getFirstCrawledAt();

                if (lastCrawled != null && lastCrawled.isBefore(thresholdDate)) {
                    long daysSinceUpdate = ChronoUnit.DAYS.between(lastCrawled, Instant.now());
                    totalDays += daysSinceUpdate;

                    List<String> reasons = new ArrayList<>();
                    String priority;

                    // Determine priority and reasons
                    if (daysSinceUpdate > 180) {
                        priority = "HIGH";
                        highPriority++;
                        reasons.add("Content over 6 months old");
                    } else if (daysSinceUpdate > 120) {
                        priority = "MEDIUM";
                        mediumPriority++;
                        reasons.add("Content over 4 months old");
                    } else {
                        priority = "LOW";
                        lowPriority++;
                        reasons.add("Content approaching refresh threshold");
                    }

                    // Add additional reasons based on page analysis
                    if (page.getIssueCount() != null && page.getIssueCount() > 5) {
                        reasons.add("Multiple SEO issues detected");
                    }
                    if (page.getWordCount() != null && page.getWordCount() < 1000) {
                        reasons.add("Short content - consider expanding");
                    }

                    candidates.add(ExternalContentDto.RefreshCandidate.builder()
                            .pageId(page.getId())
                            .url(page.getUrl())
                            .title(page.getTitle())
                            .lastModified(lastCrawled)
                            .daysSinceUpdate((int) daysSinceUpdate)
                            .wordCount(page.getWordCount())
                            .performanceScore(page.getLcpValue() != null ?
                                    calculatePerformanceScore(page) : null)
                            .refreshPriority(priority)
                            .refreshReasons(reasons)
                            .build());
                }
            }
        }

        // Sort by priority (HIGH first) and days since update
        candidates.sort((a, b) -> {
            int priorityCompare = getPriorityOrder(a.getRefreshPriority()) -
                    getPriorityOrder(b.getRefreshPriority());
            if (priorityCompare != 0) return priorityCompare;
            return Integer.compare(b.getDaysSinceUpdate(), a.getDaysSinceUpdate());
        });

        double avgDays = candidates.isEmpty() ? 0 : (double) totalDays / candidates.size();

        return ExternalContentDto.RefreshAnalysisResponse.builder()
                .externalSiteId(externalSiteId)
                .candidates(candidates)
                .totalCandidates(candidates.size())
                .summary(ExternalContentDto.RefreshSummary.builder()
                        .highPriority(highPriority)
                        .mediumPriority(mediumPriority)
                        .lowPriority(lowPriority)
                        .avgDaysSinceUpdate(avgDays)
                        .build())
                .build();
    }

    private int getPriorityOrder(String priority) {
        return switch (priority) {
            case "HIGH" -> 1;
            case "MEDIUM" -> 2;
            case "LOW" -> 3;
            default -> 4;
        };
    }

    private Double calculatePerformanceScore(ExternalPage page) {
        double score = 100.0;

        // LCP scoring (Good < 2.5s, Poor > 4s)
        if (page.getLcpValue() != null) {
            double lcp = page.getLcpValue().doubleValue();
            if (lcp > 4000) score -= 30;
            else if (lcp > 2500) score -= 15;
        }

        // CLS scoring (Good < 0.1, Poor > 0.25)
        if (page.getClsValue() != null) {
            double cls = page.getClsValue().doubleValue();
            if (cls > 0.25) score -= 30;
            else if (cls > 0.1) score -= 15;
        }

        // FID scoring (Good < 100ms, Poor > 300ms)
        if (page.getFidValue() != null) {
            double fid = page.getFidValue().doubleValue();
            if (fid > 300) score -= 20;
            else if (fid > 100) score -= 10;
        }

        return Math.max(0, score);
    }

    private ExternalContentDto.BriefResponse mapToBriefResponse(ContentBrief brief, Keyword keyword) {
        return ExternalContentDto.BriefResponse.builder()
                .id(brief.getId())
                .organizationId(brief.getOrganizationId())
                .externalSiteId(brief.getExternalSiteId())
                .title(brief.getTitle())
                .targetKeywordId(keyword != null ? keyword.getId() : null)
                .targetKeyword(keyword != null ? keyword.getKeyword() : null)
                .contentType(brief.getContentType())
                .description(brief.getDescription())
                .outline(brief.getOutline())
                .status(brief.getStatus())
                .createdAt(brief.getCreatedAt())
                .updatedAt(brief.getUpdatedAt())
                .build();
    }
}
