package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Response DTO for compliance check.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceCheckResponse {
    private String phone;
    private String email;
    private PhoneStatus phoneStatus;
    private EmailStatus emailStatus;
    private AllowedActions allowed;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhoneStatus {
        private boolean onDnc;
        private Instant dncAddedAt;
        private String dncSource;
        private Boolean callConsent;
        private Boolean smsConsent;
        private Boolean tcpaConsent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailStatus {
        private boolean onDnc;
        private Instant dncAddedAt;
        private String dncSource;
        private Boolean emailConsent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllowedActions {
        private boolean canCall;
        private boolean canEmail;
        private boolean canSms;
        private List<String> restrictions;
    }
}
