package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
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
    private String type;

    private String industry;
    private String targetPersona;

    private ScriptContent content;
    private Map<String, String> variables;

    private boolean isDefault;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScriptContent {
        private List<String> openingLines;
        private List<String> discoveryQuestions;
        private List<String> valuePropositions;
        private Map<String, List<String>> objectionHandlers;
        private List<String> closingLines;
        private String voicemailScript;
    }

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
