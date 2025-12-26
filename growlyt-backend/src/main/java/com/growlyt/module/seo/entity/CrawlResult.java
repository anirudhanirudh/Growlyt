package com.growlyt.module.seo.entity;

import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.*;

/**
 * Detailed page-level crawl result entity.
 */
@Entity
@Table(name = "crawl_results")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrawlResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id", nullable = false)
    private SeoAudit audit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id")
    private WebsitePage page;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "content_type", length = 100)
    private String contentType;

    // Page Data
    @Column(length = 500)
    private String title;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(name = "canonical_url", columnDefinition = "TEXT")
    private String canonicalUrl;

    @Type(ListArrayType.class)
    @Column(name = "robots_directives", columnDefinition = "text[]")
    @Builder.Default
    private List<String> robotsDirectives = new ArrayList<>();

    // Content
    @Column(name = "word_count")
    private Integer wordCount;

    @Type(JsonType.class)
    @Column(name = "heading_structure", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> headingStructure = new HashMap<>();

    @Column(name = "internal_links")
    @Builder.Default
    private Integer internalLinks = 0;

    @Column(name = "external_links")
    @Builder.Default
    private Integer externalLinks = 0;

    @Column(name = "images_count")
    @Builder.Default
    private Integer imagesCount = 0;

    @Column(name = "images_without_alt")
    @Builder.Default
    private Integer imagesWithoutAlt = 0;

    // Technical
    @Column(name = "page_size_bytes")
    private Integer pageSizeBytes;

    @Column(name = "load_time_ms")
    private Integer loadTimeMs;

    @Column(name = "is_mobile_friendly")
    private Boolean isMobileFriendly;

    @Column(name = "has_structured_data")
    private Boolean hasStructuredData;

    @Type(ListArrayType.class)
    @Column(name = "structured_data_types", columnDefinition = "text[]")
    @Builder.Default
    private List<String> structuredDataTypes = new ArrayList<>();

    // Linking
    @Column(name = "inbound_internal_links")
    @Builder.Default
    private Integer inboundInternalLinks = 0;

    @Column(name = "outbound_internal_links")
    @Builder.Default
    private Integer outboundInternalLinks = 0;

    @Column(name = "outbound_external_links")
    @Builder.Default
    private Integer outboundExternalLinks = 0;

    @Type(JsonType.class)
    @Column(name = "broken_links", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> brokenLinks = new ArrayList<>();

    // Security
    @Column(name = "has_https")
    private Boolean hasHttps;

    @Column(name = "has_mixed_content")
    private Boolean hasMixedContent;

    // Issues found on this page
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> issues = new ArrayList<>();

    @Column(name = "crawled_at")
    @Builder.Default
    private Instant crawledAt = Instant.now();
}
