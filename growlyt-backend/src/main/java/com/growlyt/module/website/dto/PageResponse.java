package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.PageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Full page response DTO with all details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse {

    private UUID id;
    private UUID websiteId;

    // Basic Info
    private String title;
    private String slug;
    private String pageType;
    private String description;

    // Content
    private Map<String, Object> content;
    private String htmlContent;

    // SEO
    private SeoSettings seo;

    // Template
    private TemplateInfo template;

    // Hierarchy
    private HierarchyInfo hierarchy;

    // Navigation
    private NavigationInfo navigation;

    // Status
    private PageStatus status;
    private Integer version;
    private Integer publishedVersion;
    private Boolean hasUnpublishedChanges;
    private Instant publishedAt;

    // Section count
    private Integer sectionCount;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * SEO settings DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoSettings {
        private String metaTitle;
        private String metaDescription;
        private String ogTitle;
        private String ogDescription;
        private String ogImageUrl;
        private String canonicalUrl;
        private Boolean noIndex;
    }

    /**
     * Template info DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateInfo {
        private String id;
        private String name;
        private Map<String, Object> settings;
    }

    /**
     * Hierarchy info DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HierarchyInfo {
        private UUID parentId;
        private String parentTitle;
        private List<ChildPageInfo> children;
    }

    /**
     * Child page info DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChildPageInfo {
        private UUID id;
        private String title;
        private String slug;
        private Integer sortOrder;
    }

    /**
     * Navigation info DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NavigationInfo {
        private Boolean isInNavigation;
        private String label;
        private Integer sortOrder;
    }
}
