package com.growlyt.module.differentiation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * Request DTO for updating autopilot configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAutopilotConfigRequest {

    private Boolean isEnabled;
    private String name;

    // Content Generation Settings
    @Min(value = 1, message = "Target articles per month must be at least 1")
    @Max(value = 100, message = "Target articles per month cannot exceed 100")
    private Integer targetArticlesPerMonth;

    private List<String> contentTypes;

    @Min(value = 300, message = "Minimum word count must be at least 300")
    private Integer minWordCount;

    @Max(value = 10000, message = "Maximum word count cannot exceed 10000")
    private Integer maxWordCount;

    private String tone;

    // Keyword Selection
    private String keywordSource;

    @Min(value = 0, message = "Minimum search volume cannot be negative")
    private Integer minSearchVolume;

    @Min(value = 0, message = "Maximum keyword difficulty cannot be negative")
    @Max(value = 100, message = "Maximum keyword difficulty cannot exceed 100")
    private Integer maxKeywordDifficulty;

    private List<String> excludeKeywords;

    // Quality Gates
    @Min(value = 0, message = "Minimum SEO score cannot be negative")
    @Max(value = 100, message = "Minimum SEO score cannot exceed 100")
    private Integer minSeoScore;

    private Boolean requireHumanReview;

    @Min(value = 0, message = "Auto-publish threshold cannot be negative")
    @Max(value = 100, message = "Auto-publish threshold cannot exceed 100")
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
}
