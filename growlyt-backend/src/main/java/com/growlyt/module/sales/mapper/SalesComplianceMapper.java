package com.growlyt.module.sales.mapper;

import com.growlyt.module.sales.dto.ComplianceCheckResponse;
import com.growlyt.module.sales.dto.SalesComplianceResponse;
import com.growlyt.module.sales.entity.SalesCompliance;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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
        boolean phoneOnDnc = phoneCompliance != null && Boolean.TRUE.equals(phoneCompliance.getDncPhone());
        boolean emailOnDnc = emailCompliance != null && Boolean.TRUE.equals(emailCompliance.getDncEmail());

        boolean canCall = phoneCompliance == null || phoneCompliance.canCall();
        boolean canEmail = emailCompliance == null || emailCompliance.canEmail();
        boolean canSms = phoneCompliance == null || phoneCompliance.canSms();

        return ComplianceCheckResponse.builder()
                .phone(phone)
                .email(email)
                .phoneStatus(ComplianceCheckResponse.PhoneStatus.builder()
                        .onDnc(phoneOnDnc)
                        .dncAddedAt(phoneCompliance != null ? phoneCompliance.getDncPhoneAddedAt() : null)
                        .dncSource(phoneCompliance != null ? phoneCompliance.getDncPhoneSource() : null)
                        .callConsent(phoneCompliance != null ? phoneCompliance.getCallConsent() : null)
                        .smsConsent(phoneCompliance != null ? phoneCompliance.getSmsConsent() : null)
                        .tcpaConsent(phoneCompliance != null ? phoneCompliance.getTcpaConsent() : null)
                        .build())
                .emailStatus(ComplianceCheckResponse.EmailStatus.builder()
                        .onDnc(emailOnDnc)
                        .dncAddedAt(emailCompliance != null ? emailCompliance.getDncEmailAddedAt() : null)
                        .dncSource(emailCompliance != null ? emailCompliance.getDncEmailSource() : null)
                        .emailConsent(emailCompliance != null ? emailCompliance.getEmailConsent() : null)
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
                .phone(entity.getPhone())
                .email(entity.getEmail())
                .dncPhone(Boolean.TRUE.equals(entity.getDncPhone()))
                .dncPhoneAddedAt(entity.getDncPhoneAddedAt())
                .dncPhoneSource(entity.getDncPhoneSource())
                .dncEmail(Boolean.TRUE.equals(entity.getDncEmail()))
                .dncEmailAddedAt(entity.getDncEmailAddedAt())
                .dncEmailSource(entity.getDncEmailSource())
                .callConsent(entity.getCallConsent())
                .callConsentAt(entity.getCallConsentAt())
                .smsConsent(entity.getSmsConsent())
                .smsConsentAt(entity.getSmsConsentAt())
                .emailConsent(entity.getEmailConsent())
                .emailConsentAt(entity.getEmailConsentAt())
                .tcpaConsent(entity.getTcpaConsent())
                .tcpaConsentAt(entity.getTcpaConsentAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<SalesComplianceResponse> toResponseList(List<SalesCompliance> entities) {
        return entities.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private List<String> buildRestrictions(SalesCompliance phoneCompliance, SalesCompliance emailCompliance) {
        List<String> restrictions = new ArrayList<>();

        if (phoneCompliance != null) {
            if (Boolean.TRUE.equals(phoneCompliance.getDncPhone())) {
                restrictions.add("Phone on DNC list");
            }
            if (!Boolean.TRUE.equals(phoneCompliance.getCallConsent())) {
                restrictions.add("No call consent");
            }
            if (!Boolean.TRUE.equals(phoneCompliance.getTcpaConsent())) {
                restrictions.add("No TCPA consent");
            }
        }

        if (emailCompliance != null) {
            if (Boolean.TRUE.equals(emailCompliance.getDncEmail())) {
                restrictions.add("Email on suppression list");
            }
            if (!Boolean.TRUE.equals(emailCompliance.getEmailConsent())) {
                restrictions.add("No email consent");
            }
        }

        return restrictions;
    }
}
