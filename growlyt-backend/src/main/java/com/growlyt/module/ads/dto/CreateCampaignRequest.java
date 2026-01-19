package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateCampaignRequest {
    @NotBlank(message = "Platform is required")
    private String platform;

    private UUID connectionId;

    @NotBlank(message = "Campaign name is required")
    private String name;

    @NotBlank(message = "Objective is required")
    private String objective;

    private String description;

    @Positive(message = "Daily budget must be positive")
    private BigDecimal dailyBudget;

    @Positive(message = "Lifetime budget must be positive")
    private BigDecimal lifetimeBudget;

    private String budgetType;

    private LocalDate startDate;
    private LocalDate endDate;
    private Map<String, Object> scheduleConfig;

    @NotBlank(message = "Bid strategy is required")
    private String bidStrategy;

    private BigDecimal targetCpa;
    private BigDecimal targetRoas;
    private BigDecimal bidCap;

    private List<Map<String, Object>> locations;
    private List<String> languages;
    private List<String> devices;

    private List<String> tags;
}
