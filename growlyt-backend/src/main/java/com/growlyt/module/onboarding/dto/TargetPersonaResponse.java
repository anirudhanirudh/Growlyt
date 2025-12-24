package com.growlyt.module.onboarding.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Target Persona.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetPersonaResponse {

    private UUID id;
    private UUID businessProfileId;

    // Identity
    private String name;
    private String roleTitle;
    private String avatarUrl;

    // Demographics
    private String ageRange;
    private String gender;
    private String incomeRange;
    private String educationLevel;
    private String locationType;

    // Professional (B2B)
    private String companySize;
    private String industry;
    private String decisionMakingRole;

    // Psychographics
    private List<String> goals;
    private List<String> painPoints;
    private List<String> motivations;
    private List<String> objections;

    // Behavior
    private List<String> informationSources;
    private List<String> preferredContentTypes;
    private String buyingJourneyStage;
    private List<String> purchaseTriggers;

    // Keywords & Topics
    private List<String> searchTerms;
    private List<String> topicsOfInterest;

    // Status
    private boolean aiGenerated;
    private BigDecimal aiConfidenceScore;
    private Integer priority;
    private String priorityLabel;
    private boolean active;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;
}
