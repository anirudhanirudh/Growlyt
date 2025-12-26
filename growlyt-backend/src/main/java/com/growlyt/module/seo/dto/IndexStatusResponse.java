package com.growlyt.module.seo.dto;

import com.growlyt.module.seo.entity.IndexState;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class IndexStatusResponse {
    private UUID id;
    private UUID websiteId;
    private UUID pageId;
    private String url;

    private Boolean isIndexed;
    private IndexState indexState;
    private String coverageState;

    private Instant lastCrawlTime;
    private Boolean crawlAllowed;
    private Boolean indexingAllowed;
    private String robotsTxtState;
    private String canonicalUrl;

    private List<String> indexingIssues;

    private Instant lastIndexingRequestAt;
    private String indexingRequestStatus;

    private Instant checkedAt;
    private Instant createdAt;
}
