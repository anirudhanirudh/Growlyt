package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for content grader tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentGraderResponse {

    private Integer overallScore;
    private String grade;

    private Integer wordCount;
    private Integer sentenceCount;
    private Integer paragraphCount;

    private ReadabilityMetrics readability;
    private SeoMetrics seo;
    private EngagementMetrics engagement;

    private List<Suggestion> suggestions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadabilityMetrics {
        private Integer score;
        private String level;
        private Double avgSentenceLength;
        private Double avgWordLength;
        private Integer fleschKincaidGrade;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeoMetrics {
        private Integer score;
        private Integer keywordDensity;
        private Integer headingCount;
        private Boolean hasKeywordInFirstParagraph;
        private Boolean hasKeywordInHeadings;
        private Integer internalLinkSuggestions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EngagementMetrics {
        private Integer score;
        private Integer questionCount;
        private Integer bulletListCount;
        private Boolean hasCallToAction;
        private Integer estimatedReadTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Suggestion {
        private String type;
        private String message;
        private String priority;
        private Integer impactScore;
    }
}
