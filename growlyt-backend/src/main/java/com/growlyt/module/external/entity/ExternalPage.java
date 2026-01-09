package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Entity representing a crawled page from an external website.
 * Stores SEO elements, content analysis, and detected issues.
 */
@Entity
@Table(name = "external_pages",
        uniqueConstraints = @UniqueConstraint(columnNames = {"external_site_id", "url"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalPage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_site_id", nullable = false)
    private ExternalSite externalSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id")
    private ExternalSeoAudit audit;

    // ========== Page URL ==========

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(columnDefinition = "TEXT")
    private String path;

    // ========== HTTP Response ==========

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    @Column(name = "page_size_bytes")
    private Integer pageSizeBytes;

    // ========== SEO Elements ==========

    @Column(length = 500)
    private String title;

    @Column(name = "title_length")
    private Integer titleLength;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(name = "meta_description_length")
    private Integer metaDescriptionLength;

    @Column(name = "canonical_url", columnDefinition = "TEXT")
    private String canonicalUrl;

    @Type(ListArrayType.class)
    @Column(name = "robots_directives", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> robotsDirectives = new ArrayList<>();

    // ========== Heading Structure ==========

    @Column(name = "h1_text", columnDefinition = "TEXT")
    private String h1Text;

    @Column(name = "h1_count")
    @Builder.Default
    private Integer h1Count = 0;

    @Column(name = "h2_count")
    @Builder.Default
    private Integer h2Count = 0;

    @Column(name = "h3_count")
    @Builder.Default
    private Integer h3Count = 0;

    @Type(JsonType.class)
    @Column(name = "heading_structure", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> headingStructure = new HashMap<>();

    // ========== Content Analysis ==========

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "reading_time_minutes")
    private Integer readingTimeMinutes;

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    // ========== Links ==========

    @Column(name = "internal_links")
    @Builder.Default
    private Integer internalLinks = 0;

    @Column(name = "external_links")
    @Builder.Default
    private Integer externalLinks = 0;

    @Column(name = "broken_links")
    @Builder.Default
    private Integer brokenLinks = 0;

    // ========== Images ==========

    @Column(name = "images_count")
    @Builder.Default
    private Integer imagesCount = 0;

    @Column(name = "images_without_alt")
    @Builder.Default
    private Integer imagesWithoutAlt = 0;

    // ========== Technical ==========

    @Column(name = "is_indexable")
    @Builder.Default
    private Boolean isIndexable = true;

    @Column(name = "is_mobile_friendly")
    private Boolean isMobileFriendly;

    @Column(name = "has_structured_data")
    @Builder.Default
    private Boolean hasStructuredData = false;

    @Type(ListArrayType.class)
    @Column(name = "structured_data_types", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> structuredDataTypes = new ArrayList<>();

    // ========== Core Web Vitals ==========

    @Column(name = "lcp_value", precision = 10, scale = 2)
    private BigDecimal lcpValue; // Largest Contentful Paint

    @Column(name = "fid_value", precision = 10, scale = 2)
    private BigDecimal fidValue; // First Input Delay

    @Column(name = "cls_value", precision = 10, scale = 4)
    private BigDecimal clsValue; // Cumulative Layout Shift

    // ========== Issues ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> issues = new ArrayList<>();

    @Column(name = "issue_count")
    @Builder.Default
    private Integer issueCount = 0;

    // ========== Tracking ==========

    @Column(name = "first_crawled_at", updatable = false)
    @Builder.Default
    private Instant firstCrawledAt = Instant.now();

    @Column(name = "last_crawled_at")
    @Builder.Default
    private Instant lastCrawledAt = Instant.now();

    @Column(name = "crawl_count")
    @Builder.Default
    private Integer crawlCount = 1;

    // ========== Helper Methods ==========

    /**
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the external site ID.
     */
    public UUID getExternalSiteId() {
        return externalSite != null ? externalSite.getId() : null;
    }

    /**
     * Check if page has SEO issues.
     */
    public boolean hasIssues() {
        return issueCount != null && issueCount > 0;
    }

    /**
     * Check if page is a redirect.
     */
    public boolean isRedirect() {
        return statusCode != null && statusCode >= 300 && statusCode < 400;
    }

    /**
     * Check if page is an error.
     */
    public boolean isError() {
        return statusCode != null && statusCode >= 400;
    }

    /**
     * Check if page is successfully loaded.
     */
    public boolean isSuccess() {
        return statusCode != null && statusCode >= 200 && statusCode < 300;
    }

    /**
     * Add an issue to the page.
     */
    public void addIssue(Map<String, Object> issue) {
        if (this.issues == null) {
            this.issues = new ArrayList<>();
        }
        this.issues.add(issue);
        this.issueCount = this.issues.size();
    }

    /**
     * Update crawl metadata.
     */
    public void updateCrawlMetadata() {
        this.lastCrawledAt = Instant.now();
        this.crawlCount = (this.crawlCount != null ? this.crawlCount : 0) + 1;
    }

    /**
     * Calculate title length.
     */
    public void calculateTitleLength() {
        this.titleLength = title != null ? title.length() : 0;
    }

    /**
     * Calculate meta description length.
     */
    public void calculateMetaDescriptionLength() {
        this.metaDescriptionLength = metaDescription != null ? metaDescription.length() : 0;
    }

    /**
     * Calculate reading time from word count.
     */
    public void calculateReadingTime() {
        if (wordCount != null && wordCount > 0) {
            this.readingTimeMinutes = Math.max(1, wordCount / 200);
        }
    }

    /**
     * Check if Core Web Vitals pass thresholds.
     */
    public boolean hasgoodCoreWebVitals() {
        boolean lcpGood = lcpValue == null || lcpValue.compareTo(new BigDecimal("2.5")) <= 0;
        boolean fidGood = fidValue == null || fidValue.compareTo(new BigDecimal("100")) <= 0;
        boolean clsGood = clsValue == null || clsValue.compareTo(new BigDecimal("0.1")) <= 0;
        return lcpGood && fidGood && clsGood;
    }
}
