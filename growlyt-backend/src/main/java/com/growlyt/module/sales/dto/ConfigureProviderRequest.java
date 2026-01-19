package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for configuring a sales AI provider.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigureProviderRequest {
    private String apiKey;
    private String apiUrl;
    private String modelId;
    private Map<String, Object> config;
    private Boolean isActive;
    private Boolean isDefault;
}
