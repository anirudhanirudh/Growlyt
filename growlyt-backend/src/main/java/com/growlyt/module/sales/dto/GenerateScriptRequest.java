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

    @NotNull(message = "Script type is required")
    private String type;

    private String industry;
    private String targetPersona;
    private String productDescription;
    private List<String> valuePropositions;
    private List<String> commonObjections;
    private String tone;
    private Integer maxDurationSeconds;

    // Optional business context for more detailed generation
    private BusinessContext businessContext;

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
