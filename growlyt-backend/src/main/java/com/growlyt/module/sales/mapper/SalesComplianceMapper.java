package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.AddToDncRequest;
import com.growlyt.module.sales.dto.ComplianceCheckResponse;
import com.growlyt.module.sales.dto.RecordConsentRequest;
import com.growlyt.module.sales.entity.SalesCompliance;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for SalesCompliance entity to DTOs.
 */
@Component
public class SalesComplianceMapper {

    public ComplianceCheckResponse toComplianceCheck(String phone, String email,
                                                      SalesCompliance phoneCompliance,
                                                      SalesCompliance emailCompliance) {
        boolean phoneOnDnc = phoneCompliance != null && Boolean.TRUE.equals(phoneCompliance.getDncListed());
        boolean emailOnDnc = emailCompliance != null && Boolean.TRUE.equals(emailCompliance.getDncListed());
        boolean phoneOptOut = phoneCompliance != null && Boolean.TRUE.equals(phoneCompliance.getOptedOut());
        boolean emailOptOut = emailCompliance != null && Boolean.TRUE.equals(emailCompliance.getOptedOut());

        boolean canCall = !phoneOnDnc && !phoneOptOut;
        boolean canEmail = !emailOnDnc && !emailOptOut;
        boolean canSms = !phoneOnDnc && !phoneOptOut;

        ComplianceCheckResponse.ConsentStatus callConsent = buildConsentStatus(phoneCompliance, "CALL");
        ComplianceCheckResponse.ConsentStatus emailConsent = buildConsentStatus(emailCompliance, "EMAIL");
        ComplianceCheckResponse.ConsentStatus smsConsent = buildConsentStatus(phoneCompliance, "SMS");

        return ComplianceCheckResponse.builder()
                .phone(phone)
                .email(email)
                .phoneStatus(ComplianceCheckResponse.PhoneStatus.builder()
                        .onDnc(phoneOnDnc)
                        .dncAddedAt(phoneCompliance != null ? phoneCompliance.getDncAddedAt() : null)
                        .dncReason(phoneCompliance != null ? phoneCompliance.getDncReason() : null)
                        .tcpaCompliant(phoneCompliance == null || Boolean.TRUE.equals(phoneCompliance.getTcpaCompliant()))
                        .lastCallAttempt(phoneCompliance != null ? phoneCompliance.getLastContactAttempt() : null)
                        .build())
                .emailStatus(ComplianceCheckResponse.EmailStatus.builder()
                        .onSuppression(emailOnDnc)
                        .suppressionAddedAt(emailCompliance != null ? emailCompliance.getDncAddedAt() : null)
                        .suppressionReason(emailCompliance != null ? emailCompliance.getDncReason() : null)
                        .canSpamCompliant(emailCompliance == null || Boolean.TRUE.equals(emailCompliance.getCanSpamCompliant()))
                        .gdprCompliant(emailCompliance == null || Boolean.TRUE.equals(emailCompliance.getGdprCompliant()))
                        .lastEmailSent(emailCompliance != null ? emailCompliance.getLastContactAttempt() : null)
                        .build())
                .consent(ComplianceCheckResponse.ConsentInfo.builder()
                        .call(callConsent)
                        .email(emailConsent)
                        .sms(smsConsent)
                        .build())
                .allowed(ComplianceCheckResponse.AllowedActions.builder()
                        .canCall(canCall)
                        .canEmail(canEmail)
                        .canSms(canSms)
                        .restrictions(buildRestrictions(phoneCompliance, emailCompliance))
                        .build())
                .build();
    }

