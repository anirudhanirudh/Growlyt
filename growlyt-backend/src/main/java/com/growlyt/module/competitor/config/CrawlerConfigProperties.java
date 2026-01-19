package com.growlyt.module.competitor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the SEO crawler.
 */
@Data
@Component
@ConfigurationProperties(prefix = "growlyt.crawler")
public class CrawlerConfigProperties {

    /**
     * User agent string for HTTP requests.
     */
    private String userAgent = "GrowlytBot/1.0 (+https://growlyt.site/bot)";

    /**
     * Default delay between requests in milliseconds.
     */
    private int defaultDelayMs = 1000;

    /**
     * Maximum pages to crawl per job.
     */
    private int maxPagesPerCrawl = 500;

    /**
     * Whether to respect robots.txt directives.
     */
    private boolean respectRobotsTxt = true;

    /**
     * Connection timeout in milliseconds.
     */
    private int connectionTimeoutMs = 30000;

    /**
     * Maximum concurrent domain crawls.
     */
    private int maxConcurrentDomains = 3;

    /**
     * Maximum retry attempts for failed requests.
     */
    private int maxRetries = 3;

    /**
     * Delay between retry attempts in milliseconds.
     */
    private int retryDelayMs = 5000;
}
