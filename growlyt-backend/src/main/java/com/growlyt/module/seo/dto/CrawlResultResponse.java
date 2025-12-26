package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class CrawlResultResponse {
    private UUID id;
    private UUID auditId;
    private UUID pageId;
    private String url;
    private Integer statusCode;
    private String contentType;

    // Page Data
    private String title;
    private String metaDescription;
    private String canonicalUrl;
    private List<String> robotsDirectives;

    // Content
    private Integer wordCount;
    private Map<String, Object> headingStructure;
    private Integer internalLinks;
    private Integer externalLinks;
    private Integer imagesCount;
    private Integer imagesWithoutAlt;

    // Technical
    private Integer pageSizeBytes;
    private Integer loadTimeMs;
    private Boolean isMobileFriendly;
    private Boolean hasStructuredData;
    private List<String> structuredDataTypes;

    // Linking
    private Integer inboundInternalLinks;
    private Integer outboundInternalLinks;
    private Integer outboundExternalLinks;
    private List<Map<String, Object>> brokenLinks;

    // Security
    private Boolean hasHttps;
    private Boolean hasMixedContent;

    // Issues
    private List<Map<String, Object>> issues;

    private Instant crawledAt;
}
