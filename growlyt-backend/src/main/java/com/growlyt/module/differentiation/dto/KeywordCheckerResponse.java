package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for keyword checker tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCheckerResponse {

    private String keyword;
    private Integer difficultyScore;
    private String difficultyLevel;

    private Integer estimatedSearchVolume;
    private BigDecimal estimatedCpc;
    private String competitionLevel;

    private List<RelatedKeyword> relatedKeywords;
    private List<String> contentSuggestions;
    private SearchIntent searchIntent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RelatedKeyword {
        private String keyword;
        private Integer estimatedVolume;
        private Integer difficulty;
        private String type;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchIntent {
        private String primaryIntent;
        private Integer informationalScore;
        private Integer transactionalScore;
        private Integer navigationalScore;
        private Integer commercialScore;
    }
}
