package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for content steal analysis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentStealAnalysisResponse {

    private UUID jobId;
    private String sourceUrl;
    private String sourceTitle;

    // Analysis
    private Integer wordCount;
    private Integer headingsCount;
    private List<String> headings;
    private LocalDate publishDate;
    private Integer estimatedSeoScore;
    private Integer estimatedPosition;
    private Integer estimatedTraffic;

    // Content Analysis
    private List<String> mainTopics;
    private List<String> missingTopics;
    private List<String> keywordsTargeted;
    private List<String> keywordsOpportunities;

    // Improvement Recommendations
    private List<ImprovementSuggestion> suggestions;
    private Integer suggestedWordCount;
    private List<String> suggestedAdditionalSections;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImprovementSuggestion {
        private String type;
        private String title;
        private String description;
        private Integer impactScore;
    }
}
