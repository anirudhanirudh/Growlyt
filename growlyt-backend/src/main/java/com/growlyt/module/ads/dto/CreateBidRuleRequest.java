package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateBidRuleRequest {
    @NotBlank(message = "Rule name is required")
    private String name;

    private String description;

    private UUID campaignId;

    @NotBlank(message = "Metric is required")
    private String metric;

    @NotBlank(message = "Operator is required")
    private String operator;

    private BigDecimal thresholdValue;
    private BigDecimal thresholdValueMax;

    @NotBlank(message = "Action type is required")
    private String actionType;

    private BigDecimal actionValue;
    private BigDecimal actionCap;

    private Integer evaluationWindowDays;
    private Integer minDataThreshold;
}
