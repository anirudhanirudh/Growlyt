package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for lead enrichment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrichLeadResponse {
    private UUID leadId;
    private String status;
    private PersonData person;
    private CompanyData company;

    // For backward compatibility
    private EnrichmentResult enrichment;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonData {
        private String fullName;
        private String linkedinUrl;
        private String title;
        private String seniority;
        private String department;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyData {
        private String name;
        private String domain;
        private String industry;
        private String size;
        private String revenue;
        private Integer founded;
        private List<String> technologies;
        private String fundingStage;
        private String totalFunding;
        private String website;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrichmentResult {
        private PersonEnrichment person;
        private CompanyEnrichment company;
        private ScoringEnrichment scoring;
        private Recommendations recommendations;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonEnrichment {
        private String fullName;
        private String linkedinUrl;
        private String title;
        private String seniority;
        private String department;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyEnrichment {
        private String name;
        private String domain;
        private String industry;
        private String size;
        private String revenue;
        private Integer founded;
        private List<String> technologies;
        private String fundingStage;
        private String totalFunding;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoringEnrichment {
        private Integer fitScore;
        private Integer intentScore;
        private Integer timingScore;
        private Integer totalScore;
        private String priority;
        private BigDecimal conversionProbability;
        private BigDecimal predictedDealValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recommendations {
        private String bestContactTime;
        private String bestChannel;
        private List<String> talkingPoints;
    }
}
