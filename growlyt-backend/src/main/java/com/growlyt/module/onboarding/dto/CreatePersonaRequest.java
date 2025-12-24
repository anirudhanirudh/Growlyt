package com.growlyt.module.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for creating a target persona.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePersonaRequest {

    @NotBlank(message = "Persona name is required")
    @Size(max = 255, message = "Name must be less than 255 characters")
    private String name;

    @Size(max = 255, message = "Role title must be less than 255 characters")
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

    // Priority
    private Integer priority;
}
