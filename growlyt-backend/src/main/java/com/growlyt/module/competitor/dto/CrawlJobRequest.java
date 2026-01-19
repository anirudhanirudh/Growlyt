package com.growlyt.module.competitor.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for starting a competitor crawl job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrawlJobRequest {

    /**
     * Maximum number of pages to crawl (default: 500).
     */
    @Min(10)
    @Max(5000)
    private Integer maxPages;

    /**
     * Whether to respect robots.txt (default: true).
     */
    private Boolean respectRobotsTxt;

    /**
     * Custom crawl delay in milliseconds (default: 1000ms).
     */
    @Min(500)
    @Max(10000)
    private Integer crawlDelayMs;

    /**
     * Whether to force re-crawl even if recent content exists.
     */
    private Boolean forceFresh;

    /**
     * Whether to run content analysis after crawling (default: true).
     */
    private Boolean runAnalysis;
}
