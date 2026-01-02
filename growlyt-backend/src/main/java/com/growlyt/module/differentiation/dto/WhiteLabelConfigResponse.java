package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for white label configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhiteLabelConfigResponse {

    private UUID id;
    private UUID agencyPartnerId;
    private UUID organizationId;

    // Branding
    private String brandName;
    private String logoUrl;
    private String logoDarkUrl;
    private String faviconUrl;

    // Colors
    private String primaryColor;
    private String secondaryColor;
    private String accentColor;

    // Domain
    private String customDomain;
    private Boolean domainVerified;
    private Boolean sslProvisioned;
    private DomainVerificationInfo domainVerification;

    // Email
    private String emailFromName;
    private String emailFromAddress;
    private String emailReplyTo;

    // Legal
    private String termsUrl;
    private String privacyUrl;
    private String supportEmail;

    // Features
    private Boolean hidePoweredBy;
    private Boolean customLoginPage;
    private Boolean customOnboarding;

    // Custom CSS/JS
    private String customCss;
    private String customJs;

    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DomainVerificationInfo {
        private String recordType;
        private String recordName;
        private String recordValue;
        private Boolean recordFound;
        private String instructions;
    }
}
