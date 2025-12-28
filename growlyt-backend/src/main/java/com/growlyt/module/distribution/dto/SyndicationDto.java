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
import java.util.UUID;

/**
 * DTOs for Syndication operations.
 */
public class SyndicationDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Syndication channel response")
    public static class ChannelResponse {
        private UUID id;
        private String name;
        private String channelType;
        private String channelTypeLabel;
        private String domain;
        private String description;
        private String requirements;
        private String submissionMethod;
        private Integer typicalResponseDays;
        private Integer domainAuthority;
        private Boolean supportsCanonical;
        private String logoUrl;
        private Boolean isActive;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Syndication submission response")
    public static class SubmissionResponse {
        private UUID id;
        private UUID channelId;
        private String channelName;
        private String channelType;
        private String channelDomain;
        private String channelLogoUrl;
        private UUID articleId;
        private String articleTitle;
        private String submissionType;
        private String title;
        private String content;
        private String pitchText;
        private String canonicalUrl;
        private String status;
        private Instant submittedAt;
        private Instant responseReceivedAt;
        private Instant publishedAt;
        private String publishedUrl;
        private String notes;
        private String rejectionReason;
        private Integer trafficGenerated;
        private Integer backlinksGained;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Create submission request")
    public static class CreateSubmissionRequest {
        @NotNull(message = "Channel ID is required")
        private UUID channelId;

        @NotNull(message = "Article ID is required")
        private UUID articleId;

        private String submissionType; // republish, pitch, response
        private String title;
        private String content;
        private String pitchText;
        private String canonicalUrl;
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update submission request")
    public static class UpdateSubmissionRequest {
        private String title;
        private String content;
        private String pitchText;
        private String notes;
        private String status;
        private String publishedUrl;
        private String rejectionReason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Publish to Medium request")
    public static class MediumPublishRequest {
        @NotNull(message = "Article ID is required")
        private UUID articleId;

        private String title;
        private String content;
        private List<String> tags;
        private String canonicalUrl;
        private String publishStatus; // draft, public, unlisted
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Publish to LinkedIn Articles request")
    public static class LinkedInArticleRequest {
        @NotNull(message = "Article ID is required")
        private UUID articleId;

        @NotNull(message = "Social account ID is required")
        private UUID socialAccountId;

        private String title;
        private String content;
        private String canonicalUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "HARO query")
    public static class HaroQuery {
        private String id;
        private String source; // haro, sourcebottle, qwoted
        private String category;
        private String summary;
        private String requirements;
        private String deadline;
        private String reporterName;
        private String outlet;
        private Integer relevanceScore;
        private List<String> matchingKeywords;
        private Instant receivedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "HARO response request")
    public static class HaroResponseRequest {
        private String queryId;
        private UUID articleId;
        private String response;
        private String bio;
        private String contactInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Syndication summary")
    public static class SyndicationSummary {
        private int totalChannels;
        private int pendingSubmissions;
        private int publishedSubmissions;
        private int rejectedSubmissions;
        private int totalTrafficGenerated;
        private int totalBacklinksGained;
        private List<ChannelStats> channelStats;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Channel stats")
    public static class ChannelStats {
        private UUID channelId;
        private String channelName;
        private int submissions;
        private int published;
        private int pending;
        private int rejected;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Submission list response")
    public static class ListResponse {
        private List<SubmissionResponse> items;
        private int page;
        private int size;
        private long total;
        private int totalPages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Create channel request")
    public static class CreateChannelRequest {
        @NotNull(message = "Channel name is required")
        private String name;

        @NotNull(message = "Channel type is required")
        private String channelType; // medium, linkedin, haro, custom

        private String domain;
        private String description;
        private String requirements;
        private String submissionMethod;
        private Integer typicalResponseDays;
        private Integer domainAuthority;
        private Boolean supportsCanonical;
        private String logoUrl;
        private Boolean isActive;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update channel request")
    public static class UpdateChannelRequest {
        private String name;
        private String domain;
        private String description;
        private String requirements;
        private String submissionMethod;
        private Integer typicalResponseDays;
        private Integer domainAuthority;
        private Boolean supportsCanonical;
        private String logoUrl;
        private Boolean isActive;
    }

    /**
     * Paginated submissions response.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Paginated submission response")
    public static class SubmissionPageResponse {
        private List<SubmissionResponse> items;
        private int page;
        private int size;
        private long total;
        private int totalPages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Submit content request")
    public static class SubmitRequest {
        @NotNull(message = "Channel IDs are required")
        private List<UUID> channelIds;

        @NotNull(message = "Article ID is required")
        private UUID articleId;

        private String submissionType; // republish, pitch, response
        private String title;
        private String content;
        private String pitchText;
        private String canonicalUrl;
        private String notes;
    }

    /**
     * Alias for SyndicationSummary used by controller.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Syndication summary response")
    public static class SummaryResponse {
        private int totalChannels;
        private int pendingSubmissions;
        private int publishedSubmissions;
        private int rejectedSubmissions;
        private int totalTrafficGenerated;
        private int totalBacklinksGained;
        private List<ChannelStats> channelStats;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "HARO response result")
    public static class HaroResponse {
        private String queryId;
        private boolean success;
        private String responseId;
        private String status;
        private String message;
        private Instant submittedAt;
    }

    /**
     * Alias for LinkedInArticleRequest used by controller.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "LinkedIn publish request")
    public static class LinkedInPublishRequest {
        @NotNull(message = "Article ID is required")
        private UUID articleId;

        @NotNull(message = "Social account ID is required")
        private UUID socialAccountId;

        private String title;
        private String content;
        private String canonicalUrl;
    }
}
