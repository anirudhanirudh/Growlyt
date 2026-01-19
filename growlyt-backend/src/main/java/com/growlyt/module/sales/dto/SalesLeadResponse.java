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
 * Response DTO for sales lead.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesLeadResponse {
    private UUID id;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private String fullName;
    private String company;
    private String jobTitle;

    // Validation
    private ValidationInfo emailValidation;
    private ValidationInfo phoneValidation;

    // Enrichment
    private String enrichmentStatus;
    private EnrichmentData enrichment;

    // Scoring
    private ScoringInfo scoring;

    // Status
    private String status;
    private String statusDisplayName;
    private Instant statusChangedAt;

    // Outreach
    private OutreachInfo outreach;

    // Assignment
    private UUID assignedAgentId;
    private UUID assignedUserId;
    private String assignedUserName;

    // Source
    private String source;
    private Map<String, Object> sourceDetails;

    // Custom
    private Map<String, Object> customFields;
    private List<String> tags;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationInfo {
        private String status;
        private boolean deliverable;
        private String format;
        private boolean mxRecords;
        private boolean disposable;
        private boolean role;
        private boolean catchAll;
        private String provider;
        private String type; // For phone: MOBILE, LANDLINE, VOIP
        private String carrier;
        private String lineType;
        private String countryCode;
        private String formatted;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrichmentData {
        private PersonInfo person;
        private CompanyInfo company;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PersonInfo {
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
        public static class CompanyInfo {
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
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoringInfo {
        private Integer fitScore;
        private Integer intentScore;
        private Integer timingScore;
        private Integer totalScore;
        private String priority;
        private BigDecimal conversionProbability;
        private BigDecimal predictedDealValue;
        private String bestContactTime;
        private String bestChannel;
        private List<String> talkingPoints;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutreachInfo {
        private Integer callAttempts;
        private Integer emailAttempts;
        private Integer smsAttempts;
        private Instant lastContactedAt;
        private Instant nextContactAt;
    }
}
