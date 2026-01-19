package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class AiCampaignWizardRequest {
    @NotBlank(message = "Business description is required")
    private String businessDescription;

    private String productOrService;
    private String targetAudience;
    private String objective;
    private BigDecimal monthlyBudget;
    private List<String> preferredPlatforms;
    private String tone;
    private List<String> competitors;

    // Source content for inspiration
    private UUID sourceArticleId;

    // Options
    private Boolean generateCreatives;
    private Boolean generateAudiences;
    private Integer creativesPerPlatform;
}
