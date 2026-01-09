package com.growlyt.module.external.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for External Page API operations.
 */
public class ExternalPageDto {

    /**
     * Page response with all details.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "External page response")
    public static class Response {

        @Schema(description = "Page ID")
        private UUID id;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Site name")
        private String siteName;

        @Schema(description = "Audit ID")
        private UUID auditId;

        // URL Information
        @Schema(description = "Page URL")
        private String url;

        @Schema(description = "Page path")
        private String path;

        // HTTP Response
        @Schema(description = "HTTP status code")
        private Integer statusCode;

        @Schema(description = "Content type")
        private String contentType;

        @Schema(description = "Response time in ms")
        private Integer responseTimeMs;

        @Schema(description = "Page size in bytes")
        private Integer pageSizeBytes;

        // SEO Elements
        @Schema(description = "Page title")
        private String title;

        @Schema(description = "Title length")
        private Integer titleLength;

        @Schema(description = "Meta description")
        private String metaDescription;

        @Schema(description = "Meta description length")
        private Integer metaDescriptionLength;

        @Schema(description = "Canonical URL")
        private String canonicalUrl;

        @Schema(description = "Robots directives")
        private List<String> robotsDirectives;

        // Headings
        @Schema(description = "H1 text")
        private String h1Text;

        @Schema(description = "H1 count")
        private Integer h1Count;

        @Schema(description = "H2 count")
        private Integer h2Count;

        @Schema(description = "H3 count")
        private Integer h3Count;

        @Schema(description = "Heading structure")
        private Map<String, Object> headingStructure;

        // Content
        @Schema(description = "Word count")
        private Integer wordCount;

        @Schema(description = "Reading time in minutes")
        private Integer readingTimeMinutes;

        // Links
        @Schema(description = "Internal links count")
        private Integer internalLinks;

        @Schema(description = "External links count")
        private Integer externalLinks;

        @Schema(description = "Broken links count")
        private Integer brokenLinks;

        // Images
        @Schema(description = "Images count")
        private Integer imagesCount;

        @Schema(description = "Images without alt text")
        private Integer imagesWithoutAlt;

        // Technical
        @Schema(description = "Is indexable")
        private Boolean isIndexable;

        @Schema(description = "Is mobile friendly")
        private Boolean isMobileFriendly;

        @Schema(description = "Has structured data")
        private Boolean hasStructuredData;

        @Schema(description = "Structured data types")
        private List<String> structuredDataTypes;

        // Core Web Vitals
        @Schema(description = "Core Web Vitals")
        private CoreWebVitals coreWebVitals;

        // Issues
        @Schema(description = "Issues on this page")
        private List<Map<String, Object>> issues;

        @Schema(description = "Issue count")
        private Integer issueCount;

        // Tracking
        @Schema(description = "First crawled at")
        private Instant firstCrawledAt;

        @Schema(description = "Last crawled at")
        private Instant lastCrawledAt;

        @Schema(description = "Crawl count")
        private Integer crawlCount;
    }

    /**
     * Core Web Vitals data.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Core Web Vitals")
    public static class CoreWebVitals {

        @Schema(description = "Largest Contentful Paint (seconds)")
        private BigDecimal lcp;

        @Schema(description = "LCP rating")
        private String lcpRating; // GOOD, NEEDS_IMPROVEMENT, POOR

        @Schema(description = "First Input Delay (ms)")
        private BigDecimal fid;

        @Schema(description = "FID rating")
        private String fidRating;

        @Schema(description = "Cumulative Layout Shift")
        private BigDecimal cls;

        @Schema(description = "CLS rating")
        private String clsRating;

        @Schema(description = "Overall rating")
        private String overallRating;
    }

    /**
     * Page list item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Page list item")
    public static class ListItem {

        @Schema(description = "Page ID")
        private UUID id;

        @Schema(description = "Page URL")
        private String url;

        @Schema(description = "Page path")
        private String path;

        @Schema(description = "Page title")
        private String title;

        @Schema(description = "HTTP status code")
        private Integer statusCode;

        @Schema(description = "Response time ms")
        private Integer responseTimeMs;

        @Schema(description = "Word count")
        private Integer wordCount;

        @Schema(description = "Issue count")
        private Integer issueCount;

        @Schema(description = "Is indexable")
        private Boolean isIndexable;

        @Schema(description = "Last crawled at")
        private Instant lastCrawledAt;
    }

    /**
     * Page filter parameters.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Page filter parameters")
    public static class FilterParams {

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Audit ID")
        private UUID auditId;

        @Schema(description = "Has issues filter")
        private Boolean hasIssues;

        @Schema(description = "Status code filter")
        private Integer statusCode;

        @Schema(description = "Is indexable filter")
        private Boolean isIndexable;

        @Schema(description = "URL search pattern")
        private String urlPattern;
    }

    /**
     * Page statistics.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Page statistics")
    public static class PageStats {

        @Schema(description = "Total pages")
        private Long totalPages;

        @Schema(description = "Pages with issues")
        private Long pagesWithIssues;

        @Schema(description = "Indexable pages")
        private Long indexablePages;

        @Schema(description = "Average response time ms")
        private Double averageResponseTime;

        @Schema(description = "Total word count")
        private Long totalWordCount;

        @Schema(description = "Pages by status code")
        private StatusCodeBreakdown statusCodeBreakdown;
    }

    /**
     * Status code breakdown.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Status code breakdown")
    public static class StatusCodeBreakdown {

        @Schema(description = "2xx responses")
        private Long success;

        @Schema(description = "3xx responses")
        private Long redirect;

        @Schema(description = "4xx responses")
        private Long clientError;

        @Schema(description = "5xx responses")
        private Long serverError;
    }
}
