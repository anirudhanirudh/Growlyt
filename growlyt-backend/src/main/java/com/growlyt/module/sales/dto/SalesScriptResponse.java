package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for sales script.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesScriptResponse {
    private UUID id;
    private String name;
    private String description;
    private String scriptType;
    private String scriptTypeDisplayName;

    private List<OpeningLine> openingLines;
    private List<String> discoveryQuestions;
    private List<ValueProposition> valuePropositions;
    private Map<String, List<String>> objectionHandlers;
    private List<String> closingLines;
    private String voicemailScript;

    private List<String> personalizationFields;
    private Map<String, Object> industryVariants;

    private PerformanceMetrics performance;

    private boolean isActive;
    private boolean isDefault;
    private Instant createdAt;
    private Instant updatedAt;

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

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceMetrics {
        private Integer useCount;
        private Integer avgCallDurationSeconds;
        private BigDecimal meetingConversionRate;
    }
}
