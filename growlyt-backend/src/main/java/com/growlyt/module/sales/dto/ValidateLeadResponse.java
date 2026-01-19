package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Response DTO for lead validation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateLeadResponse {
    private UUID leadId;
    private ValidationResult validation;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationResult {
        private EmailValidation email;
        private PhoneValidation phone;
        private String overallStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailValidation {
        private String status;
        private boolean deliverable;
        private String format;
        private boolean mxRecords;
        private boolean disposable;
        private boolean role;
        private boolean catchAll;
        private String provider;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhoneValidation {
        private String status;
        private String type;
        private String carrier;
        private String lineType;
        private String countryCode;
        private String formatted;
    }
}
