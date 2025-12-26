package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SEOAnalysisResponse {
    private Integer overallScore;
    private Map<String, CheckResult> checks;
    private List<SEORecommendation> recommendations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CheckResult {
        private String status; // OK, WARNING, ERROR
        private String message;
        private Object value;
        private Object recommended;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SEORecommendation {
        private String type;
        private String priority;
        private String message;
        private List<LinkSuggestion> suggestions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LinkSuggestion {
        private String text;
        private String targetUrl;
    }
}
