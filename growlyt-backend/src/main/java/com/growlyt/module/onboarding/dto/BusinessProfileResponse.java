package com.growlyt.module.onboarding.dto;

import com.growlyt.module.onboarding.entity.BusinessModel;
import com.growlyt.module.onboarding.entity.CompanyStage;
import com.growlyt.module.onboarding.entity.ProfileSourceType;
import com.growlyt.module.onboarding.entity.ProfileStatus;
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
 * Response DTO for Business Profile.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessProfileResponse {

    private UUID id;
    private UUID organizationId;

    // Basic Information
    private String businessName;
    private String businessDescription;
    private String tagline;
    private Integer foundingYear;

    // Classification
    private IndustryResponse industry;
    private String niche;
    private BusinessModel businessModel;
    private CompanyStage companyStage;

    // Location
    private LocationDto location;

    // Contact & Social
    private String websiteUrl;
    private String email;
    private String phone;
    private Map<String, String> socialProfiles;

    // Products & Services
    private List<ProductServiceDto> productsServices;

    // Value Proposition
    private String valueProposition;
    private List<String> uniqueSellingPoints;
    private List<String> keyDifferentiators;

    // Brand Voice
    private BrandVoiceDto brandVoice;
    private Map<String, String> brandColors;

    // Business Metrics
    private String annualRevenueRange;
    private String employeeCountRange;
    private Integer monthlyTrafficEstimate;
    private Integer currentLeadVolume;
    private BigDecimal averageCustomerValue;

    // Goals
    private MarketingGoalsDto marketingGoals;
    private Integer targetMonthlyTraffic;
    private Integer targetMonthlyLeads;
    private BigDecimal targetMonthlyRevenue;

    // AI Generated
    private boolean aiGenerated;
    private BigDecimal aiConfidenceScore;
    private List<String> aiWarnings;

    // Source
    private ProfileSourceType sourceType;
    private String sourceUrl;

    // Status
    private ProfileStatus status;
    private boolean onboardingCompleted;
    private Integer onboardingStep;

    // Relationships (summary only)
    private List<PersonaSummaryDto> personas;
    private List<CompetitorSummaryDto> competitors;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDto {
        private String city;
        private String country;
        private List<String> serviceAreas;
        private Boolean isLocal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductServiceDto {
        private String name;
        private String description;
        private String priceRange;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BrandVoiceDto {
        private String tone;
        private String personality;
        private List<String> adjectives;
        private List<String> avoidWords;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MarketingGoalsDto {
        private Integer targetMonthlyTraffic;
        private Integer targetMonthlyLeads;
        private BigDecimal targetMonthlyRevenue;
        private List<String> primaryGoals;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonaSummaryDto {
        private UUID id;
        private String name;
        private String roleTitle;
        private Integer priority;
        private boolean aiGenerated;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompetitorSummaryDto {
        private UUID id;
        private String name;
        private String url;
        private Integer rankPosition;
    }
}
