package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.GenerationStatus;
import com.growlyt.module.website.entity.WebsiteStatus;
import com.growlyt.module.website.entity.WebsiteType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for website details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebsiteResponse {

    private UUID id;
    private UUID organizationId;
    private UUID businessProfileId;

    // Basic Info
    private String name;
    private WebsiteType type;
    private String description;

    // Domain
    private String subdomain;
    private String customDomain;

    // Theme
    private ThemeSummary theme;
    private Map<String, Object> themeSettings;
    private Map<String, String> brandColors;
    private Map<String, Object> typography;
    private String customCss;

    // SEO
    private SeoSettings seo;

    // Analytics
    private AnalyticsSettings analytics;

    // Generation
    private GenerationStatus generationStatus;
    private String generationTaskId;
    private Integer generationProgress;
    private String generationCurrentStep;
    private Instant generatedAt;

    // Status
    private WebsiteStatus status;
    private Instant publishedAt;
    private Instant lastPublishedAt;
    private Integer publishedVersion;

    // URLs
    private String previewUrl;
    private String liveUrl;

    // Pages (summary)
    private List<PageSummary> pages;
    private int pageCount;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Theme summary DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ThemeSummary {
        private UUID id;
        private String name;
        private String slug;
        private String previewImageUrl;
    }

    /**
     * SEO settings DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoSettings {
        private String siteTitle;
        private String siteDescription;
        private String faviconUrl;
        private String ogImageUrl;
        private String robotsTxt;
        private String sitemapUrl;
    }

    /**
     * Analytics settings DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalyticsSettings {
        private String googleAnalyticsId;
        private String googleTagManagerId;
        private String facebookPixelId;
        private String customHeadScripts;
        private String customBodyScripts;
    }

    /**
     * Page summary DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageSummary {
        private UUID id;
        private String title;
        private String slug;
        private String pageType;
        private String status;
        private Boolean isInNavigation;
        private Integer sortOrder;
        private Boolean hasUnpublishedChanges;
    }
}
