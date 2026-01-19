package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class BudgetRecommendationResponse {
    // Current state
    private BigDecimal currentMonthlyBudget;
    private BigDecimal projectedSpend;
    private BigDecimal currentRoas;
    private BigDecimal currentCpa;

    // Allocations
    private List<PlatformAllocation> platformAllocations;
    private List<CampaignAllocation> campaignAllocations;

    // Forecasts
    private List<BudgetScenario> scenarios;

    // Recommendations
    private List<Recommendation> recommendations;

    @Data
    @Builder
    public static class PlatformAllocation {
        private String platform;
        private String platformDisplayName;
        private BigDecimal currentBudget;
        private BigDecimal recommendedBudget;
        private BigDecimal change;
        private Double shareOfBudget;
        private BigDecimal expectedRoas;
    }

    @Data
    @Builder
    public static class CampaignAllocation {
        private UUID campaignId;
        private String campaignName;
        private String platform;
        private BigDecimal currentBudget;
        private BigDecimal recommendedBudget;
        private BigDecimal change;
        private String reason;
    }

    @Data
    @Builder
    public static class BudgetScenario {
        private String name;
        private BigDecimal spend;
        private BigDecimal expectedConversions;
        private BigDecimal expectedCpa;
        private BigDecimal expectedRoas;
        private String warning;
    }

    @Data
    @Builder
    public static class Recommendation {
        private String type;
        private String severity;
        private String title;
        private String description;
        private String action;
        private BigDecimal impact;
    }
}
