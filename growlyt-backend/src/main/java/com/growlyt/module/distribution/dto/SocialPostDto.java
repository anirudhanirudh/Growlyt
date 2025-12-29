package com.growlyt.module.distribution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
 * DTOs for Social Post operations.
 */
public class SocialPostDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Social post response")
    public static class Response {
        private UUID id;
        private UUID socialAccountId;
        private String platform;
        private String platformIcon;
        private String accountName;
        private String accountHandle;
        private String postType;
        private String content;
        private int contentLength;
        private int characterLimit;
        private List<String> mediaUrls;
        private String linkUrl;
        private Map<String, String> linkPreview;
        private List<String> hashtags;
        private List<String> mentions;
        private String status;
        private Instant scheduledAt;
        private Instant publishedAt;
        private String platformPostId;
        private String platformUrl;
        private String failureReason;
        private Integer retryCount;
        private Boolean isAiGenerated;
        private UUID sourceArticleId;
        private AnalyticsSummary analytics;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Analytics summary for a post")
    public static class AnalyticsSummary {
        private int impressions;
        private int reach;
        private int engagements;
        private int likes;
        private int comments;
        private int shares;
        private int clicks;
        private double engagementRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Create social post request")
    public static class CreateRequest {
        @NotNull(message = "Social account ID is required")
        private UUID socialAccountId;

        @NotBlank(message = "Content is required")
        private String content;

        private String postType;
        private List<String> mediaUrls;
        private String linkUrl;
        private List<String> hashtags;
        private List<String> mentions;
        private Instant scheduledAt; // null = draft, set = scheduled
        private Boolean publishNow;
        private UUID sourceArticleId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update social post request")
    public static class UpdateRequest {
        private String content;
        private List<String> mediaUrls;
        private String linkUrl;
        private List<String> hashtags;
        private List<String> mentions;
        private Instant scheduledAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Bulk create posts request")
    public static class BulkCreateRequest {
        private List<UUID> socialAccountIds;

        @NotBlank(message = "Content is required")
        private String content;

        private List<String> mediaUrls;
        private String linkUrl;
        private List<String> hashtags;
        private Instant scheduledAt;
        private Boolean publishNow;
        private UUID sourceArticleId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Hashtag suggestion response")
    public static class HashtagSuggestion {
        private String hashtag;
        private int popularity;
        private String category;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Link preview response")
    public static class LinkPreviewResponse {
        private String url;
        private String title;
        private String description;
        private String image;
        private String siteName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Optimal time suggestion")
    public static class OptimalTimeSuggestion {
        private int dayOfWeek;
        private String dayName;
        private int hourOfDay;
        private String formattedTime;
        private double engagementScore;
        private int sampleSize;
        private String platform;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Calendar view response")
    public static class CalendarResponse {
        private String month; // YYYY-MM
        private String startDate;
        private String endDate;
        private List<CalendarDay> days;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Calendar day with posts")
    public static class CalendarDay {
        private String date;
        private int dayOfMonth;
        private int postCount;
        private List<Response> posts;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Social posts list response")
    public static class ListResponse {
        private List<Response> items;
        private Pagination pagination;
        private Summary summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pagination {
        private int page;
        private int size;
        private long total;
        private int totalPages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private int scheduled;
        private int published;
        private int drafts;
        private int failed;
    }

    /**
     * Alias for ListResponse used by controller.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Paginated posts response")
    public static class PageResponse {
        private List<Response> items;
        private Pagination pagination;
        private Summary summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Preview request")
    public static class PreviewRequest {
        private UUID socialAccountId;
        private String content;
        private List<String> mediaUrls;
        private String linkUrl;
        private List<String> hashtags;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Preview response")
    public static class PreviewResponse {
        private String platform;
        private String platformIcon;
        private String accountName;
        private String accountHandle;
        private String profileImageUrl;
        private String previewHtml;
        private int characterCount;
        private int characterLimit;
        private boolean isValid;
        private List<String> validationErrors;
        private LinkPreviewResponse linkPreview;
    }
}
