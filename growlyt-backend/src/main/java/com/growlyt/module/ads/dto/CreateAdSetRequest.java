package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateAdSetRequest {
    @NotNull(message = "Campaign ID is required")
    private UUID campaignId;

    @NotBlank(message = "Ad set name is required")
    private String name;

    private BigDecimal dailyBudget;
    private BigDecimal lifetimeBudget;
    private BigDecimal bidAmount;

    private UUID audienceId;
    private Map<String, Object> targetingConfig;

    private List<String> placements;
    private String placementType;

    private List<Map<String, Object>> keywords;
    private List<String> negativeKeywords;

    private LocalDate startDate;
    private LocalDate endDate;
}
