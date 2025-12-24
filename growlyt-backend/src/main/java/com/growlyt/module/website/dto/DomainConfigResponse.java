package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.DomainType;
import com.growlyt.module.website.entity.SslStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for domain configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DomainConfigResponse {

    private UUID id;
    private UUID websiteId;

    // Domain info
    private String domain;
    private DomainType domainType;
    private String fullUrl;

    // DNS status
    private DnsStatus dns;

    // SSL status
    private SslInfo ssl;

    // Status
    private Boolean isPrimary;
    private Boolean isActive;
    private Boolean isReady;

    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * DNS status info.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DnsStatus {
        private Boolean configured;
        private Instant verifiedAt;
        private List<Map<String, String>> requiredRecords;
        private String verificationToken;
    }

    /**
     * SSL info.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SslInfo {
        private SslStatus status;
        private Instant issuedAt;
        private Instant expiresAt;
        private Boolean autoRenew;
        private Boolean expiringSoon;
    }
}
