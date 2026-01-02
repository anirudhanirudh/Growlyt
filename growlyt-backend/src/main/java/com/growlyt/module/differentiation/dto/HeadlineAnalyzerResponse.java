package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for headline analyzer tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeadlineAnalyzerResponse {

    private String headline;
    private Integer overallScore;
    private String grade;

    private Integer wordCount;
    private Integer characterCount;
    private String headlineType;

    private EmotionAnalysis emotion;
    private PowerAnalysis power;
    private ClarityAnalysis clarity;

    private List<String> suggestions;
    private List<String> alternativeHeadlines;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmotionAnalysis {
        private Integer score;
        private String dominantEmotion;
        private Integer emotionalWordCount;
        private List<String> emotionalWords;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PowerAnalysis {
        private Integer score;
        private Integer powerWordCount;
        private List<String> powerWords;
        private Boolean hasNumber;
        private Boolean hasQuestion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClarityAnalysis {
        private Integer score;
        private Boolean isSpecific;
        private Boolean hasActionWord;
        private String readabilityLevel;
    }
}
