package com.growlyt.module.competitor.service.crawler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for parsing robots.txt files to discover sitemaps and crawl rules.
 */
@Service
@Slf4j
public class RobotsTxtParserService {

    private final WebClient webClient;

    private static final Pattern SITEMAP_PATTERN = Pattern.compile("^Sitemap:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern USER_AGENT_PATTERN = Pattern.compile("^User-agent:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DISALLOW_PATTERN = Pattern.compile("^Disallow:\\s*(.*)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ALLOW_PATTERN = Pattern.compile("^Allow:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern CRAWL_DELAY_PATTERN = Pattern.compile("^Crawl-delay:\\s*(\\d+)$", Pattern.CASE_INSENSITIVE);

    public RobotsTxtParserService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024)) // 1MB
                .build();
    }

    /**
     * Fetch and parse robots.txt for a domain.
     * Tries both with and without www prefix.
     *
     * @param domain The domain to fetch robots.txt from
     * @return RobotsInfo containing sitemaps and crawl rules
     */
    public RobotsInfo parseRobotsTxt(String domain) {
        // Try the original domain first
        String normalizedDomain = normalizeUrl(domain);
        RobotsInfo info = tryFetchRobotsTxt(normalizedDomain, domain);

        // If no sitemaps found and domain doesn't have www, try with www
        if (info.sitemaps.isEmpty() && !domain.toLowerCase().startsWith("www.")) {
            String wwwDomain = "www." + domain.replaceFirst("^(https?://)?", "");
            String wwwNormalized = normalizeUrl(wwwDomain);
            log.info("No sitemaps found, trying with www: {}", wwwNormalized);
            RobotsInfo wwwInfo = tryFetchRobotsTxt(wwwNormalized, wwwDomain);
            if (!wwwInfo.sitemaps.isEmpty()) {
                log.info("Found {} sitemaps with www prefix", wwwInfo.sitemaps.size());
                return wwwInfo;
            }
        }

        // If still no sitemaps and domain has www, try without www
        if (info.sitemaps.isEmpty() && domain.toLowerCase().contains("www.")) {
            String noWwwDomain = domain.replaceFirst("(?i)www\\.", "");
            String noWwwNormalized = normalizeUrl(noWwwDomain);
            log.info("No sitemaps found, trying without www: {}", noWwwNormalized);
            RobotsInfo noWwwInfo = tryFetchRobotsTxt(noWwwNormalized, noWwwDomain);
            if (!noWwwInfo.sitemaps.isEmpty()) {
                log.info("Found {} sitemaps without www prefix", noWwwInfo.sitemaps.size());
                return noWwwInfo;
            }
        }

        return info;
    }

    /**
     * Try to fetch robots.txt from a specific URL.
     */
    private RobotsInfo tryFetchRobotsTxt(String baseUrl, String domain) {
        String robotsUrl = baseUrl + "/robots.txt";
        log.info("Fetching robots.txt from: {}", robotsUrl);

        try {
            String content = webClient.get()
                    .uri(robotsUrl)
                    .header("User-Agent", "GrowlytBot/1.0 (+https://growlyt.site/bot)")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .onErrorResume(e -> {
                        log.warn("Failed to fetch robots.txt from {}: {}", robotsUrl, e.getMessage());
                        return Mono.just("");
                    })
                    .block();

            return parseContent(content, domain);
        } catch (Exception e) {
            log.error("Error parsing robots.txt for {}: {}", domain, e.getMessage());
            return RobotsInfo.empty();
        }
    }

    /**
     * Parse robots.txt content.
     */
    private RobotsInfo parseContent(String content, String domain) {
        if (content == null || content.isBlank()) {
            return RobotsInfo.empty();
        }

        RobotsInfo info = new RobotsInfo();
        String[] lines = content.split("\\r?\\n");

        String currentUserAgent = null;
        List<String> currentDisallows = new ArrayList<>();
        List<String> currentAllows = new ArrayList<>();
        Integer currentCrawlDelay = null;

        for (String line : lines) {
            line = line.trim();

            // Skip comments and empty lines
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            // Check for sitemap
            Matcher sitemapMatcher = SITEMAP_PATTERN.matcher(line);
            if (sitemapMatcher.matches()) {
                String sitemapUrl = sitemapMatcher.group(1).trim();
                info.sitemaps.add(sitemapUrl);
                continue;
            }

            // Check for user-agent
            Matcher userAgentMatcher = USER_AGENT_PATTERN.matcher(line);
            if (userAgentMatcher.matches()) {
                // Save previous user-agent rules
                if (currentUserAgent != null) {
                    saveUserAgentRules(info, currentUserAgent, currentDisallows, currentAllows, currentCrawlDelay);
                }

                currentUserAgent = userAgentMatcher.group(1).trim();
                currentDisallows = new ArrayList<>();
                currentAllows = new ArrayList<>();
                currentCrawlDelay = null;
                continue;
            }

            // Check for disallow
            Matcher disallowMatcher = DISALLOW_PATTERN.matcher(line);
            if (disallowMatcher.matches() && currentUserAgent != null) {
                String path = disallowMatcher.group(1).trim();
                if (!path.isEmpty()) {
                    currentDisallows.add(path);
                }
                continue;
            }

            // Check for allow
            Matcher allowMatcher = ALLOW_PATTERN.matcher(line);
            if (allowMatcher.matches() && currentUserAgent != null) {
                currentAllows.add(allowMatcher.group(1).trim());
                continue;
            }

            // Check for crawl-delay
            Matcher crawlDelayMatcher = CRAWL_DELAY_PATTERN.matcher(line);
            if (crawlDelayMatcher.matches() && currentUserAgent != null) {
                currentCrawlDelay = Integer.parseInt(crawlDelayMatcher.group(1));
            }
        }

        // Save last user-agent rules
        if (currentUserAgent != null) {
            saveUserAgentRules(info, currentUserAgent, currentDisallows, currentAllows, currentCrawlDelay);
        }

        // If no sitemaps found, try common locations
        if (info.sitemaps.isEmpty()) {
            info.sitemaps.addAll(getCommonSitemapUrls(domain));
        }

        // Get effective crawl delay for our bot or *
        info.crawlDelay = info.userAgentRules.getOrDefault("GrowlytBot",
                info.userAgentRules.getOrDefault("*", new UserAgentRules())).crawlDelay;

        log.info("Parsed robots.txt for {}: {} sitemaps, crawl-delay: {}",
                domain, info.sitemaps.size(), info.crawlDelay);

        return info;
    }

    private void saveUserAgentRules(RobotsInfo info, String userAgent,
            List<String> disallows, List<String> allows, Integer crawlDelay) {
        UserAgentRules rules = new UserAgentRules();
        rules.disallowedPaths = new ArrayList<>(disallows);
        rules.allowedPaths = new ArrayList<>(allows);
        rules.crawlDelay = crawlDelay;
        info.userAgentRules.put(userAgent, rules);

        // Add to global disallowed paths for * or our bot
        if ("*".equals(userAgent) || userAgent.toLowerCase().contains("growlyt")) {
            info.disallowedPaths.addAll(disallows);
        }
    }

    /**
     * Get common sitemap URLs to try if none found in robots.txt.
     */
    private List<String> getCommonSitemapUrls(String domain) {
        String baseUrl = normalizeUrl(domain);
        return Arrays.asList(
                baseUrl + "/sitemap.xml",
                baseUrl + "/sitemap_index.xml",
                baseUrl + "/sitemap-index.xml",
                baseUrl + "/sitemaps/sitemap.xml",
                baseUrl + "/blog/sitemap.xml",
                baseUrl + "/post-sitemap.xml"
        );
    }

    /**
     * Check if a URL is allowed by robots.txt rules.
     */
    public boolean isAllowed(RobotsInfo info, String url) {
        if (info == null || info.disallowedPaths.isEmpty()) {
            return true;
        }

        try {
            java.net.URL parsedUrl = new java.net.URL(url);
            String path = parsedUrl.getPath();
            if (path == null || path.isEmpty()) {
                path = "/";
            }

            // Check disallowed paths
            for (String disallowed : info.disallowedPaths) {
                if (pathMatches(path, disallowed)) {
                    // Check if there's a more specific allow rule
                    UserAgentRules rules = info.userAgentRules.getOrDefault("*", new UserAgentRules());
                    for (String allowed : rules.allowedPaths) {
                        if (pathMatches(path, allowed) && allowed.length() > disallowed.length()) {
                            return true;
                        }
                    }
                    return false;
                }
            }
        } catch (Exception e) {
            log.warn("Error checking robots.txt rules for {}: {}", url, e.getMessage());
        }

        return true;
    }

    private boolean pathMatches(String path, String pattern) {
        if (pattern.endsWith("*")) {
            return path.startsWith(pattern.substring(0, pattern.length() - 1));
        }
        return path.startsWith(pattern);
    }

    private String normalizeUrl(String domain) {
        if (!domain.startsWith("http://") && !domain.startsWith("https://")) {
            domain = "https://" + domain;
        }
        return domain.replaceAll("/+$", "");
    }

    /**
     * Convert RobotsInfo to a Map for JSON storage.
     */
    public Map<String, Object> toMap(RobotsInfo info) {
        Map<String, Object> map = new HashMap<>();
        map.put("sitemaps", info.sitemaps);
        map.put("disallowedPaths", info.disallowedPaths);
        map.put("crawlDelay", info.crawlDelay);

        Map<String, Object> userAgentMap = new HashMap<>();
        for (Map.Entry<String, UserAgentRules> entry : info.userAgentRules.entrySet()) {
            Map<String, Object> rulesMap = new HashMap<>();
            rulesMap.put("disallowed", entry.getValue().disallowedPaths);
            rulesMap.put("allowed", entry.getValue().allowedPaths);
            rulesMap.put("crawlDelay", entry.getValue().crawlDelay);
            userAgentMap.put(entry.getKey(), rulesMap);
        }
        map.put("userAgentRules", userAgentMap);

        return map;
    }

    /**
     * Represents parsed robots.txt information.
     */
    public static class RobotsInfo {
        public List<String> sitemaps = new ArrayList<>();
        public List<String> disallowedPaths = new ArrayList<>();
        public Map<String, UserAgentRules> userAgentRules = new HashMap<>();
        public Integer crawlDelay;

        public static RobotsInfo empty() {
            return new RobotsInfo();
        }
    }

    /**
     * Rules for a specific user-agent.
     */
    public static class UserAgentRules {
        public List<String> disallowedPaths = new ArrayList<>();
        public List<String> allowedPaths = new ArrayList<>();
        public Integer crawlDelay;
    }
}
