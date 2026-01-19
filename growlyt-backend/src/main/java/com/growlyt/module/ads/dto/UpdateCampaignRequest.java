package com.growlyt.module.ads.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class UpdateCampaignRequest {
    private String name;
    private String description;
    private BigDecimal dailyBudget;
    private BigDecimal lifetimeBudget;
    private String budgetType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Map<String, Object> scheduleConfig;
    private String bidStrategy;
    private BigDecimal targetCpa;
    private BigDecimal targetRoas;
    private BigDecimal bidCap;
    private List<Map<String, Object>> locations;
    private List<String> languages;
    private List<String> devices;
    private String status;
    private List<String> tags;
}