    public SalesComplianceResponse toResponse(SalesCompliance entity) {
        if (entity == null) return null;

        return SalesComplianceResponse.builder()
                .id(entity.getId())
                .leadId(entity.getSalesLead() != null ? entity.getSalesLead().getId() : null)
                .contactType(entity.getContactType())
                .contactValue(entity.getContactValue())
                .dncListed(Boolean.TRUE.equals(entity.getDncListed()))
                .dncAddedAt(entity.getDncAddedAt())
                .dncReason(entity.getDncReason())
                .dncSource(entity.getDncSource())
                .optedOut(Boolean.TRUE.equals(entity.getOptedOut()))
                .optOutAt(entity.getOptOutAt())
                .optOutChannel(entity.getOptOutChannel())
                .consentGiven(Boolean.TRUE.equals(entity.getConsentGiven()))
                .consentType(entity.getConsentType())
                .consentTimestamp(entity.getConsentTimestamp())
                .consentSource(entity.getConsentSource())
                .consentText(entity.getConsentText())
                .consentIpAddress(entity.getConsentIpAddress())
                .tcpaCompliant(Boolean.TRUE.equals(entity.getTcpaCompliant()))
                .canSpamCompliant(Boolean.TRUE.equals(entity.getCanSpamCompliant()))
                .gdprCompliant(Boolean.TRUE.equals(entity.getGdprCompliant()))
                .lastContactAttempt(entity.getLastContactAttempt())
                .contactAttemptCount(entity.getContactAttemptCount())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<SalesComplianceResponse> toResponseList(List<SalesCompliance> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SalesCompliance toDncEntity(AddToDncRequest request) {
        return SalesCompliance.builder()
                .contactType(request.getType())
                .contactValue(request.getValue())
                .dncListed(true)
                .dncAddedAt(java.time.Instant.now())
                .dncReason(request.getReason())
                .dncSource(request.getSource())
                .build();
    }

    public SalesCompliance toConsentEntity(RecordConsentRequest request) {
        return SalesCompliance.builder()
                .contactType(request.getContactType())
                .contactValue(request.getContactValue())
                .consentGiven(request.getConsentGiven())
                .consentType(request.getConsentType())
                .consentTimestamp(java.time.Instant.now())
                .consentSource(request.getConsentSource())
                .consentText(request.getConsentText())
                .consentIpAddress(request.getIpAddress())
                .build();
    }

    private ComplianceCheckResponse.ConsentStatus buildConsentStatus(SalesCompliance compliance, String channel) {
        if (compliance == null) {
            return ComplianceCheckResponse.ConsentStatus.builder()
                    .given(false)
                    .type("NONE")
                    .build();
        }

        return ComplianceCheckResponse.ConsentStatus.builder()
                .given(Boolean.TRUE.equals(compliance.getConsentGiven()))
                .type(compliance.getConsentType())
                .timestamp(compliance.getConsentTimestamp())
                .source(compliance.getConsentSource())
                .build();
    }

    private List<String> buildRestrictions(SalesCompliance phoneCompliance, SalesCompliance emailCompliance) {
        List<String> restrictions = new java.util.ArrayList<>();

        if (phoneCompliance != null) {
            if (Boolean.TRUE.equals(phoneCompliance.getDncListed())) {
                restrictions.add("Phone on DNC list");
            }
            if (Boolean.TRUE.equals(phoneCompliance.getOptedOut())) {
                restrictions.add("Phone opted out");
            }
            if (!Boolean.TRUE.equals(phoneCompliance.getTcpaCompliant())) {
                restrictions.add("TCPA non-compliant");
            }
        }

        if (emailCompliance != null) {
            if (Boolean.TRUE.equals(emailCompliance.getDncListed())) {
                restrictions.add("Email on suppression list");
            }
            if (Boolean.TRUE.equals(emailCompliance.getOptedOut())) {
                restrictions.add("Email opted out");
            }
            if (!Boolean.TRUE.equals(emailCompliance.getGdprCompliant())) {
                restrictions.add("GDPR non-compliant");
            }
            if (!Boolean.TRUE.equals(emailCompliance.getCanSpamCompliant())) {
                restrictions.add("CAN-SPAM non-compliant");
            }
        }

        return restrictions;
    }

    /**
     * Inner response class for sales compliance responses.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SalesComplianceResponse {
        private Long id;
        private Long leadId;
        private String contactType;
        private String contactValue;
        private Boolean dncListed;
        private java.time.Instant dncAddedAt;
        private String dncReason;
        private String dncSource;
        private Boolean optedOut;
        private java.time.Instant optOutAt;
        private String optOutChannel;
        private Boolean consentGiven;
        private String consentType;
        private java.time.Instant consentTimestamp;
        private String consentSource;
        private String consentText;
        private String consentIpAddress;
        private Boolean tcpaCompliant;
        private Boolean canSpamCompliant;
        private Boolean gdprCompliant;
        private java.time.Instant lastContactAttempt;
        private Integer contactAttemptCount;
        private java.time.Instant createdAt;
        private java.time.Instant updatedAt;
    }
}
