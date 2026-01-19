package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Sales compliance entity for DNC, TCPA, and consent tracking.
 */
@Entity
@Table(name = "sales_compliance")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesCompliance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // Contact Info
    @Column
    private String phone;

    @Column
    private String email;

    // DNC Status - Phone
    @Column(name = "dnc_phone")
    @Builder.Default
    private Boolean dncPhone = false;

    @Column(name = "dnc_phone_added_at")
    private Instant dncPhoneAddedAt;

    @Column(name = "dnc_phone_source")
    private String dncPhoneSource;

    // DNC Status - Email
    @Column(name = "dnc_email")
    @Builder.Default
    private Boolean dncEmail = false;

    @Column(name = "dnc_email_added_at")
    private Instant dncEmailAddedAt;

    @Column(name = "dnc_email_source")
    private String dncEmailSource;

    // Consent - Call
    @Column(name = "call_consent")
    private Boolean callConsent;

    @Column(name = "call_consent_at")
    private Instant callConsentAt;

    // Consent - SMS
    @Column(name = "sms_consent")
    private Boolean smsConsent;

    @Column(name = "sms_consent_at")
    private Instant smsConsentAt;

    // Consent - Email
    @Column(name = "email_consent")
    private Boolean emailConsent;

    @Column(name = "email_consent_at")
    private Instant emailConsentAt;

    // TCPA
    @Column(name = "tcpa_consent")
    private Boolean tcpaConsent;

    @Column(name = "tcpa_consent_text", columnDefinition = "TEXT")
    private String tcpaConsentText;

    @Column(name = "tcpa_consent_at")
    private Instant tcpaConsentAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public boolean canCall() {
        return !Boolean.TRUE.equals(dncPhone) && Boolean.TRUE.equals(callConsent);
    }

    public boolean canEmail() {
        return !Boolean.TRUE.equals(dncEmail) && Boolean.TRUE.equals(emailConsent);
    }

    public boolean canSms() {
        return !Boolean.TRUE.equals(dncPhone) && Boolean.TRUE.equals(smsConsent);
    }

    public boolean hasTcpaConsent() {
        return Boolean.TRUE.equals(tcpaConsent);
    }

    public void addToDncPhone(String source) {
        this.dncPhone = true;
        this.dncPhoneAddedAt = Instant.now();
        this.dncPhoneSource = source;
        this.callConsent = false;
        this.smsConsent = false;
    }

    public void addToDncEmail(String source) {
        this.dncEmail = true;
        this.dncEmailAddedAt = Instant.now();
        this.dncEmailSource = source;
        this.emailConsent = false;
    }

    public void recordCallConsent(boolean consent) {
        this.callConsent = consent;
        this.callConsentAt = Instant.now();
    }

    public void recordSmsConsent(boolean consent) {
        this.smsConsent = consent;
        this.smsConsentAt = Instant.now();
    }

    public void recordEmailConsent(boolean consent) {
        this.emailConsent = consent;
        this.emailConsentAt = Instant.now();
    }

    public void recordTcpaConsent(boolean consent, String consentText) {
        this.tcpaConsent = consent;
        this.tcpaConsentText = consentText;
        this.tcpaConsentAt = Instant.now();
    }
}
