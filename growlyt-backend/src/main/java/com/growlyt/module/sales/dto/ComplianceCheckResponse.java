package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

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
    private DncStatus dncStatus;
    private TcpaStatus tcpaStatus;
    private TimeRestrictions restrictions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DncStatus {
        private boolean isOnInternalDnc;
        private boolean isOnNationalDnc;
        private boolean isOnStateDnc;
        private boolean canContact;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TcpaStatus {
        private boolean hasConsent;
        private Instant consentDate;
        private String consentSource;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeRestrictions {
        private String timezone;
        private CallableHours callableHours;
        private boolean currentlyCallable;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CallableHours {
            private String start;
            private String end;
        }
    }
}
