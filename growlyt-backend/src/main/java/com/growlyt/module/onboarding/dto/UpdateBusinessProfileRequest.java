package com.growlyt.module.onboarding.dto;

import com.growlyt.module.onboarding.entity.BusinessModel;
import com.growlyt.module.onboarding.entity.CompanyStage;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for updating a business profile.
 * All fields are optional for partial updates.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBusinessProfileRequest {

    @Size(max = 255, message = "Business name must be less than 255 characters")
    private String businessName;

    @Size(max = 5000, message = "Business description must be less than 5000 characters")
    private String businessDescription;

    @Size(max = 500, message = "Tagline must be less than 500 characters")
    private String tagline;

    private Integer foundingYear;

    private UUID industryId;

    @Size(max = 255, message = "Niche must be less than 255 characters")
    private String niche;

    private BusinessModel businessModel;

    private CompanyStage companyStage;

    @Size(max = 100, message = "Country must be less than 100 characters")
    private String headquartersCountry;

    @Size(max = 255, message = "City must be less than 255 characters")
    private String headquartersCity;

    private List<String> serviceAreas;

    private Boolean isLocalBusiness;

    private String websiteUrl;

    @Size(max = 255, message = "Email must be less than 255 characters")
    private String email;

    @Size(max = 50, message = "Phone must be less than 50 characters")
    private String phone;

    private Map<String, String> socialProfiles;

    private List<CreateBusinessProfileRequest.ProductServiceDto> productsServices;

    private String valueProposition;

    private List<String> uniqueSellingPoints;

    private List<String> keyDifferentiators;

    private CreateBusinessProfileRequest.BrandVoiceDto brandVoice;

    private Map<String, String> brandColors;

    private String annualRevenueRange;

    private String employeeCountRange;

    private Integer monthlyTrafficEstimate;

    private Integer currentLeadVolume;

    private BigDecimal averageCustomerValue;

    private CreateBusinessProfileRequest.MarketingGoalsDto marketingGoals;

    private Integer targetMonthlyTraffic;

    private Integer targetMonthlyLeads;

    private BigDecimal targetMonthlyRevenue;
}
