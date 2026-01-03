package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for SEO audit tool.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeoAuditResponse {

    private String url;
    private Integer overallScore;
    private String grade;

    private List<AuditCategory> categories;
    private List<Issue> issues;
    private List<String> recommendations;

    private TechnicalSeo technicalSeo;
    private ContentAnalysis contentAnalysis;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuditCategory {
        private String name;
        private Integer score;
        private String status;
        private Integer issueCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Issue {
        private String severity;
        private String category;
        private String title;
        private String description;
        private String howToFix;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TechnicalSeo {
        private Boolean hasHttps;
        private Boolean hasSitemap;
        private Boolean hasRobotsTxt;
        private Integer pageLoadTime;
        private Boolean isMobileResponsive;
        private Integer brokenLinks;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentAnalysis {
        private Integer wordCount;
        private Integer headingCount;
        private Integer imageCount;
        private Integer imagesWithoutAlt;
        private Boolean hasMetaDescription;
        private Boolean hasMetaTitle;
        private Integer readabilityScore;
    }
}
