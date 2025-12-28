package com.growlyt.module.distribution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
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
 * DTOs for Repurposed Content operations.
 */
public class RepurposedContentDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Repurposed content response")
    public static class Response {
        private UUID id;
        private UUID sourceArticleId;
        private String articleTitle;
        private String contentType;
        private String contentTypeLabel;
        private String platform;
        private String platformIcon;
        private String title;
        private String content;
        private List<String> threadParts;
        private int threadPartCount;
        private List<Map<String, String>> mediaSuggestions;
        private List<String> hashtagSuggestions;
        private String status;
        private UUID socialPostId;
        private Instant generatedAt;
        private Instant approvedAt;
        private Instant dismissedAt;
        private String dismissedReason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Generate repurposed content request")
    public static class GenerateRequest {
        @NotNull(message = "Article ID is required")
        private UUID articleId;

        private List<String> contentTypes; // if null, generate all types
        private List<String> platforms; // target platforms
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Approve and schedule request")
    public static class ApproveRequest {
        @NotNull(message = "Social account ID is required")
        private UUID socialAccountId;

        private String editedContent;
        private List<String> editedThreadParts;
        private List<String> hashtags;
        private Instant scheduledAt;
        private Boolean publishNow;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Dismiss request")
    public static class DismissRequest {
        private String reason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Article with suggestions")
    public static class ArticleWithSuggestions {
        private UUID articleId;
        private String articleTitle;
        private String articleUrl;
        private int suggestionCount;
        private List<Response> suggestions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Suggestions summary")
    public static class SuggestionsSummary {
        private int pendingSuggestions;
        private int approvedThisWeek;
        private int publishedThisWeek;
        private Map<String, Integer> byContentType;
        private Map<String, Integer> byPlatform;
        private List<ArticleWithSuggestions> recentArticles;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Content type info")
    public static class ContentTypeInfo {
        private String type;
        private String label;
        private String description;
        private String platform;
        private int characterLimit;
        private boolean supportsMedia;
        private boolean supportsThread;
    }
}
