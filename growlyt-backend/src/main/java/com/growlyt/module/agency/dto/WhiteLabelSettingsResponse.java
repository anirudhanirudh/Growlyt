package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for white-label settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhiteLabelSettingsResponse {

    private UUID id;
    private UUID agencyId;
    private Branding branding;
    private DomainConfig domain;
    private EmailConfig email;
    private SupportConfig support;
    private Boolean hidePoweredBy;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Branding {
        private String brandName;
        private String logoUrl;
        private String logoDarkUrl;
        private String faviconUrl;
        private String primaryColor;
        private String secondaryColor;
        private String accentColor;
        private String fontFamily;
        private String customCss;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DomainConfig {
        private String customDomain;
        private Boolean verified;
        private String sslStatus;
        private List<DnsRecord> dnsRecords;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DnsRecord {
        private String type;
        private String name;
        private String value;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailConfig {
        private String fromName;
        private String fromDomain;
        private Boolean domainVerified;
        private String replyTo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupportConfig {
        private String email;
        private String url;
        private String privacyPolicyUrl;
        private String termsUrl;
    }
}
