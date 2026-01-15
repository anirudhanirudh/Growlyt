package com.growlyt.module.external.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTOs for Unified Site abstraction (BE-356).
 * These DTOs present a unified view of both Growlyt-hosted and external sites.
 */
public class UnifiedSiteDto {

    /**
     * Hosting type enum.
     */
    public enum HostingType {
        GROWLYT,
        EXTERNAL
    }

    /**
     * Platform type enum for external sites.
     */
    public enum PlatformType {
        WORDPRESS,
        WIX,
        SHOPIFY,
        WEBFLOW,
        SQUARESPACE,
        GHOST,
        CUSTOM,
        HEADLESS
    }

    /**
     * Unified site response - works for both Growlyt and external sites.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Response {
        private UUID id;
        private UUID organizationId;
        private String name;
        private String url;
        private HostingType hostingType;
        private PlatformType platformType; // null for Growlyt sites
        private Boolean isActive;
        private Boolean isVerified;

        // SEO Metrics (unified across both types)
        private Integer seoScore;
        private Integer technicalScore;
        private Integer contentScore;
        private Instant lastAuditAt;
        private Integer totalIssues;
        private Integer criticalIssues;

        // Lead Metrics (unified)
        private Integer leadCount;
        private Integer newLeadsToday;

        // Content Metrics (unified)
        private Integer publishedContentCount;
        private Instant lastPublishAt;

        // Analytics (unified via GA4/GSC)
        private Boolean ga4Connected;
        private Boolean gscConnected;
        private Integer pageViews30d;
        private Integer sessions30d;

        // CMS Connection (external sites only)
        private Boolean isCmsConnected;
        private String cmsConnectionStatus;

        // Metadata
        private Instant createdAt;
        private Instant updatedAt;
    }

    /**
     * Site selector dropdown item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectorItem {
        private UUID id;
        private String name;
        private String url;
        private HostingType hostingType;
        private PlatformType platformType;
        private String badge; // e.g., "[G]", "[WP]", "[Shopify]"
    }

    /**
     * Site selector response with grouped items.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectorResponse {
        private List<SelectorItem> allSites;
        private List<SelectorItem> growlytSites;
        private List<SelectorItem> externalSites;
        private Integer totalCount;
        private Integer growlytCount;
        private Integer externalCount;
    }

    /**
     * Sites list request filters.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ListFilters {
        private HostingType hostingType; // null = ALL
        private PlatformType platformType;
        private Boolean activeOnly;
        private Boolean verifiedOnly;
        private String searchQuery;
    }

    /**
     * Sites summary for dashboard.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Integer totalSites;
        private Integer growlytSites;
        private Integer externalSites;
        private Integer activeSites;
        private Integer needsAttention; // sites with issues or disconnected CMS

        // Aggregated SEO metrics
        private Integer avgSeoScore;
        private Integer totalIssues;
        private Integer totalCriticalIssues;

        // Aggregated lead metrics
        private Integer totalLeads;
        private Integer newLeadsToday;

        // By platform breakdown
        private Integer wordpressSites;
        private Integer shopifySites;
        private Integer wixSites;
        private Integer customSites;
    }

    /**
     * Quick actions available for a site.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuickActions {
        private UUID siteId;
        private HostingType hostingType;

        // Available actions
        private Boolean canRunSeoAudit;
        private Boolean canPublishContent;
        private Boolean canViewLeads;
        private Boolean canViewAnalytics;
        private Boolean canManageCompetitors;
        private Boolean canGenerateReports;

        // Action URLs
        private String seoUrl;
        private String contentUrl;
        private String leadsUrl;
        private String analyticsUrl;
        private String competitorsUrl;
        private String reportsUrl;
    }
}
