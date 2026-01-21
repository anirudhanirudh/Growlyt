package com.growlyt.module.external.service;

import com.growlyt.module.external.dto.ExternalSeoAuditDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestTemplate;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for crawling external websites and performing SEO analysis.
 * Respects robots.txt and implements rate limiting.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalSeoCrawlerService {

    private final ExternalSeoAuditRepository auditRepository;
    private final ExternalPageRepository pageRepository;
    private final ExternalSeoIssueRepository issueRepository;
    private final RestTemplate restTemplate;
    private final TransactionTemplate transactionTemplate;

    private static final String USER_AGENT = "GrowlytBot/1.0 (+https://growlyt.site/bot)";
    private static final int CONNECTION_TIMEOUT = 30000;
    private static final int MAX_PAGE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final Pattern SITEMAP_PATTERN = Pattern.compile("Sitemap:\\s*(\\S+)", Pattern.CASE_INSENSITIVE);

    /**
     * Execute crawl asynchronously.
     * Uses separate transactions for each operation to avoid long-running transactions.
     */
    @Async("crawlerExecutor")
    public void executeCrawlAsync(UUID auditId, ExternalSeoAuditDto.AuditOptions options) {
        try {
            executeCrawl(auditId, options);
        } catch (Exception e) {
            log.error("Crawl failed for audit {}: {}", auditId, e.getMessage(), e);
            transactionTemplate.executeWithoutResult(status -> failAudit(auditId, e.getMessage()));
        }
    }

    /**
     * Execute the crawl using smaller transactions per operation.
     */
    public void executeCrawl(UUID auditId, ExternalSeoAuditDto.AuditOptions options) {
        // Track crawled URLs (outside transaction)
        Set<String> crawledUrls = ConcurrentHashMap.newKeySet();
        Set<String> urlsToCrawl = ConcurrentHashMap.newKeySet();
        Map<String, Integer> issueCounts = new HashMap<>();

        // Step 1: Initialize audit (transaction)
        CrawlContext ctx = transactionTemplate.execute(status -> {
            ExternalSeoAudit audit = auditRepository.findByIdWithExternalSite(auditId)
                    .orElseThrow(() -> new RuntimeException("Audit not found: " + auditId));

            String baseUrl = audit.getExternalSite().getSiteUrl();
            UUID siteId = audit.getExternalSite().getId();
            UUID orgId = audit.getOrganization().getId();
            log.info("Starting crawl for {} (audit {})", baseUrl, audit.getId());

            // Start the audit
            audit.start();

            // Check robots.txt
            RobotsInfo robotsInfo = parseRobotsTxt(baseUrl);
            audit.setRobotsTxtFound(robotsInfo.found);

            // Check sitemap
            Set<String> sitemapUrls = parseSitemap(baseUrl, robotsInfo.sitemapUrls);
            audit.setSitemapFound(!sitemapUrls.isEmpty());

            // Check SSL
            audit.setSslValid(checkSsl(baseUrl));

            // Add initial URLs to crawl
            urlsToCrawl.add(normalizeUrl(baseUrl));
            urlsToCrawl.addAll(sitemapUrls);

            audit.incrementPagesDiscovered(urlsToCrawl.size());
            auditRepository.save(audit);

            return new CrawlContext(baseUrl, siteId, orgId, robotsInfo);
        });

        if (ctx == null) {
            log.error("Failed to initialize crawl context for audit {}", auditId);
            return;
        }

        // Crawl options
        int maxPages = options.getMaxPages() != null ? options.getMaxPages() : 100;
        int crawlDelay = options.getCrawlDelayMs() != null ? options.getCrawlDelayMs() : 1000;

        try {
            // Step 2: Crawl pages (separate transaction per page)
            while (!urlsToCrawl.isEmpty() && crawledUrls.size() < maxPages) {
                String url = urlsToCrawl.iterator().next();
                urlsToCrawl.remove(url);

                if (crawledUrls.contains(url)) {
                    continue;
                }

                // Check robots.txt rules
                if (Boolean.TRUE.equals(options.getRespectRobotsTxt()) && !ctx.robotsInfo.isAllowed(url)) {
                    log.debug("Skipping {} due to robots.txt", url);
                    continue;
                }

                // Crawl the page (HTTP request outside transaction)
                CrawlResult result = crawlPage(url, ctx.baseUrl);
                crawledUrls.add(url);

                if (result.success) {
                    // Save page and detect issues (in transaction)
                    Set<String> newLinks = transactionTemplate.execute(status -> {
                        ExternalSeoAudit audit = auditRepository.findByIdWithExternalSite(auditId)
                                .orElseThrow(() -> new RuntimeException("Audit not found: " + auditId));

                        // Save page
                        ExternalPage page = createOrUpdatePage(audit, url, result);

                        // Detect issues
                        List<ExternalSeoIssue> pageIssues = detectIssues(audit, page, result);
                        for (ExternalSeoIssue issue : pageIssues) {
                            issueRepository.save(issue);
                            issueCounts.merge(issue.getSeverity(), 1, Integer::sum);
                        }

                        // Update audit progress
                        audit.incrementPagesCrawled();
                        audit.incrementPagesDiscovered(result.internalLinks.size());
                        auditRepository.save(audit);

                        return new HashSet<>(result.internalLinks);
                    });

                    // Add discovered links to crawl queue (outside transaction)
                    if (newLinks != null) {
                        for (String link : newLinks) {
                            String normalizedLink = normalizeUrl(link);
                            if (!crawledUrls.contains(normalizedLink) && !urlsToCrawl.contains(normalizedLink)) {
                                urlsToCrawl.add(normalizedLink);
                            }
                        }
                    }
                } else {
                    // Update progress even for failed pages
                    transactionTemplate.executeWithoutResult(status -> {
                        ExternalSeoAudit audit = auditRepository.findById(auditId).orElse(null);
                        if (audit != null) {
                            audit.incrementPagesCrawled();
                            auditRepository.save(audit);
                        }
                    });
                }

                // Rate limit (outside transaction)
                Thread.sleep(crawlDelay);
            }

            // Step 3: Complete audit (transaction)
            transactionTemplate.executeWithoutResult(status -> {
                ExternalSeoAudit audit = auditRepository.findByIdWithExternalSite(auditId)
                        .orElseThrow(() -> new RuntimeException("Audit not found: " + auditId));

                calculateScores(audit, crawledUrls.size(), issueCounts);
                audit.complete();
                auditRepository.save(audit);

                log.info("Completed crawl for {} - {} pages crawled, {} issues found",
                        ctx.baseUrl, crawledUrls.size(), audit.getTotalIssues());
            });

        } catch (Exception e) {
            log.error("Crawl failed: {}", e.getMessage(), e);
            transactionTemplate.executeWithoutResult(status -> failAudit(auditId, e.getMessage()));
        }
    }

    /**
     * Context object to pass data between transactions.
     */
    private record CrawlContext(String baseUrl, UUID siteId, UUID orgId, RobotsInfo robotsInfo) {}

    private void failAudit(UUID auditId, String error) {
        auditRepository.findById(auditId).ifPresent(audit -> {
            audit.fail(error);
            auditRepository.save(audit);
        });
    }

    private CrawlResult crawlPage(String url, String baseUrl) {
        CrawlResult result = new CrawlResult();
        result.url = url;

        try {
            long startTime = System.currentTimeMillis();

            // Fetch the page
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", USER_AGENT);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, String.class);

            result.responseTimeMs = (int) (System.currentTimeMillis() - startTime);
            result.statusCode = response.getStatusCode().value();
            result.contentType = response.getHeaders().getContentType() != null ?
                    response.getHeaders().getContentType().toString() : null;

            if (response.getBody() != null) {
                result.content = response.getBody();
                result.pageSizeBytes = result.content.getBytes(StandardCharsets.UTF_8).length;

                // Parse HTML
                if (result.contentType != null && result.contentType.contains("text/html")) {
                    parseHtml(result, baseUrl);
                }

                result.success = true;
            }

        } catch (Exception e) {
            log.warn("Failed to crawl {}: {}", url, e.getMessage());
            result.error = e.getMessage();
        }

        return result;
    }

    private void parseHtml(CrawlResult result, String baseUrl) {
        try {
            Document doc = Jsoup.parse(result.content, result.url);

            // Title
            result.title = doc.title();

            // Meta description
            Element metaDesc = doc.selectFirst("meta[name=description]");
            result.metaDescription = metaDesc != null ? metaDesc.attr("content") : null;

            // Canonical
            Element canonical = doc.selectFirst("link[rel=canonical]");
            result.canonicalUrl = canonical != null ? canonical.attr("href") : null;

            // Robots
            Element robots = doc.selectFirst("meta[name=robots]");
            if (robots != null) {
                result.robotsDirectives = Arrays.asList(robots.attr("content").split(",\\s*"));
                result.isIndexable = !result.robotsDirectives.contains("noindex");
            } else {
                result.isIndexable = true;
            }

            // Headings
            Elements h1s = doc.select("h1");
            result.h1Count = h1s.size();
            result.h1Text = !h1s.isEmpty() ? h1s.first().text() : null;
            result.h2Count = doc.select("h2").size();
            result.h3Count = doc.select("h3").size();

            // Word count
            String bodyText = doc.body() != null ? doc.body().text() : "";
            result.wordCount = bodyText.split("\\s+").length;

            // Links
            Elements allLinks = doc.select("a[href]");
            for (Element link : allLinks) {
                String href = link.attr("abs:href");
                if (href.isEmpty()) continue;

                if (isSameDomain(href, baseUrl)) {
                    result.internalLinks.add(href);
                } else {
                    result.externalLinks.add(href);
                }
            }

            // Images
            Elements images = doc.select("img");
            result.imagesCount = images.size();
            result.imagesWithoutAlt = (int) images.stream()
                    .filter(img -> img.attr("alt").isBlank())
                    .count();

            // Structured data
            Elements jsonLd = doc.select("script[type=application/ld+json]");
            result.hasStructuredData = !jsonLd.isEmpty();

            // Calculate content hash
            result.contentHash = calculateHash(bodyText);

        } catch (Exception e) {
            log.warn("Failed to parse HTML for {}: {}", result.url, e.getMessage());
        }
    }

    private ExternalPage createOrUpdatePage(ExternalSeoAudit audit, String url, CrawlResult result) {
        ExternalPage page = pageRepository.findByExternalSiteIdAndUrl(audit.getExternalSiteId(), url)
                .orElse(ExternalPage.builder()
                        .organization(audit.getOrganization())
                        .externalSite(audit.getExternalSite())
                        .url(url)
                        .build());

        page.setAudit(audit);
        page.setPath(extractPath(url));
        page.setStatusCode(result.statusCode);
        page.setContentType(result.contentType);
        page.setResponseTimeMs(result.responseTimeMs);
        page.setPageSizeBytes(result.pageSizeBytes);
        page.setTitle(result.title);
        page.setMetaDescription(result.metaDescription);
        page.setCanonicalUrl(result.canonicalUrl);
        page.setRobotsDirectives(result.robotsDirectives);
        page.setIsIndexable(result.isIndexable);
        page.setH1Text(result.h1Text);
        page.setH1Count(result.h1Count);
        page.setH2Count(result.h2Count);
        page.setH3Count(result.h3Count);
        page.setWordCount(result.wordCount);
        page.setInternalLinks(result.internalLinks.size());
        page.setExternalLinks(result.externalLinks.size());
        page.setImagesCount(result.imagesCount);
        page.setImagesWithoutAlt(result.imagesWithoutAlt);
        page.setHasStructuredData(result.hasStructuredData);
        page.setContentHash(result.contentHash);

        page.calculateTitleLength();
        page.calculateMetaDescriptionLength();
        page.calculateReadingTime();
        page.updateCrawlMetadata();

        return pageRepository.save(page);
    }

    private List<ExternalSeoIssue> detectIssues(ExternalSeoAudit audit, ExternalPage page, CrawlResult result) {
        List<ExternalSeoIssue> issues = new ArrayList<>();

        // Title issues
        if (result.title == null || result.title.isBlank()) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.MISSING_TITLE));
        } else if (result.title.length() < 30) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.SHORT_TITLE));
        } else if (result.title.length() > 60) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.LONG_TITLE));
        }

        // Meta description issues
        if (result.metaDescription == null || result.metaDescription.isBlank()) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.MISSING_META_DESCRIPTION));
        } else if (result.metaDescription.length() < 70) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.SHORT_META_DESCRIPTION));
        } else if (result.metaDescription.length() > 160) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.LONG_META_DESCRIPTION));
        }

        // H1 issues
        if (result.h1Count == 0) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.MISSING_H1));
        } else if (result.h1Count > 1) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.MULTIPLE_H1));
        }

        // Content issues
        if (result.wordCount > 0 && result.wordCount < 300) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.THIN_CONTENT));
        }

        // Performance issues
        if (result.responseTimeMs > 3000) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.SLOW_PAGE_LOAD));
        }

        if (result.pageSizeBytes > 3 * 1024 * 1024) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.LARGE_PAGE_SIZE));
        }

        // Image issues
        if (result.imagesWithoutAlt > 0) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.MISSING_ALT_TEXT));
        }

        // Canonical issues
        if (result.canonicalUrl == null || result.canonicalUrl.isBlank()) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.MISSING_CANONICAL));
        }

        // URL length issues
        if (result.url.length() > 75) {
            issues.add(createIssue(audit, page, ExternalSeoIssueTypes.LONG_URL));
        }

        // Update page issue count
        page.setIssueCount(issues.size());
        pageRepository.save(page);

        return issues;
    }

    private ExternalSeoIssue createIssue(ExternalSeoAudit audit, ExternalPage page, ExternalSeoIssueTypes type) {
        return ExternalSeoIssue.builder()
                .organization(audit.getOrganization())
                .externalSite(audit.getExternalSite())
                .audit(audit)
                .page(page)
                .issueType(type.name())
                .category(type.getCategory())
                .severity(type.getDefaultSeverity())
                .title(type.getTitle())
                .description(type.getDescription())
                .recommendation(type.getRecommendation())
                .affectedUrl(page.getUrl())
                .fixEffort(getFixEffort(type))
                .fixImpact(getFixImpact(type))
                .status("OPEN")
                .build();
    }

    private String getFixEffort(ExternalSeoIssueTypes type) {
        return switch (type) {
            case MISSING_TITLE, MISSING_META_DESCRIPTION, MISSING_H1, MISSING_ALT_TEXT,
                    MISSING_CANONICAL, MISSING_LANG_ATTRIBUTE -> "LOW";
            case THIN_CONTENT, SLOW_PAGE_LOAD, LARGE_PAGE_SIZE, NOT_MOBILE_FRIENDLY -> "HIGH";
            default -> "MEDIUM";
        };
    }

    private String getFixImpact(ExternalSeoIssueTypes type) {
        return switch (type) {
            case MISSING_TITLE, MISSING_H1, NOT_MOBILE_FRIENDLY, EXPIRED_SSL -> "HIGH";
            case THIN_CONTENT, SLOW_PAGE_LOAD, MISSING_META_DESCRIPTION -> "HIGH";
            case MISSING_ALT_TEXT, LOW_CONTRAST -> "MEDIUM";
            default -> "MEDIUM";
        };
    }

    private void calculateScores(ExternalSeoAudit audit, int totalPages, Map<String, Integer> issueCounts) {
        if (totalPages == 0) {
            audit.setOverallScore(0);
            return;
        }

        int critical = issueCounts.getOrDefault("CRITICAL", 0);
        int high = issueCounts.getOrDefault("HIGH", 0);
        int medium = issueCounts.getOrDefault("MEDIUM", 0);
        int low = issueCounts.getOrDefault("LOW", 0);
        int total = critical + high + medium + low;

        audit.updateIssueCounts(critical, high, medium, low);
        audit.setPagesWithIssues((int) pageRepository.countPagesWithIssues(audit.getExternalSiteId()));

        // Calculate base score (100 - penalty for issues)
        double penalty = (critical * 10.0 + high * 5.0 + medium * 2.0 + low * 0.5) / totalPages;
        int baseScore = Math.max(0, Math.min(100, (int) (100 - penalty)));

        // Estimate category scores based on issues
        audit.setTechnicalScore(calculateCategoryScore("Technical", total, totalPages));
        audit.setContentScore(calculateCategoryScore("Content", total, totalPages));
        audit.setPerformanceScore(calculateCategoryScore("Performance", total, totalPages));
        audit.setMobileScore(calculateCategoryScore("Mobile", total, totalPages));
        audit.setSecurityScore(Boolean.TRUE.equals(audit.getSslValid()) ? 90 : 50);
        audit.setAccessibilityScore(calculateCategoryScore("Accessibility", total, totalPages));

        audit.calculateOverallScore();
    }

    private int calculateCategoryScore(String category, int totalIssues, int totalPages) {
        // Simple estimation - in production this would be more sophisticated
        if (totalPages == 0) return 70;
        double issueRate = (double) totalIssues / totalPages;
        return Math.max(0, Math.min(100, (int) (100 - issueRate * 30)));
    }

    // ==================== Helper Methods ====================

    private RobotsInfo parseRobotsTxt(String baseUrl) {
        RobotsInfo info = new RobotsInfo();
        try {
            String robotsUrl = baseUrl.replaceAll("/$", "") + "/robots.txt";
            ResponseEntity<String> response = restTemplate.getForEntity(robotsUrl, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                info.found = true;
                info.content = response.getBody();

                // Extract sitemap URLs
                Matcher matcher = SITEMAP_PATTERN.matcher(info.content);
                while (matcher.find()) {
                    info.sitemapUrls.add(matcher.group(1));
                }

                // Parse disallow rules (simplified)
                for (String line : info.content.split("\n")) {
                    line = line.trim();
                    if (line.toLowerCase().startsWith("disallow:")) {
                        String path = line.substring(9).trim();
                        if (!path.isEmpty()) {
                            info.disallowedPaths.add(path);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Could not fetch robots.txt: {}", e.getMessage());
        }
        return info;
    }

    private Set<String> parseSitemap(String baseUrl, List<String> sitemapUrls) {
        Set<String> urls = new HashSet<>();

        // Try default sitemap location if none specified
        if (sitemapUrls.isEmpty()) {
            sitemapUrls = List.of(baseUrl.replaceAll("/$", "") + "/sitemap.xml");
        }

        for (String sitemapUrl : sitemapUrls) {
            try {
                ResponseEntity<String> response = restTemplate.getForEntity(sitemapUrl, String.class);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    // Simple regex extraction of URLs
                    Pattern urlPattern = Pattern.compile("<loc>([^<]+)</loc>");
                    Matcher matcher = urlPattern.matcher(response.getBody());
                    while (matcher.find() && urls.size() < 100) {
                        urls.add(matcher.group(1));
                    }
                }
            } catch (Exception e) {
                log.debug("Could not fetch sitemap {}: {}", sitemapUrl, e.getMessage());
            }
        }

        return urls;
    }

    private boolean checkSsl(String url) {
        try {
            return url.toLowerCase().startsWith("https://");
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isSameDomain(String url, String baseUrl) {
        try {
            URL u1 = new URL(url);
            URL u2 = new URL(baseUrl);
            return u1.getHost().equalsIgnoreCase(u2.getHost());
        } catch (MalformedURLException e) {
            return false;
        }
    }

    private String normalizeUrl(String url) {
        // Remove fragment
        int hashIndex = url.indexOf('#');
        if (hashIndex > 0) {
            url = url.substring(0, hashIndex);
        }
        // Remove trailing slash for consistency
        return url.replaceAll("/$", "");
    }

    private String extractPath(String url) {
        try {
            return URI.create(url).getPath();
        } catch (Exception e) {
            return url;
        }
    }

    private String calculateHash(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().substring(0, 64);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== Inner Classes ====================

    private static class CrawlResult {
        String url;
        boolean success;
        String error;
        int statusCode;
        String contentType;
        int responseTimeMs;
        int pageSizeBytes;
        String content;

        // SEO elements
        String title;
        String metaDescription;
        String canonicalUrl;
        List<String> robotsDirectives;
        boolean isIndexable = true;

        // Headings
        String h1Text;
        int h1Count;
        int h2Count;
        int h3Count;

        // Content
        int wordCount;
        String contentHash;

        // Links
        Set<String> internalLinks = new HashSet<>();
        Set<String> externalLinks = new HashSet<>();

        // Images
        int imagesCount;
        int imagesWithoutAlt;

        // Schema
        boolean hasStructuredData;
    }

    private static class RobotsInfo {
        boolean found;
        String content;
        List<String> sitemapUrls = new ArrayList<>();
        List<String> disallowedPaths = new ArrayList<>();

        boolean isAllowed(String url) {
            if (disallowedPaths.isEmpty()) return true;
            try {
                String path = URI.create(url).getPath();
                for (String disallowed : disallowedPaths) {
                    if (path.startsWith(disallowed)) {
                        return false;
                    }
                }
            } catch (Exception e) {
                // Allow if we can't parse
            }
            return true;
        }
    }
}
