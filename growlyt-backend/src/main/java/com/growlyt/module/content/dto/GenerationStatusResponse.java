package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerationStatusResponse {
    private UUID taskId;
    private String status;
    private Integer progress;
    private String currentStep;
    private Integer estimatedTimeRemaining;
    private String message;

    private List<GenerationStep> steps;
    private ArticleSummary article;
    private List<String> suggestions;
    private Integer processingTimeMs;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationStep {
        private String name;
        private String status;
        private Integer progress;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSummary {
        private UUID id;
        private String title;
        private Integer wordCount;
        private Integer seoScore;
    }
}
