package com.growlyt.module.distribution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTOs for Distribution Dashboard.
 */
public class DistributionDashboardDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Distribution dashboard response")
    public static class DashboardResponse {
        private SocialMetrics social;
        private EmailMetrics email;
        private SyndicationMetrics syndication;
        private RepurposingMetrics repurposing;
        private List<SocialAccountDto.Response> connectedAccounts;
        private List<SocialPostDto.Response> upcomingPosts;
        private List<RepurposedContentDto.Response> pendingSuggestions;
        private List<SocialPostDto.OptimalTimeSuggestion> optimalTimes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Social media metrics summary")
    public static class SocialMetrics {
        private int connectedAccounts;
        private long totalFollowers;
        private int scheduledPosts;
        private int publishedThisMonth;
        private long totalImpressions;
        private long totalEngagements;
        private BigDecimal avgEngagementRate;
        private Map<String, Integer> postsByPlatform;
        private Map<String, Long> engagementsByPlatform;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Email marketing metrics summary")
    public static class EmailMetrics {
        private int connectedPlatforms;
        private int totalSubscribers;
        private int newslettersSentThisMonth;
        private int scheduledNewsletters;
        private BigDecimal avgOpenRate;
        private BigDecimal avgClickRate;
        private int totalOpens;
        private int totalClicks;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Syndication metrics summary")
    public static class SyndicationMetrics {
        private int availableChannels;
        private int pendingSubmissions;
        private int publishedSubmissions;
        private int totalTraffic;
        private int totalBacklinks;
        private int haroOpportunities;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Repurposing metrics summary")
    public static class RepurposingMetrics {
        private int pendingSuggestions;
        private int approvedThisWeek;
        private int publishedThisWeek;
        private Map<String, Integer> byContentType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Quick action")
    public static class QuickAction {
        private String id;
        private String label;
        private String description;
        private String icon;
        private String href;
        private String actionType;
        private int pendingCount;
    }
}
