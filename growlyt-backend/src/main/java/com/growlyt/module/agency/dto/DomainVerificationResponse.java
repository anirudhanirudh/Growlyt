package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for domain verification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DomainVerificationResponse {

    private UUID id;
    private String domainType;
    private String domain;
    private Boolean verified;
    private Instant verifiedAt;
    private String verificationMethod;
    private List<RequiredRecord> requiredRecords;
    private SslInfo ssl;
    private String lastCheckAt;
    private int checkCount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequiredRecord {
        private String type;
        private String name;
        private String value;
        private boolean found;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SslInfo {
        private String status;
        private String certificateId;
        private String issuedAt;
        private String expiresAt;
    }
}
