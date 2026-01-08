package com.growlyt.module.external.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTOs for Influencer Toolkit (BE-346).
 */
public class InfluencerDto {

    // ===== PROFILE DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileResponse {
        private UUID id;
        private UUID userId;
        private String displayName;
        private String bio;
        private String niche;
        private List<String> subNiches;
        private Integer totalFollowers;
        private String primaryPlatform;
        private List<String> platformsConnected;
        private List<String> contentPillars;
        private String postingFrequency;
        private Map<String, Object> bestPostingTimes;
        private BigDecimal avgEngagementRate;
        private Integer avgReach;
        private Integer avgImpressions;
        private BigDecimal growthRate30d;
        private Integer followerGoal;
        private BigDecimal engagementGoal;
        private Integer contentGoalWeekly;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateProfileRequest {
        @Size(max = 255)
        private String displayName;

        @Size(max = 1000)
        private String bio;

        @Size(max = 100)
        private String niche;

        private List<String> subNiches;
        private List<String> contentPillars;
        private String postingFrequency;
        private Map<String, Object> bestPostingTimes;
        private Integer followerGoal;
        private BigDecimal engagementGoal;
        private Integer contentGoalWeekly;
    }

    // ===== HASHTAG DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class HashtagResponse {
        private UUID id;
        private String hashtag;
        private String platform;
        private Long postCount;
        private Integer avgLikes;
        private Integer avgComments;
        private BigDecimal avgEngagementRate;
        private String category;
        private String difficulty;
        private Boolean trending;
        private Integer trendingScore;
        private List<String> relatedHashtags;
        private Instant lastUpdatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HashtagSearchRequest {
        @NotBlank(message = "Query is required")
        private String query;

        private String platform;
        private String category;
        private Boolean trendingOnly;
        private Integer limit;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HashtagSuggestionRequest {
        @NotBlank(message = "Content is required")
        @Size(max = 2000)
        private String content;

        @NotEmpty(message = "At least one platform is required")
        private List<String> platforms;

        private String niche;
        private Integer maxSuggestions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HashtagSuggestionResponse {
        private List<HashtagResponse> primaryHashtags;
        private List<HashtagResponse> nicheHashtags;
        private List<HashtagResponse> trendingHashtags;
        private List<String> suggestedCombinations;
        private Map<String, Integer> platformRecommendations;
    }

    // ===== TRENDING DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TrendingTopicResponse {
        private UUID id;
        private String topic;
        private String platform;
        private String region;
        private Integer volume;
        private Integer velocity;
        private Integer trendScore;
        private List<String> relatedHashtags;
        private List<Map<String, Object>> samplePosts;
        private Instant firstSeenAt;
        private Instant lastSeenAt;
        private Instant peakAt;
        private Boolean isActive;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendingFilters {
        private String platform;
        private String region;
        private Integer minScore;
        private Integer limit;
    }

    // ===== CONTENT IDEA DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ContentIdeaResponse {
        private UUID id;
        private UUID influencerProfileId;
        private String title;
        private String description;
        private String contentType;
        private List<String> targetPlatforms;
        private String pillar;
        private String category;
        private List<String> tags;
        private Boolean isTrending;
        private Integer trendScore;
        private Integer relevanceScore;
        private List<String> suggestedHashtags;
        private String suggestedCaption;
        private String suggestedCta;
        private String status;
        private String source;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerateIdeasRequest {
        private List<String> contentPillars;

        @NotEmpty(message = "At least one platform is required")
        private List<String> targetPlatforms;

        private String niche;
        private String contentType;
        private Boolean includeTrending;

        @Builder.Default
        private Integer numberOfIdeas = 5;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateIdeaRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 500)
        private String title;

        @Size(max = 2000)
        private String description;

        private String contentType;
        private List<String> targetPlatforms;
        private String pillar;
        private String category;
        private List<String> tags;
        private List<String> suggestedHashtags;
        private String suggestedCaption;
        private String suggestedCta;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateIdeaRequest {
        private String title;
        private String description;
        private String status;
        private List<String> tags;
        private String suggestedCaption;
        private String suggestedCta;
    }

    // ===== ANALYTICS DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrossPlatformAnalytics {
        private Integer totalFollowers;
        private BigDecimal avgEngagementRate;
        private Integer totalPosts;
        private BigDecimal growthRate;
        private Map<String, PlatformMetrics> byPlatform;
        private List<TopPerformingContent> topContent;
        private Map<String, Integer> engagementByDay;
        private Map<String, Integer> followerGrowthHistory;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformMetrics {
        private String platform;
        private Integer followers;
        private Integer posts;
        private BigDecimal engagementRate;
        private BigDecimal growthRate;
        private Integer avgLikes;
        private Integer avgComments;
        private Integer avgShares;
        private String bestPostingTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopPerformingContent {
        private String platform;
        private String contentType;
        private String title;
        private Integer likes;
        private Integer comments;
        private Integer shares;
        private BigDecimal engagementRate;
        private Instant postedAt;
    }

    // ===== SUMMARY DTOs =====

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdeasSummary {
        private Long totalIdeas;
        private Long suggested;
        private Long saved;
        private Long inProgress;
        private Long published;
        private Long archived;
        private Long trendingIdeas;
        private List<String> topPillars;
    }
}
