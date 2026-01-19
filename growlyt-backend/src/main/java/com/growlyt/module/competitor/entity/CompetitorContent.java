package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing discovered competitor content.
 */
@Entity
@Table(name = "competitor_content",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "url"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetitorContent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(nullable = false, length = 2000)
    private String url;

    @Column(length = 500)
    private String title;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "content_type", columnDefinition = "competitor_content_type")
    @Builder.Default
    private CompetitorContentType contentType = CompetitorContentType.OTHER;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "discovered_at")
    @Builder.Default
    private Instant discoveredAt = Instant.now();

    @Column(name = "estimated_traffic")
    private Integer estimatedTraffic;

    @Column(name = "top_keyword")
    private String topKeyword;

    @Column(name = "keyword_count")
    private Integer keywordCount;

    @Column(name = "backlink_count")
    private Integer backlinkCount;

    @Type(JsonType.class)
    @Column(name = "social_shares", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> socialShares = new HashMap<>();

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "has_changed")
    @Builder.Default
    private Boolean hasChanged = false;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    // SEO Intelligence fields
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "search_intent", columnDefinition = "search_intent")
    private SearchIntent searchIntent;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "content_format", columnDefinition = "content_format")
    @Builder.Default
    private ContentFormat contentFormat = ContentFormat.OTHER;

    @Type(ListArrayType.class)
    @Column(name = "winning_patterns", columnDefinition = "text[]")
    @Builder.Default
    private List<String> winningPatterns = new ArrayList<>();

    @Column(name = "h1_heading", length = 500)
    private String h1Heading;

    @Type(ListArrayType.class)
    @Column(name = "h2_headings", columnDefinition = "text[]")
    @Builder.Default
    private List<String> h2Headings = new ArrayList<>();

    @Column(name = "canonical_url", length = 2000)
    private String canonicalUrl;

    @Type(ListArrayType.class)
    @Column(name = "schema_types", columnDefinition = "text[]")
    @Builder.Default
    private List<String> schemaTypes = new ArrayList<>();

    @Column(name = "internal_link_count")
    @Builder.Default
    private Integer internalLinkCount = 0;

    @Column(name = "external_link_count")
    @Builder.Default
    private Integer externalLinkCount = 0;

    @Column(name = "clean_body_text", columnDefinition = "TEXT")
    private String cleanBodyText;

    @Column(name = "author", length = 255)
    private String author;

    @Type(ListArrayType.class)
    @Column(name = "categories", columnDefinition = "text[]")
    @Builder.Default
    private List<String> categories = new ArrayList<>();

    @Type(ListArrayType.class)
    @Column(name = "tags", columnDefinition = "text[]")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @Column(name = "reading_time_minutes")
    private Integer readingTimeMinutes;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "is_indexable")
    @Builder.Default
    private Boolean isIndexable = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crawl_job_id")
    private CompetitorCrawlJob crawlJob;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Detect content type from URL.
     */
    public static CompetitorContentType detectContentType(String url) {
        String lowerUrl = url.toLowerCase();

        // Blog post indicators
        if (lowerUrl.contains("/blog/") ||
            lowerUrl.contains("/article/") ||
            lowerUrl.contains("/post/") ||
            lowerUrl.contains("/posts/") ||
            lowerUrl.contains("/news/") ||
            lowerUrl.matches(".*/(\\d{4})/(\\d{2})/.*") || // Date-based URLs like /2024/01/
            lowerUrl.matches(".*-(photos?|pictures?|images?).*") || // Photo galleries
            lowerUrl.matches(".*-\\d{4,}/?$") // Posts ending with numbers like wordpress IDs
        ) {
            return CompetitorContentType.BLOG;
        }

        if (lowerUrl.contains("/product/") || lowerUrl.contains("/products/") ||
            lowerUrl.contains("/shop/") || lowerUrl.contains("/store/")) {
            return CompetitorContentType.PRODUCT;
        }

        if (lowerUrl.contains("/service/") || lowerUrl.contains("/services/")) {
            return CompetitorContentType.SERVICE;
        }

        if (lowerUrl.contains("/case-study") || lowerUrl.contains("/case-studies")) {
            return CompetitorContentType.CASE_STUDY;
        }

        if (lowerUrl.contains("/landing/") || lowerUrl.contains("/lp/")) {
            return CompetitorContentType.LANDING_PAGE;
        }

        // Documentation and resources - classify as OTHER for now
        // (Could add these to enum later if needed)

        // If title indicates it's an article/post, classify as blog
        return CompetitorContentType.OTHER;
    }

    /**
     * Detect content type from URL and title together.
     */
    public static CompetitorContentType detectContentType(String url, String title) {
        CompetitorContentType typeFromUrl = detectContentType(url);

        // If URL detection found something specific, use it
        if (typeFromUrl != CompetitorContentType.OTHER) {
            return typeFromUrl;
        }

        // Use title to help classify
        if (title != null) {
            String lowerTitle = title.toLowerCase();

            // Common blog post title patterns
            if (lowerTitle.contains("how to") ||
                lowerTitle.contains("guide") ||
                lowerTitle.contains("tutorial") ||
                lowerTitle.contains("tips") ||
                lowerTitle.contains("best") ||
                lowerTitle.contains("top ") ||
                lowerTitle.matches(".*\\d+\\s+(ways|things|reasons|tips|ideas|examples).*")) {
                return CompetitorContentType.BLOG;
            }
        }

        return CompetitorContentType.OTHER;
    }

    /**
     * Calculate total social shares.
     */
    public int getTotalSocialShares() {
        return socialShares.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Calculate reading time based on word count (average 200 words per minute).
     */
    public void calculateReadingTime() {
        if (wordCount != null && wordCount > 0) {
            this.readingTimeMinutes = Math.max(1, wordCount / 200);
        }
    }

    /**
     * Check if content has FAQ schema.
     */
    public boolean hasFaqSchema() {
        return schemaTypes != null && schemaTypes.contains("FAQPage");
    }

    /**
     * Check if content has HowTo schema.
     */
    public boolean hasHowToSchema() {
        return schemaTypes != null && schemaTypes.contains("HowTo");
    }

    /**
     * Check if content has Article schema.
     */
    public boolean hasArticleSchema() {
        return schemaTypes != null && (
                schemaTypes.contains("Article") ||
                schemaTypes.contains("NewsArticle") ||
                schemaTypes.contains("BlogPosting")
        );
    }

    /**
     * Check if content has Breadcrumb schema.
     */
    public boolean hasBreadcrumbSchema() {
        return schemaTypes != null && schemaTypes.contains("BreadcrumbList");
    }

    /**
     * Add a winning pattern.
     */
    public void addWinningPattern(String pattern) {
        if (winningPatterns == null) {
            winningPatterns = new ArrayList<>();
        }
        if (!winningPatterns.contains(pattern)) {
            winningPatterns.add(pattern);
        }
    }

    /**
     * Check if this is a comparison article.
     */
    public boolean isComparisonContent() {
        return contentFormat == ContentFormat.COMPARISON ||
               (winningPatterns != null && winningPatterns.stream()
                   .anyMatch(p -> p.contains("vs") || p.contains("comparison")));
    }

    /**
     * Check if this is a how-to article.
     */
    public boolean isHowToContent() {
        return contentFormat == ContentFormat.HOW_TO ||
               contentFormat == ContentFormat.TUTORIAL;
    }

    /**
     * Check if this is a listicle.
     */
    public boolean isListicle() {
        return contentFormat == ContentFormat.LISTICLE ||
               (winningPatterns != null && winningPatterns.stream()
                   .anyMatch(p -> p.contains("best") || p.contains("top")));
    }

    /**
     * Get total link count.
     */
    public int getTotalLinkCount() {
        return (internalLinkCount != null ? internalLinkCount : 0) +
               (externalLinkCount != null ? externalLinkCount : 0);
    }

    /**
     * Check if content is comprehensive (long-form).
     */
    public boolean isComprehensive() {
        return wordCount != null && wordCount >= 2000;
    }

    /**
     * Check if content is thin.
     */
    public boolean isThinContent() {
        return wordCount != null && wordCount < 500;
    }
}
