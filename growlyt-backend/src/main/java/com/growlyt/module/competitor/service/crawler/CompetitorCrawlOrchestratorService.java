package com.growlyt.module.competitor.service.crawler;

import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.competitor.service.CompetitorAnalysisService;
import com.growlyt.module.competitor.service.MarketPositionService;
import com.growlyt.module.competitor.service.extraction.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Main orchestrator for competitor website crawling.
 * Coordinates URL discovery, rate-limited crawling, and content extraction.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CompetitorCrawlOrchestratorService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorCrawlJobRepository crawlJobRepository;
    private final CompetitorContentRepository contentRepository;
    private final ContentLinkRepository linkRepository;

    private final RobotsTxtParserService robotsTxtParser;
    private final SitemapDiscoveryService sitemapDiscovery;
    private final CrawlRateLimiter rateLimiter;
    private final PageSeoExtractorService seoExtractor;
    private final ContentExtractorService contentExtractor;
    private final StructuredDataExtractorService structuredDataExtractor;
    private final PublishDateExtractorService publishDateExtractor;
    private final ContentClassifierService contentClassifier;

    // Lazy-loaded to avoid circular dependency
    private CompetitorAnalysisService analysisService;
    private MarketPositionService marketPositionService;
    // Self-injection for @Async to work (Spring AOP doesn't intercept self-calls)
    private CompetitorCrawlOrchestratorService self;

    @org.springframework.beans.factory.annotation.Autowired
    public void setAnalysisService(@Lazy CompetitorAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @org.springframework.beans.factory.annotation.Autowired
    public void setMarketPositionService(@Lazy MarketPositionService marketPositionService) {
        this.marketPositionService = marketPositionService;
    }

    @org.springframework.beans.factory.annotation.Autowired
    public void setSelf(@Lazy CompetitorCrawlOrchestratorService self) {
        this.self = self;
    }

    // Default crawl options
    private static final int DEFAULT_MAX_PAGES = 500;
    private static final int DEFAULT_DELAY_MS = 1000;
    private static final long ACQUIRE_TIMEOUT_MS = 60000; // 1 minute

    /**
     * Result of crawling a single page.
     */
    private enum CrawlResult {
        SUCCESS,    // Page crawled and content created
        SKIPPED,    // Page skipped (already exists, noindex, etc.) - not a failure
        FAILED      // Actual error occurred
    }

    /**
     * Start a new crawl job for a competitor.
     *
     * @param competitorId The competitor ID
     * @param options Crawl options (optional)
     * @return The created crawl job
     */
    @Transactional
    public CompetitorCrawlJob startCrawl(UUID competitorId, Map<String, Object> options) {
        Competitor competitor = competitorRepository.findById(competitorId)
                .orElseThrow(() -> new IllegalArgumentException("Competitor not found: " + competitorId));

        // Check if there's already an active crawl
        if (crawlJobRepository.hasCrawlInProgress(competitorId)) {
            throw new IllegalStateException("A crawl is already in progress for this competitor");
        }

        // Create crawl job
        CompetitorCrawlJob job = CompetitorCrawlJob.builder()
                .competitor(competitor)
                .status(CrawlJobStatus.PENDING)
                .options(options != null ? options : getDefaultOptions())
                .build();

        job = crawlJobRepository.save(job);
        log.info("Created crawl job {} for competitor {}", job.getId(), competitor.getDomain());

        // Schedule async crawl to run AFTER transaction commits
        // This prevents race condition where async thread can't find the job
        final UUID jobId = job.getId();
        final String domainForLog = competitor.getDomain();

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    log.info("Transaction committed, starting async crawl for {} (job: {})", domainForLog, jobId);
                    self.executeCrawlAsync(jobId);
                }
            });
        } else {
            // No active transaction, execute directly
            log.info("No active transaction, starting async crawl directly for {} (job: {})", domainForLog, jobId);
            self.executeCrawlAsync(jobId);
        }

        return job;
    }

    /**
     * Execute crawl asynchronously.
     */
    @Async("crawlerExecutor")
    public CompletableFuture<Void> executeCrawlAsync(UUID jobId) {
        log.info("executeCrawlAsync started for job: {}", jobId);
        try {
            executeCrawl(jobId);
            log.info("executeCrawlAsync completed successfully for job: {}", jobId);
        } catch (Exception e) {
            log.error("Crawl job {} failed with exception: {}", jobId, e.getMessage(), e);
            try {
                failJob(jobId, e.getMessage());
            } catch (Exception failEx) {
                log.error("Failed to update job {} status: {}", jobId, failEx.getMessage());
            }
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Execute the crawl job.
     * Note: Not @Transactional to allow incremental status updates to be committed immediately
     */
    public void executeCrawl(UUID jobId) {
        // Use findByIdWithCompetitor to eagerly load Competitor and Organization
        // This prevents LazyInitializationException in async context
        CompetitorCrawlJob job = crawlJobRepository.findByIdWithCompetitor(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Crawl job not found: " + jobId));

        Competitor competitor = job.getCompetitor();
        String domain = competitor.getDomain();

        log.info("Starting crawl for {} (job: {})", domain, jobId);

        try {
            // Register domain for rate limiting
            if (!rateLimiter.registerActiveDomain(domain)) {
                log.error("Rate limited for domain: {} - failing job", domain);
                job.fail("Rate limited - too many concurrent domains. Please retry later.");
                crawlJobRepository.save(job);
                return;
            }

            // Phase 1: Discover URLs
            log.info("Starting URL discovery for {} (job: {})", domain, jobId);
            job.start();
            crawlJobRepository.save(job);

            List<SitemapDiscoveryService.DiscoveredUrl> urls;
            try {
                urls = discoverUrls(job, domain);
            } catch (Exception e) {
                log.error("URL discovery failed for {}: {}", domain, e.getMessage(), e);
                job.fail("URL discovery failed: " + e.getMessage());
                crawlJobRepository.save(job);
                return;
            }

            if (urls.isEmpty()) {
                log.warn("No URLs discovered for {}", domain);
                job.fail("No URLs discovered from sitemap or robots.txt");
                crawlJobRepository.save(job);
                return;
            }

            job.incrementUrlsDiscovered(urls.size());
            job.startCrawling();
            crawlJobRepository.save(job);

            // Phase 2: Crawl pages
            int maxPages = job.getMaxPages();
            int crawlDelayMs = job.getCrawlDelayMs();

            int crawled = 0;
            int skipped = 0;
            for (SitemapDiscoveryService.DiscoveredUrl discoveredUrl : urls) {
                if (crawled >= maxPages) {
                    log.info("Reached max pages limit ({}) for {}", maxPages, domain);
                    break;
                }

                if (job.getStatus() == CrawlJobStatus.CANCELLED) {
                    log.info("Crawl cancelled for {}", domain);
                    break;
                }

                try {
                    // Rate limit
                    if (!rateLimiter.acquire(domain, crawlDelayMs, ACQUIRE_TIMEOUT_MS)) {
                        log.warn("Rate limit timeout for {}", domain);
                        continue;
                    }

                    // Crawl page - returns: CrawlResult.SUCCESS, SKIPPED, or FAILED
                    CrawlResult result = crawlPage(job, competitor, discoveredUrl.url);
                    switch (result) {
                        case SUCCESS:
                            job.incrementUrlsCrawled();
                            job.incrementContentItemsCreated();
                            crawled++;
                            break;
                        case SKIPPED:
                            // Already exists or noindex - not a failure
                            skipped++;
                            break;
                        case FAILED:
                            job.incrementUrlsFailed();
                            break;
                    }

                    // Save progress periodically
                    if ((crawled + skipped) % 10 == 0) {
                        crawlJobRepository.save(job);
                    }
                } catch (Exception e) {
                    log.warn("Error crawling {}: {}", discoveredUrl.url, e.getMessage());
                    job.addError(discoveredUrl.url, e.getMessage());
                    job.incrementUrlsFailed();
                }
            }

            log.info("Crawl phase completed for {}: {} crawled, {} skipped, {} failed",
                    domain, crawled, skipped, job.getUrlsFailed());

            // Phase 3: Analysis
            job.startAnalyzing();
            crawlJobRepository.save(job);

            // Link analysis will be done by InternalLinkAnalysisService later

            // Trigger post-crawl analysis to create metrics and comparisons
            // IMPORTANT: Run this BEFORE marking job as complete to avoid race condition
            // where frontend sees COMPLETED but metrics haven't been created yet
            triggerPostCrawlAnalysis(competitor);

            // Complete - only after metrics are created
            job.complete();
            crawlJobRepository.save(job);

            // Update competitor
            competitor.markAnalyzed();
            competitorRepository.save(competitor);

            log.info("Completed crawl for {}: {} pages crawled, {} failed",
                    domain, job.getUrlsCrawled(), job.getUrlsFailed());

        } finally {
            rateLimiter.unregisterActiveDomain(domain);
        }
    }

    /**
     * Trigger post-crawl analysis to create metrics and comparison data.
     */
    private void triggerPostCrawlAnalysis(Competitor competitor) {
        try {
            UUID orgId = competitor.getOrganization().getId();

            // Run analysis to create metrics from crawled content
            if (analysisService != null) {
                log.info("Running post-crawl analysis for competitor: {}", competitor.getDomain());
                analysisService.analyzeCompetitor(orgId, competitor.getId());
            }

            // Create comparison snapshot
            if (marketPositionService != null) {
                log.info("Creating comparison snapshot for competitor: {}", competitor.getDomain());
                marketPositionService.calculateSingleCompetitorComparison(competitor.getId());
            }

            log.info("Post-crawl analysis completed for competitor: {}", competitor.getDomain());
        } catch (Exception e) {
            log.error("Error during post-crawl analysis for competitor {}: {}",
                    competitor.getDomain(), e.getMessage());
            // Don't fail the crawl job if post-analysis fails
        }
    }

    /**
     * Discover URLs to crawl.
     */
    private List<SitemapDiscoveryService.DiscoveredUrl> discoverUrls(CompetitorCrawlJob job, String domain) {
        log.info("Starting URL discovery for domain: {}", domain);

        // Parse robots.txt
        RobotsTxtParserService.RobotsInfo robotsInfo = robotsTxtParser.parseRobotsTxt(domain);
        job.setRobotsInfo(robotsTxtParser.toMap(robotsInfo));
        log.info("Parsed robots.txt for {}: found {} sitemaps", domain, robotsInfo.sitemaps.size());

        // Get sitemaps from robots.txt or use defaults
        List<String> sitemapUrls = robotsInfo.sitemaps;
        if (sitemapUrls.isEmpty()) {
            String baseUrl = normalizeUrl(domain);
            sitemapUrls = Arrays.asList(
                    baseUrl + "/sitemap.xml",
                    baseUrl + "/sitemap_index.xml"
            );
            log.info("No sitemaps in robots.txt, using defaults for {}: {}", domain, sitemapUrls);
        } else {
            log.info("Sitemaps from robots.txt for {}: {}", domain, sitemapUrls);
        }

        // Discover URLs from sitemaps
        int maxUrls = job.getMaxPages();
        log.info("Fetching URLs from sitemaps for {} (max: {})", domain, maxUrls);
        List<SitemapDiscoveryService.DiscoveredUrl> urls =
                sitemapDiscovery.discoverUrls(sitemapUrls, maxUrls);
        log.info("Found {} URLs from sitemaps for {}", urls.size(), domain);

        // Filter to content URLs
        int beforeFilter = urls.size();
        urls = sitemapDiscovery.filterContentUrls(urls);
        log.info("After content filtering for {}: {} URLs (was {})", domain, urls.size(), beforeFilter);

        // Filter by robots.txt rules
        beforeFilter = urls.size();
        urls = urls.stream()
                .filter(url -> robotsTxtParser.isAllowed(robotsInfo, url.url))
                .toList();
        log.info("After robots.txt filtering for {}: {} URLs (was {})", domain, urls.size(), beforeFilter);

        log.info("Discovered {} content URLs for {}", urls.size(), domain);
        return urls;
    }

    /**
     * Crawl a single page and extract content.
     *
     * @return CrawlResult.SUCCESS if crawled, SKIPPED if already exists/noindex, FAILED if error
     */
    private CrawlResult crawlPage(CompetitorCrawlJob job, Competitor competitor, String url) {
        // Check if we already have this URL
        if (contentRepository.findByCompetitorIdAndUrl(competitor.getId(), url).isPresent()) {
            log.debug("URL already exists, skipping: {}", url);
            return CrawlResult.SKIPPED;
        }

        // Extract SEO data
        PageSeoExtractorService.SeoExtractionResult seoData = seoExtractor.extract(url);
        if (!seoData.success || seoData.rawHtml == null) {
            log.debug("Failed to extract SEO data from: {}", url);
            return CrawlResult.FAILED;
        }

        // Skip non-indexable pages
        if (!seoData.isIndexable) {
            log.debug("Page is noindex, skipping: {}", url);
            return CrawlResult.SKIPPED;
        }

        // Extract structured data
        StructuredDataExtractorService.StructuredDataResult structuredData =
                structuredDataExtractor.extract(seoData.rawHtml, url);

        // Extract clean content
        ContentExtractorService.ContentExtractionResult contentData =
                contentExtractor.extract(seoData.rawHtml, url);

        // Extract publish date
        Instant publishDate = publishDateExtractor.extract(
                seoData.rawHtml, url, structuredData);

        // Classify content
        ContentClassifierService.ClassificationResult classification =
                contentClassifier.classify(
                        seoData.title,
                        seoData.h1,
                        url,
                        structuredData.hasHowToSchema,
                        structuredData.hasFaqSchema
                );

        // Calculate estimated traffic based on content quality
        boolean hasRichSchema = structuredData.hasFaqSchema || structuredData.hasHowToSchema ||
                structuredData.schemaTypes.stream().anyMatch(s ->
                        s.contains("Article") || s.contains("BlogPosting") || s.contains("NewsArticle"));
        int estimatedTraffic = calculateEstimatedTraffic(
                contentData.wordCount,
                seoData.h2s != null ? seoData.h2s.size() : 0,
                hasRichSchema,
                seoData.internalLinkCount
        );

        // Create content entity
        CompetitorContent content = CompetitorContent.builder()
                .competitor(competitor)
                .crawlJob(job)
                .url(seoData.finalUrl != null ? seoData.finalUrl : url)
                .title(seoData.title)
                .metaDescription(seoData.metaDescription)
                .contentType(CompetitorContent.detectContentType(url, seoData.title))
                .wordCount(contentData.wordCount)
                .estimatedTraffic(estimatedTraffic)
                .publishedAt(publishDate)
                .httpStatus(seoData.httpStatus)
                .isIndexable(seoData.isIndexable)
                .h1Heading(seoData.h1)
                .h2Headings(seoData.h2s)
                .canonicalUrl(seoData.canonicalUrl)
                .schemaTypes(structuredData.getSchemaTypesList())
                .internalLinkCount(seoData.internalLinkCount)
                .externalLinkCount(seoData.externalLinkCount)
                .cleanBodyText(contentData.cleanText)
                .author(contentData.author != null ? contentData.author : structuredData.author)
                .categories(contentData.categories)
                .tags(contentData.tags)
                .searchIntent(classification.intent)
                .contentFormat(classification.format)
                .winningPatterns(classification.winningPatterns)
                .build();

        content.calculateReadingTime();
        content = contentRepository.save(content);

        // Save internal links
        saveLinks(competitor, content, seoData.internalLinks, true);
        saveLinks(competitor, content, seoData.externalLinks, false);

        log.debug("Crawled: {} - {} ({} words)", url, seoData.title, contentData.wordCount);
        return CrawlResult.SUCCESS;
    }

    /**
     * Save extracted links.
     */
    private void saveLinks(Competitor competitor, CompetitorContent source,
            List<PageSeoExtractorService.ExtractedLink> links, boolean isInternal) {
        for (PageSeoExtractorService.ExtractedLink link : links) {
            try {
                // Check if link already exists
                if (linkRepository.findBySourceContentIdAndTargetUrl(
                        source.getId(), link.url).isPresent()) {
                    continue;
                }

                ContentLink contentLink = ContentLink.builder()
                        .competitor(competitor)
                        .sourceContent(source)
                        .targetUrl(link.url)
                        .anchorText(truncate(link.anchorText, 500))
                        .linkContext(link.context)
                        .isInternal(isInternal)
                        .isNofollow(link.isNofollow)
                        .build();

                linkRepository.save(contentLink);
            } catch (Exception e) {
                log.debug("Error saving link: {}", e.getMessage());
            }
        }
    }

    /**
     * Cancel a crawl job.
     */
    @Transactional
    public void cancelCrawl(UUID jobId) {
        CompetitorCrawlJob job = crawlJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Crawl job not found: " + jobId));

        if (job.isInProgress()) {
            job.cancel();
            crawlJobRepository.save(job);
            log.info("Cancelled crawl job: {}", jobId);
        }
    }

    /**
     * Get crawl job status.
     */
    public CompetitorCrawlJob getCrawlStatus(UUID jobId) {
        return crawlJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Crawl job not found: " + jobId));
    }

    /**
     * Get default crawl options.
     */
    private Map<String, Object> getDefaultOptions() {
        Map<String, Object> options = new HashMap<>();
        options.put("maxPages", DEFAULT_MAX_PAGES);
        options.put("delayMs", DEFAULT_DELAY_MS);
        options.put("followSitemaps", true);
        options.put("respectRobotsTxt", true);
        return options;
    }

    /**
     * Mark job as failed.
     */
    @Transactional
    public void failJob(UUID jobId, String reason) {
        crawlJobRepository.findById(jobId).ifPresent(job -> {
            job.fail(reason);
            crawlJobRepository.save(job);
        });
    }

    /**
     * Calculate estimated traffic for a content item based on quality indicators.
     * This is a proxy estimate without external API data.
     *
     * @param wordCount Number of words in the content
     * @param h2Count Number of H2 headings (content structure)
     * @param hasSchema Whether content has schema markup
     * @param internalLinkCount Number of internal links pointing to/from this page
     * @return Estimated monthly traffic
     */
    private int calculateEstimatedTraffic(Integer wordCount, int h2Count, boolean hasSchema, Integer internalLinkCount) {
        int traffic = 5; // Base minimum traffic

        // Word count contribution (longer, comprehensive content tends to rank better)
        if (wordCount != null) {
            if (wordCount > 2000) {
                traffic += 50; // Long-form content
            } else if (wordCount > 1000) {
                traffic += 30; // Medium content
            } else if (wordCount > 500) {
                traffic += 15; // Standard content
            } else if (wordCount > 200) {
                traffic += 5; // Short content
            }
        }

        // Content structure contribution (well-structured content ranks better)
        if (h2Count > 5) {
            traffic += 20;
        } else if (h2Count > 2) {
            traffic += 10;
        } else if (h2Count > 0) {
            traffic += 5;
        }

        // Schema markup contribution (rich snippets improve CTR)
        if (hasSchema) {
            traffic += 15;
        }

        // Internal links contribution (well-linked pages get more traffic)
        if (internalLinkCount != null) {
            if (internalLinkCount > 20) {
                traffic += 20;
            } else if (internalLinkCount > 10) {
                traffic += 10;
            } else if (internalLinkCount > 5) {
                traffic += 5;
            }
        }

        return traffic;
    }

    private String normalizeUrl(String domain) {
        if (!domain.startsWith("http://") && !domain.startsWith("https://")) {
            domain = "https://" + domain;
        }
        return domain.replaceAll("/+$", "");
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return null;
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }
}
