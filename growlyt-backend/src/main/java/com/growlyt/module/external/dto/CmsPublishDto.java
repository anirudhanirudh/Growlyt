package com.growlyt.module.external.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for CMS Publishing API operations.
 */
public class CmsPublishDto {

    /**
     * Request DTO for publishing content to external CMS.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to publish content to external CMS")
    public static class PublishRequest {

        @NotNull(message = "External site ID is required")
        @Schema(description = "Target external site ID")
        private UUID externalSiteId;

        @NotNull(message = "Source article ID is required")
        @Schema(description = "Source article ID from Growlyt")
        private UUID sourceArticleId;

        @Schema(description = "Source type (article, page, etc)")
        private String sourceType;

        @Schema(description = "Content title")
        private String title;

        @Schema(description = "Content body (HTML)")
        private String content;

        @Schema(description = "Content excerpt")
        private String excerpt;

        @Schema(description = "URL slug")
        private String slug;

        @Schema(description = "Post status", example = "publish", allowableValues = {"publish", "draft", "scheduled"})
        @Builder.Default
        private String status = "publish";

        @Schema(description = "Featured image URL")
        private String featuredImageUrl;

        @Schema(description = "Categories to assign")
        private List<String> categories;

        @Schema(description = "Tags to assign")
        private List<String> tags;

        @Schema(description = "Additional meta data")
        private Map<String, Object> meta;

        @Schema(description = "Scheduled publish time")
        private Instant scheduledAt;

        @Schema(description = "Publishing options (legacy)")
        private PublishOptions publishOptions;
    }

    /**
     * Response DTO for publish operations (used by service layer).
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Publish operation result")
    public static class PublishResponse {

        @Schema(description = "Publish log ID")
        private UUID publishId;

        @Schema(description = "Operation status")
        private String status;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "Source article ID")
        private UUID sourceArticleId;

        @Schema(description = "Article title")
        private String title;

        @Schema(description = "Published URL")
        private String publishedUrl;

        @Schema(description = "External post ID in the CMS")
        private String externalPostId;

        @Schema(description = "Actual publish time")
        private Instant publishedAt;

        @Schema(description = "Error message if failed")
        private String errorMessage;

        @Schema(description = "Response data from CMS")
        private Map<String, Object> responseData;
    }

    /**
     * Publishing options sub-DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Publishing options")
    public static class PublishOptions {

        @Schema(description = "Post status", example = "publish", allowableValues = {"publish", "draft", "scheduled"})
        @Builder.Default
        private String status = "publish";

        @Schema(description = "Categories to assign")
        private List<String> categories;

        @Schema(description = "Tags to assign")
        private List<String> tags;

        @Schema(description = "Featured image URL")
        private String featuredImageUrl;

        @Schema(description = "Post excerpt")
        private String excerpt;

        @Schema(description = "Custom slug (URL path)")
        private String slug;

        @Schema(description = "Custom title (overrides article title)")
        private String title;

        @Schema(description = "Additional meta data")
        private Map<String, Object> meta;
    }

    /**
     * Request DTO for scheduling a publish.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to schedule content publishing")
    public static class ScheduleRequest {

        @NotNull(message = "External site ID is required")
        @Schema(description = "Target external site ID")
        private UUID externalSiteId;

        @NotNull(message = "Source article ID is required")
        @Schema(description = "Source article ID from Growlyt")
        private UUID sourceArticleId;

        @NotNull(message = "Scheduled time is required")
        @Schema(description = "Time to publish")
        private Instant scheduledAt;

        @Schema(description = "Publishing options")
        private PublishOptions publishOptions;
    }

    /**
     * Request DTO for updating published content.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to update published content")
    public static class UpdateRequest {

        @Schema(description = "Updated title")
        private String title;

        @Schema(description = "Updated content (HTML)")
        private String content;

        @Schema(description = "Updated excerpt")
        private String excerpt;

        @Schema(description = "Updated categories")
        private List<String> categories;

        @Schema(description = "Updated tags")
        private List<String> tags;

        @Schema(description = "Updated featured image URL")
        private String featuredImageUrl;
    }

    /**
     * Response DTO for publish operations.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Publish operation response")
    public static class Response {

        @Schema(description = "Publish log ID")
        private UUID publishId;

        @Schema(description = "Operation status")
        private String status;

        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "External site name")
        private String siteName;

        @Schema(description = "Source article ID")
        private UUID sourceArticleId;

        @Schema(description = "Article title")
        private String title;

        @Schema(description = "Published URL (if available)")
        private String publishedUrl;

        @Schema(description = "External post ID in the CMS")
        private String externalPostId;

        @Schema(description = "Status message")
        private String message;

        @Schema(description = "Error message if failed")
        private String errorMessage;

        @Schema(description = "Scheduled publish time")
        private Instant scheduledAt;

        @Schema(description = "Actual publish time")
        private Instant publishedAt;

        @Schema(description = "Creation timestamp")
        private Instant createdAt;
    }

    /**
     * Detailed response with full publish log data.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Detailed publish log response")
    public static class DetailedResponse {

        @Schema(description = "Publish log ID")
        private UUID publishId;

        @Schema(description = "Operation status")
        private String status;

        @Schema(description = "Source type")
        private String sourceType;

        // Site info
        @Schema(description = "External site ID")
        private UUID externalSiteId;

        @Schema(description = "External site name")
        private String siteName;

        @Schema(description = "External site URL")
        private String siteUrl;

        @Schema(description = "CMS type")
        private String cmsType;

        // Article info
        @Schema(description = "Source article ID")
        private UUID sourceArticleId;

        @Schema(description = "Article title")
        private String title;

        // Publish details
        @Schema(description = "Published URL")
        private String publishedUrl;

        @Schema(description = "External post ID")
        private String externalPostId;

        @Schema(description = "Response code")
        private Integer responseCode;

        @Schema(description = "Response data from CMS")
        private Map<String, Object> responseData;

        @Schema(description = "Error message if failed")
        private String errorMessage;

        // Timing
        @Schema(description = "Scheduled publish time")
        private Instant scheduledAt;

        @Schema(description = "Actual publish time")
        private Instant publishedAt;

        @Schema(description = "Creation timestamp")
        private Instant createdAt;

        @Schema(description = "Created by user ID")
        private UUID createdBy;
    }

    /**
     * Summary DTO for publish history.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Publish history summary")
    public static class Summary {

        @Schema(description = "Total publish operations")
        private Integer totalPublishes;

        @Schema(description = "Successful publishes")
        private Integer successfulPublishes;

        @Schema(description = "Failed publishes")
        private Integer failedPublishes;

        @Schema(description = "Pending publishes")
        private Integer pendingPublishes;

        @Schema(description = "Count by site")
        private Map<String, Integer> countBySite;

        @Schema(description = "Recent publishes")
        private List<Response> recentPublishes;
    }

    /**
     * Response for article publish status across sites.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Article publish status across sites")
    public static class ArticlePublishStatus {

        @Schema(description = "Article ID")
        private UUID articleId;

        @Schema(description = "Article title")
        private String title;

        @Schema(description = "Publish status per site")
        private List<SitePublishInfo> sites;
    }

    /**
     * Per-site publish info.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Site publish info")
    public static class SitePublishInfo {

        @Schema(description = "External site ID")
        private UUID siteId;

        @Schema(description = "Site name")
        private String siteName;

        @Schema(description = "Site URL")
        private String siteUrl;

        @Schema(description = "CMS type")
        private String cmsType;

        @Schema(description = "Is published")
        private Boolean isPublished;

        @Schema(description = "Published URL")
        private String publishedUrl;

        @Schema(description = "Last publish status")
        private String lastStatus;

        @Schema(description = "Last publish time")
        private Instant lastPublishedAt;
    }

    // ==================== WordPress Taxonomy DTOs ====================

    /**
     * WordPress category response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "WordPress category")
    public static class WordPressCategory {

        @Schema(description = "Category ID in WordPress")
        private String id;

        @Schema(description = "Category name")
        private String name;

        @Schema(description = "Category slug")
        private String slug;

        @Schema(description = "Parent category ID")
        private String parentId;
    }

    /**
     * WordPress tag response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "WordPress tag")
    public static class WordPressTag {

        @Schema(description = "Tag ID in WordPress")
        private String id;

        @Schema(description = "Tag name")
        private String name;

        @Schema(description = "Tag slug")
        private String slug;
    }

    /**
     * Request to create a new WordPress category.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Create category request")
    public static class CreateCategoryRequest {

        @NotNull(message = "Category name is required")
        @Schema(description = "Category name")
        private String name;

        @Schema(description = "Parent category ID (optional)")
        private String parentId;
    }

    /**
     * Request to create a new WordPress tag.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Create tag request")
    public static class CreateTagRequest {

        @NotNull(message = "Tag name is required")
        @Schema(description = "Tag name")
        private String name;
    }

    /**
     * Response for media upload.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Media upload response")
    public static class MediaUploadResponse {

        @Schema(description = "Media ID in WordPress")
        private String mediaId;

        @Schema(description = "Media URL")
        private String mediaUrl;

        @Schema(description = "Success status")
        private boolean success;

        @Schema(description = "Error message if failed")
        private String errorMessage;
    }
}
