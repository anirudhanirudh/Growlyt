package com.growlyt.module.competitor.service.crawler;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for discovering and parsing sitemaps to find content URLs.
 */
@Service
@Slf4j
public class SitemapDiscoveryService {

    private final WebClient webClient;

    private static final int MAX_URLS_PER_SITEMAP = 5000;
    private static final int MAX_SITEMAP_DEPTH = 3;

    public SitemapDiscoveryService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)) // 10MB for large sitemaps
                .build();
    }

    /**
     * Discover URLs from a list of sitemaps.
     *
     * @param sitemapUrls List of sitemap URLs to parse
     * @param maxUrls Maximum URLs to discover
     * @return List of discovered URLs with metadata
     */
    public List<DiscoveredUrl> discoverUrls(List<String> sitemapUrls, int maxUrls) {
        log.info("Starting URL discovery from {} sitemaps, max: {}", sitemapUrls.size(), maxUrls);
        log.info("Sitemap URLs to process: {}", sitemapUrls);

        Set<String> seenUrls = new HashSet<>();
        List<DiscoveredUrl> discovered = new ArrayList<>();

        for (String sitemapUrl : sitemapUrls) {
            if (discovered.size() >= maxUrls) {
                log.info("Reached max URLs limit ({}), stopping discovery", maxUrls);
                break;
            }

            log.info("Processing sitemap: {}", sitemapUrl);
            List<DiscoveredUrl> urls = parseSitemap(sitemapUrl, seenUrls, 0, maxUrls - discovered.size());
            log.info("Found {} URLs from sitemap: {}", urls.size(), sitemapUrl);
            discovered.addAll(urls);
        }

        log.info("Discovered {} unique URLs from {} sitemaps", discovered.size(), sitemapUrls.size());
        return discovered;
    }

    /**
     * Parse a sitemap URL recursively.
     */
    private List<DiscoveredUrl> parseSitemap(String sitemapUrl, Set<String> seenUrls, int depth, int maxUrls) {
        if (depth > MAX_SITEMAP_DEPTH || maxUrls <= 0) {
            log.info("Stopping sitemap parse: depth={}, maxUrls={}", depth, maxUrls);
            return Collections.emptyList();
        }

        log.info("Parsing sitemap: {} (depth: {}, maxUrls: {})", sitemapUrl, depth, maxUrls);

        try {
            String content = fetchSitemap(sitemapUrl);
            if (content == null || content.isBlank()) {
                log.warn("No content returned from sitemap: {}", sitemapUrl);
                return Collections.emptyList();
            }

            // Detect sitemap type
            if (content.contains("<sitemapindex")) {
                log.info("Detected sitemap index format at {}", sitemapUrl);
                return parseSitemapIndex(content, seenUrls, depth, maxUrls);
            } else if (content.contains("<urlset")) {
                log.info("Detected urlset format at {}", sitemapUrl);
                return parseUrlset(content, seenUrls, maxUrls);
            } else {
                log.warn("Unknown sitemap format at {} - first 500 chars: {}", sitemapUrl,
                        content.substring(0, Math.min(500, content.length())));
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("Error parsing sitemap {}: {}", sitemapUrl, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * Fetch sitemap content.
     */
    private String fetchSitemap(String sitemapUrl) {
        log.info("Fetching sitemap: {}", sitemapUrl);
        try {
            String content = webClient.get()
                    .uri(sitemapUrl)
                    .header("User-Agent", "GrowlytBot/1.0 (+https://growlyt.site/bot)")
                    .header("Accept", "application/xml, text/xml, */*")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(60))
                    .onErrorResume(e -> {
                        log.warn("Failed to fetch sitemap {}: {}", sitemapUrl, e.getMessage());
                        return Mono.empty();
                    })
                    .block();

            if (content != null && !content.isBlank()) {
                log.info("Fetched sitemap {} - {} bytes", sitemapUrl, content.length());
            } else {
                log.warn("Sitemap {} returned empty content", sitemapUrl);
            }
            return content;
        } catch (Exception e) {
            log.error("Error fetching sitemap {}: {}", sitemapUrl, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Parse a sitemap index file.
     */
    private List<DiscoveredUrl> parseSitemapIndex(String content, Set<String> seenUrls, int depth, int maxUrls) {
        List<DiscoveredUrl> urls = new ArrayList<>();

        try {
            Document doc = Jsoup.parse(content, "", Parser.xmlParser());
            Elements sitemaps = doc.select("sitemap");

            for (Element sitemap : sitemaps) {
                if (urls.size() >= maxUrls) {
                    break;
                }

                String loc = sitemap.select("loc").text().trim();
                if (!loc.isEmpty() && !seenUrls.contains(loc)) {
                    seenUrls.add(loc);
                    List<DiscoveredUrl> childUrls = parseSitemap(loc, seenUrls, depth + 1, maxUrls - urls.size());
                    urls.addAll(childUrls);
                }
            }
        } catch (Exception e) {
            log.error("Error parsing sitemap index: {}", e.getMessage());
        }

        return urls;
    }

    /**
     * Parse a URL set sitemap.
     */
    private List<DiscoveredUrl> parseUrlset(String content, Set<String> seenUrls, int maxUrls) {
        List<DiscoveredUrl> urls = new ArrayList<>();

        try {
            Document doc = Jsoup.parse(content, "", Parser.xmlParser());
            Elements urlElements = doc.select("url");

            for (Element urlElement : urlElements) {
                if (urls.size() >= maxUrls || urls.size() >= MAX_URLS_PER_SITEMAP) {
                    break;
                }

                String loc = urlElement.select("loc").text().trim();
                if (loc.isEmpty() || seenUrls.contains(loc)) {
                    continue;
                }

                // Filter to content URLs (skip images, videos, etc.)
                if (!isContentUrl(loc)) {
                    continue;
                }

                seenUrls.add(loc);

                DiscoveredUrl discovered = new DiscoveredUrl();
                discovered.url = loc;
                discovered.source = "SITEMAP";

                // Parse optional fields
                String lastmod = urlElement.select("lastmod").text().trim();
                if (!lastmod.isEmpty()) {
                    discovered.lastModified = parseDate(lastmod);
                }

                String changefreq = urlElement.select("changefreq").text().trim();
                if (!changefreq.isEmpty()) {
                    discovered.changeFrequency = changefreq;
                }

                String priority = urlElement.select("priority").text().trim();
                if (!priority.isEmpty()) {
                    try {
                        discovered.priority = Double.parseDouble(priority);
                    } catch (NumberFormatException ignored) {}
                }

                urls.add(discovered);
            }
        } catch (Exception e) {
            log.error("Error parsing URL set: {}", e.getMessage());
        }

        return urls;
    }

    /**
     * Check if URL is a content URL (not an image, video, etc.).
     */
    private boolean isContentUrl(String url) {
        String lower = url.toLowerCase();

        // Skip media files
        if (lower.matches(".*\\.(jpg|jpeg|png|gif|webp|svg|ico|pdf|mp4|mp3|avi|mov|webm|zip|tar|gz)$")) {
            return false;
        }

        // Skip obvious non-content paths
        if (lower.contains("/wp-content/uploads/") ||
            lower.contains("/assets/") ||
            lower.contains("/static/") ||
            lower.contains("/media/") ||
            lower.contains("/images/") ||
            lower.contains("/cdn/")) {
            return false;
        }

        return true;
    }

    /**
     * Parse ISO date string.
     */
    private Instant parseDate(String dateStr) {
        try {
            // Handle various date formats
            if (dateStr.length() == 10) {
                // YYYY-MM-DD
                return java.time.LocalDate.parse(dateStr).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
            } else if (dateStr.contains("T")) {
                // ISO 8601 with time
                return java.time.OffsetDateTime.parse(dateStr).toInstant();
            }
        } catch (Exception e) {
            log.debug("Could not parse date: {}", dateStr);
        }
        return null;
    }

    /**
     * Filter URLs to prioritize content likely to be blog/article content.
     */
    public List<DiscoveredUrl> filterContentUrls(List<DiscoveredUrl> urls) {
        return urls.stream()
                .filter(url -> isLikelyContentUrl(url.url))
                .sorted((a, b) -> {
                    // Prioritize by: lastmod (recent), priority, URL pattern
                    if (a.lastModified != null && b.lastModified != null) {
                        return b.lastModified.compareTo(a.lastModified);
                    }
                    if (a.priority != null && b.priority != null) {
                        return b.priority.compareTo(a.priority);
                    }
                    // Blog/article URLs get higher priority
                    int aScore = getContentPatternScore(a.url);
                    int bScore = getContentPatternScore(b.url);
                    return Integer.compare(bScore, aScore);
                })
                .collect(Collectors.toList());
    }

    /**
     * Check if URL is likely a content page.
     */
    private boolean isLikelyContentUrl(String url) {
        String lower = url.toLowerCase();

        // Skip utility pages first
        if (lower.contains("/tag/") ||
            lower.contains("/category/") ||
            lower.contains("/author/") ||
            lower.contains("/page/") ||
            lower.contains("/feed/") ||
            lower.contains("/search") ||
            lower.contains("/login") ||
            lower.contains("/signup") ||
            lower.contains("/cart") ||
            lower.contains("/checkout") ||
            lower.contains("/account") ||
            lower.contains("/privacy") ||
            lower.contains("/terms") ||
            lower.contains("/contact") ||
            lower.contains("/about-us") ||
            lower.contains("/wp-admin") ||
            lower.contains("/wp-content") ||
            lower.contains("/wp-includes") ||
            lower.matches(".*/page/\\d+/?$") || // Pagination like /page/2/
            lower.matches(".*/\\d+/?$")) { // Numeric pagination
            return false;
        }

        // Check if it's just the homepage (root URL)
        try {
            java.net.URL parsedUrl = new java.net.URL(url);
            String path = parsedUrl.getPath();
            // Skip if path is empty or just "/"
            if (path == null || path.isEmpty() || path.equals("/")) {
                return false;
            }
        } catch (Exception e) {
            // If URL parsing fails, continue with other checks
        }

        // Accept all other URLs - most sites have content at various paths
        return true;
    }

    /**
     * Score URL based on content patterns.
     */
    private int getContentPatternScore(String url) {
        int score = 0;
        String lower = url.toLowerCase();

        if (lower.contains("/blog/")) score += 3;
        if (lower.contains("/article/")) score += 3;
        if (lower.contains("/guide/")) score += 2;
        if (lower.contains("/how-to")) score += 2;
        if (lower.contains("/tutorial")) score += 2;
        if (lower.contains("/learn/")) score += 1;
        if (lower.contains("/resources/")) score += 1;

        // Longer paths often indicate deeper content
        int pathDepth = url.split("/").length - 3;
        score += Math.min(pathDepth, 2);

        return score;
    }

    /**
     * Represents a discovered URL with metadata.
     */
    public static class DiscoveredUrl {
        public String url;
        public String source; // SITEMAP, ROBOTS, CRAWL
        public Instant lastModified;
        public String changeFrequency;
        public Double priority;

        @Override
        public String toString() {
            return url;
        }
    }
}
