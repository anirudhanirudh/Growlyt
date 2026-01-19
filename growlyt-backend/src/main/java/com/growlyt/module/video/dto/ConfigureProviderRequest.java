package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Data
public class ConfigureProviderRequest {

    @NotBlank(message = "Provider code is required")
    private String providerCode;

    private String apiKey;
    private String apiEndpoint;
    private String webhookUrl;

    private Boolean isSelfHosted;
    private String selfHostedEndpoint;
    private String dockerImage;
    private Map<String, String> dockerPorts;

    private BigDecimal costPerMinute;
    private Integer freeCreditsMonthly;

    private Integer priority;
    private Boolean isEnabled;
    private Boolean isFallback;
    private UUID fallbackProviderId;

    private Map<String, Object> additionalConfig;
}
