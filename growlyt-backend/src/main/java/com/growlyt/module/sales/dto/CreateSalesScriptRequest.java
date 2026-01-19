package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating a sales script.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSalesScriptRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Script type is required")
    private String scriptType;

    @NotEmpty(message = "At least one opening line is required")
    private List<OpeningLine> openingLines;

    private List<String> discoveryQuestions;
    private List<ValueProposition> valuePropositions;
    private Map<String, List<String>> objectionHandlers;
    private List<String> closingLines;
    private String voicemailScript;

    private List<String> personalizationFields;
    private Map<String, Object> industryVariants;

    private boolean isDefault;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpeningLine {
        private String text;
        private String useWhen;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValueProposition {
        private String point;
        private String proof;
    }
}
