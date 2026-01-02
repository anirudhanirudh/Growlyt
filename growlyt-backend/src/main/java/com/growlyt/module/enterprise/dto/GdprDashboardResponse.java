package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "GDPR compliance dashboard response")
public class GdprDashboardResponse {

    private Summary summary;
    private List<GdprRequestResponse> recentRequests;
    private CookieConsentSettings cookieSettings;
    private DataRetentionSettings dataRetention;
    private ComplianceStatus complianceStatus;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private int totalRequests;
        private int pendingRequests;
        private int overdueRequests;
        private int completedThisMonth;
        private double averageResponseTimeDays;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CookieConsentSettings {
        private boolean enabled;
        private String consentMessage;
        private List<String> cookieCategories;
        private boolean requireExplicitConsent;
        private String privacyPolicyUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataRetentionSettings {
        private int auditLogRetentionDays;
        private int sessionLogRetentionDays;
        private int leadDataRetentionDays;
        private Instant nextCleanupAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComplianceStatus {
        private boolean gdprCompliant;
        private boolean ccpaCompliant;
        private List<String> warnings;
        private List<String> recommendations;
        private Instant lastAuditAt;
    }
}
