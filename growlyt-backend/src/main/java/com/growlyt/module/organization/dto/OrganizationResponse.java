package com.growlyt.module.organization.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for organization details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {

    private UUID id;
    private String name;
    private String slug;
    private String logoUrl;
    private String websiteUrl;
    private String industry;
    private String companySize;
    private String timezone;
    private Map<String, Object> settings;
    private String subscriptionTier;
    private String subscriptionStatus;
    private Instant trialEndsAt;
    private int memberCount;
    private int memberLimit;
    private Instant createdAt;
    private Instant updatedAt;
}
