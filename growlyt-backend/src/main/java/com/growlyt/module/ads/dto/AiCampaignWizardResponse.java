package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AiCampaignWizardResponse {
    // Suggested campaign structure
    private List<SuggestedCampaign> suggestedCampaigns;

    // Suggested audiences
    private List<SuggestedAudience> suggestedAudiences;

    // Generated creatives
    private List<GeneratedCreativeResponse> generatedCreatives;

    // Budget allocation
    private BudgetRecommendationResponse budgetRecommendation;

    // Keywords (for search campaigns)
    private List<SuggestedKeyword> suggestedKeywords;

    // Insights
    private List<String> insights;

    @Data
    @Builder
    public static class SuggestedCampaign {
        private String name;
        private String platform;
        private String objective;
        private String bidStrategy;
        private BigDecimal suggestedDailyBudget;
        private List<String> targetingNotes;
        private String rationale;
    }

    @Data
    @Builder
    public static class SuggestedAudience {
        private String name;
        private String description;
        private Integer ageMin;
        private Integer ageMax;
        private List<String> genders;
        private List<String> interests;
        private List<String> behaviors;
        private List<String> jobTitles;
        private Long estimatedSize;
        private String rationale;
    }

    @Data
    @Builder
    public static class SuggestedKeyword {
        private String keyword;
        private String matchType;
        private BigDecimal estimatedCpc;
        private Long searchVolume;
        private String competition;
        private Double relevanceScore;
    }
}
