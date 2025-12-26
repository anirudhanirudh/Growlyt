package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentStatus;
import com.growlyt.module.content.entity.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleResponse {
    private UUID id;
    private UUID organizationId;
    private UUID websiteId;
    private UUID pageId;

    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private Map<String, Object> contentJson;

    private ContentType contentType;
    private Integer wordCount;
    private Integer readingTimeMinutes;

    private SeoInfo seo;
    private MediaInfo media;
    private AuthorInfo author;
    private OrganizationInfo organization;
    private GenerationInfo generation;
    private ScoresInfo scores;
    private PublishingInfo publishing;
    private VersioningInfo versioning;
    private PerformanceInfo performance;

    private String url;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoInfo {
        private String metaTitle;
        private String metaDescription;
        private KeywordSummary targetKeyword;
        private List<KeywordSummary> secondaryKeywords;
        private String focusKeyphrase;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeywordSummary {
        private UUID id;
        private String keyword;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MediaInfo {
        private ImageInfo featuredImage;
        private List<Map<String, Object>> images;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImageInfo {
        private UUID id;
        private String url;
        private String alt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthorInfo {
        private UUID id;
        private String name;
        private String bio;
        private String avatarUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrganizationInfo {
        private String category;
        private List<String> tags;
        private ClusterSummary cluster;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClusterSummary {
        private UUID id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationInfo {
        private UUID briefId;
        private Boolean aiGenerated;
        private String aiModel;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoresInfo {
        private Integer seoScore;
        private Integer readabilityScore;
        private Integer contentScore;
        private Map<String, Object> seoAnalysis;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PublishingInfo {
        private ContentStatus status;
        private Instant scheduledAt;
        private Instant publishedAt;
        private Instant lastModifiedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VersioningInfo {
        private Integer version;
        private Integer publishedVersion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceInfo {
        private Integer totalViews;
        private Integer uniqueViews;
        private Integer avgTimeOnPage;
        private BigDecimal bounceRate;
    }
}
