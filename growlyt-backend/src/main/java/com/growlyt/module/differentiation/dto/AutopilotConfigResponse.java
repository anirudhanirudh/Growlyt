package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for autopilot configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutopilotConfigResponse {

    private UUID id;
    private UUID organizationId;
    private Boolean isEnabled;
    private String name;

    // Content Generation Settings
    private Integer targetArticlesPerMonth;
    private List<String> contentTypes;
    private Integer minWordCount;
    private Integer maxWordCount;
    private String tone;

    // Keyword Selection
    private String keywordSource;
    private Integer minSearchVolume;
    private Integer maxKeywordDifficulty;
    private List<String> excludeKeywords;

    // Quality Gates
    private Integer minSeoScore;
    private Boolean requireHumanReview;
    private Integer autoPublishThreshold;

    // Scheduling
    private List<String> preferredPublishDays;
    private LocalTime preferredPublishTime;
    private String timezone;

    // Notifications
    private Boolean notifyOnDraft;
    private Boolean notifyOnPublish;
    private List<String> notificationEmails;
    private String slackWebhookUrl;

    // Limits
    private Integer monthlyBudgetTokens;
    private BigDecimal monthlyBudgetDollars;

    // Stats
    private Integer articlesGenerated;
    private Integer articlesPublished;
    private Integer tokensUsed;
    private Integer articlesThisMonth;

    private Instant createdAt;
    private Instant updatedAt;
}
