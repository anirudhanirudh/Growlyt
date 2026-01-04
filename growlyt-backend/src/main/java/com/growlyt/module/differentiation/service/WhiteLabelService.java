package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.AgencyPartner;
import com.growlyt.module.differentiation.entity.AgencyWhiteLabelConfig;
import com.growlyt.module.differentiation.repository.AgencyPartnerRepository;
import com.growlyt.module.differentiation.repository.AgencyWhiteLabelConfigRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * Service for white label configuration management for agency partners.
 */
@Slf4j
@Service("agencyPartnerWhiteLabelService")
@RequiredArgsConstructor
public class WhiteLabelService {

    private final AgencyWhiteLabelConfigRepository whiteLabelConfigRepository;
    private final AgencyPartnerRepository agencyPartnerRepository;
    private final AuditService auditService;

    /**
     * Get white label configuration.
     */
    @Transactional(readOnly = true)
    public WhiteLabelConfigResponse getConfig(UUID userId) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        if (!partner.getWhiteLabelEnabled()) {
            throw new BusinessException("WHITE_LABEL_DISABLED", "White label is not enabled for your account");
        }

        AgencyWhiteLabelConfig config = whiteLabelConfigRepository.findByAgencyPartner_Id(partner.getId())
                .orElseGet(() -> createDefaultConfig(partner));

