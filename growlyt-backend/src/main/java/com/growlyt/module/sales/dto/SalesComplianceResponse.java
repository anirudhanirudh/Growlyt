package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for sales compliance.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesComplianceResponse {
    private UUID id;
    private String phone;
    private String email;

    // Phone DNC
    private boolean dncPhone;
    private Instant dncPhoneAddedAt;
    private String dncPhoneSource;

    // Email DNC
    private boolean dncEmail;
    private Instant dncEmailAddedAt;
    private String dncEmailSource;

    // Consent - Call
    private Boolean callConsent;
    private Instant callConsentAt;

    // Consent - SMS
    private Boolean smsConsent;
    private Instant smsConsentAt;

    // Consent - Email
    private Boolean emailConsent;
    private Instant emailConsentAt;

    // TCPA
    private Boolean tcpaConsent;
    private Instant tcpaConsentAt;

    private Instant createdAt;
    private Instant updatedAt;
}
