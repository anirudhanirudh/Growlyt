package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for AI script generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateScriptRequest {

    @NotNull(message = "Business context is required")
    private BusinessContext businessContext;

    private String scriptType;
    private String tone;
    private Integer maxDurationSeconds;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BusinessContext {
        private String product;
        private String targetAudience;
        private List<String> valueProps;
        private List<String> competitors;
    }
}