        return mapToResponse(config);
    }

    /**
     * Update white label configuration.
     */
    @Transactional
    public WhiteLabelConfigResponse updateConfig(UUID userId, UpdateWhiteLabelConfigRequest request) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        if (!partner.getWhiteLabelEnabled()) {
            throw new BusinessException("WHITE_LABEL_DISABLED", "White label is not enabled for your account");
        }

        AgencyWhiteLabelConfig config = whiteLabelConfigRepository.findByAgencyPartner_Id(partner.getId())
                .orElseGet(() -> createDefaultConfig(partner));

        // Update fields
        if (request.getBrandName() != null) {
            config.setBrandName(request.getBrandName());
        }
        if (request.getLogoUrl() != null) {
            config.setLogoUrl(request.getLogoUrl());
        }
        if (request.getLogoDarkUrl() != null) {
            config.setLogoDarkUrl(request.getLogoDarkUrl());
        }
        if (request.getFaviconUrl() != null) {
            config.setFaviconUrl(request.getFaviconUrl());
        }
        if (request.getPrimaryColor() != null) {
            config.setPrimaryColor(request.getPrimaryColor());
        }
        if (request.getSecondaryColor() != null) {
            config.setSecondaryColor(request.getSecondaryColor());
        }
        if (request.getAccentColor() != null) {
            config.setAccentColor(request.getAccentColor());
        }
        if (request.getCustomDomain() != null) {
            // Reset verification status when domain changes
            if (!request.getCustomDomain().equals(config.getCustomDomain())) {
                config.setDomainVerified(false);
                config.setSslProvisioned(false);
            }
            config.setCustomDomain(request.getCustomDomain());
        }
        if (request.getEmailFromName() != null) {
            config.setEmailFromName(request.getEmailFromName());
        }
        if (request.getEmailFromAddress() != null) {
            config.setEmailFromAddress(request.getEmailFromAddress());
        }
        if (request.getEmailReplyTo() != null) {
            config.setEmailReplyTo(request.getEmailReplyTo());
        }
        if (request.getTermsUrl() != null) {
            config.setTermsUrl(request.getTermsUrl());
        }
        if (request.getPrivacyUrl() != null) {
            config.setPrivacyUrl(request.getPrivacyUrl());
        }
        if (request.getSupportEmail() != null) {
            config.setSupportEmail(request.getSupportEmail());
        }
        if (request.getHidePoweredBy() != null) {
            config.setHidePoweredBy(request.getHidePoweredBy());
        }
        if (request.getCustomLoginPage() != null) {
            config.setCustomLoginPage(request.getCustomLoginPage());
        }
        if (request.getCustomOnboarding() != null) {
            config.setCustomOnboarding(request.getCustomOnboarding());
        }
        if (request.getCustomCss() != null) {
            config.setCustomCss(request.getCustomCss());
        }
        if (request.getCustomJs() != null) {
            config.setCustomJs(request.getCustomJs());
        }

        config = whiteLabelConfigRepository.save(config);

        auditService.logAsync("AgencyWhiteLabelConfig", config.getId(), "UPDATE", userId.toString(), Map.of());

        log.info("White label config updated for partner {}", partner.getId());

        return mapToResponse(config);
    }

    /**
     * Verify custom domain.
     */
    @Transactional
    public WhiteLabelConfigResponse.DomainVerificationInfo verifyDomain(UUID userId, String domain) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        AgencyWhiteLabelConfig config = whiteLabelConfigRepository.findByAgencyPartner_Id(partner.getId())
                .orElseThrow(() -> new BusinessException("NO_CONFIG", "White label configuration not found"));

        if (config.getCustomDomain() == null || !config.getCustomDomain().equals(domain)) {
            throw new BusinessException("DOMAIN_MISMATCH", "Domain does not match configured domain");
        }

        // In a real implementation, this would perform DNS verification
        // For now, we simulate the verification process
        String verificationToken = "growlyt-verify-" + partner.getId().toString().substring(0, 8);

        WhiteLabelConfigResponse.DomainVerificationInfo verificationInfo =
                WhiteLabelConfigResponse.DomainVerificationInfo.builder()
                        .recordType("CNAME")
                        .recordName("_growlyt." + domain)
                        .recordValue(verificationToken + ".verify.growlyt.com")
                        .recordFound(false)
                        .instructions("Add the following CNAME record to your DNS settings to verify domain ownership")
                        .build();

        // Simulate DNS check (in production, would actually check DNS)
        boolean verified = performDnsCheck(domain, verificationToken);

        if (verified) {
            config.setDomainVerified(true);
            whiteLabelConfigRepository.save(config);
            verificationInfo.setRecordFound(true);

            auditService.logAsync("AgencyWhiteLabelConfig", config.getId(), "DOMAIN_VERIFIED", userId.toString(),
                    Map.of("domain", domain));

            log.info("Domain {} verified for partner {}", domain, partner.getId());
        }

        return verificationInfo;
    }

    // Helper methods

    private AgencyWhiteLabelConfig createDefaultConfig(AgencyPartner partner) {
        AgencyWhiteLabelConfig config = AgencyWhiteLabelConfig.builder()
                .agencyPartner(partner)
                .brandName(partner.getCompanyName())
                .build();

        return whiteLabelConfigRepository.save(config);
    }

    private boolean performDnsCheck(String domain, String verificationToken) {
        // In a real implementation, this would check DNS records
        // For now, return false to indicate pending verification
        return false;
    }

    private WhiteLabelConfigResponse mapToResponse(AgencyWhiteLabelConfig config) {
        WhiteLabelConfigResponse.DomainVerificationInfo verificationInfo = null;
        if (config.getCustomDomain() != null && !config.getDomainVerified()) {
            String verificationToken = "growlyt-verify-" + config.getAgencyPartner().getId().toString().substring(0, 8);
            verificationInfo = WhiteLabelConfigResponse.DomainVerificationInfo.builder()
                    .recordType("CNAME")
                    .recordName("_growlyt." + config.getCustomDomain())
                    .recordValue(verificationToken + ".verify.growlyt.com")
                    .recordFound(false)
                    .instructions("Add the following CNAME record to your DNS settings")
                    .build();
        }

        return WhiteLabelConfigResponse.builder()
                .id(config.getId())
                .agencyPartnerId(config.getAgencyPartner() != null ? config.getAgencyPartner().getId() : null)
                .organizationId(config.getOrganization() != null ? config.getOrganization().getId() : null)
                .brandName(config.getBrandName())
                .logoUrl(config.getLogoUrl())
                .logoDarkUrl(config.getLogoDarkUrl())
                .faviconUrl(config.getFaviconUrl())
                .primaryColor(config.getPrimaryColor())
                .secondaryColor(config.getSecondaryColor())
                .accentColor(config.getAccentColor())
                .customDomain(config.getCustomDomain())
                .domainVerified(config.getDomainVerified())
                .sslProvisioned(config.getSslProvisioned())
                .domainVerification(verificationInfo)
                .emailFromName(config.getEmailFromName())
                .emailFromAddress(config.getEmailFromAddress())
                .emailReplyTo(config.getEmailReplyTo())
                .termsUrl(config.getTermsUrl())
                .privacyUrl(config.getPrivacyUrl())
                .supportEmail(config.getSupportEmail())
                .hidePoweredBy(config.getHidePoweredBy())
                .customLoginPage(config.getCustomLoginPage())
                .customOnboarding(config.getCustomOnboarding())
                .customCss(config.getCustomCss())
                .customJs(config.getCustomJs())
                .isActive(config.getIsActive())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }
}
