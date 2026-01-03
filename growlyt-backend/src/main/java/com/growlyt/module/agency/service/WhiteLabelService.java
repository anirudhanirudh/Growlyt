package com.growlyt.module.agency.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.entity.*;
import com.growlyt.module.agency.repository.*;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for white-label configuration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WhiteLabelService {

    private final AgencyRepository agencyRepository;
    private final WhiteLabelSettingsRepository settingsRepository;
    private final AuditService auditService;

    /**
     * Get white-label settings for agency.
     */
    @Transactional(readOnly = true)
    public WhiteLabelSettingsResponse getSettings(UUID organizationId) {
        Agency agency = agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));

        WhiteLabelSettings settings = settingsRepository.findByAgencyId(agency.getId())
                .orElseGet(() -> createDefaultSettings(agency));

        return mapToResponse(settings);
    }

    /**
     * Update white-label settings.
     */
    @Transactional
    public WhiteLabelSettingsResponse updateSettings(UUID organizationId, UpdateWhiteLabelRequest request) {
        Agency agency = agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));

        WhiteLabelSettings settings = settingsRepository.findByAgencyId(agency.getId())
                .orElseGet(() -> createDefaultSettings(agency));

        // Update branding
        if (request.getBrandName() != null) {
            settings.setBrandName(request.getBrandName());
        }
        if (request.getLogoUrl() != null) {
            settings.setLogoUrl(request.getLogoUrl());
        }
        if (request.getLogoDarkUrl() != null) {
            settings.setLogoDarkUrl(request.getLogoDarkUrl());
        }
        if (request.getFaviconUrl() != null) {
            settings.setFaviconUrl(request.getFaviconUrl());
        }
        if (request.getPrimaryColor() != null) {
            settings.setPrimaryColor(request.getPrimaryColor());
        }
        if (request.getSecondaryColor() != null) {
            settings.setSecondaryColor(request.getSecondaryColor());
        }
        if (request.getAccentColor() != null) {
            settings.setAccentColor(request.getAccentColor());
        }
        if (request.getFontFamily() != null) {
            settings.setFontFamily(request.getFontFamily());
        }
        if (request.getCustomCss() != null) {
            settings.setCustomCss(request.getCustomCss());
        }

        // Update domain settings
        if (request.getCustomDomain() != null) {
            String newDomain = request.getCustomDomain().toLowerCase();
            if (!newDomain.equals(settings.getCustomDomain())) {
                // Check if domain is already in use
                if (settingsRepository.existsByCustomDomain(newDomain)) {
                    throw new ConflictException("Custom domain is already in use");
                }
                settings.setCustomDomain(newDomain);
                settings.setCustomDomainVerified(false);
                settings.setCustomDomainSslStatus("pending");
                settings.setCustomDomainDnsRecords(generateDnsRecords(newDomain, "custom_domain"));
            }
        }

        // Update email settings
        if (request.getEmailFromName() != null) {
            settings.setEmailFromName(request.getEmailFromName());
        }
        if (request.getEmailFromDomain() != null) {
            String newDomain = request.getEmailFromDomain().toLowerCase();
            if (!newDomain.equals(settings.getEmailFromDomain())) {
                if (settingsRepository.existsByEmailFromDomain(newDomain)) {
                    throw new ConflictException("Email domain is already in use");
                }
                settings.setEmailFromDomain(newDomain);
                settings.setEmailFromDomainVerified(false);
            }
        }
        if (request.getEmailReplyTo() != null) {
            settings.setEmailReplyTo(request.getEmailReplyTo());
        }

        // Update support settings
        if (request.getSupportEmail() != null) {
            settings.setSupportEmail(request.getSupportEmail());
        }
        if (request.getSupportUrl() != null) {
            settings.setSupportUrl(request.getSupportUrl());
        }
        if (request.getPrivacyPolicyUrl() != null) {
            settings.setPrivacyPolicyUrl(request.getPrivacyPolicyUrl());
        }
        if (request.getTermsUrl() != null) {
            settings.setTermsUrl(request.getTermsUrl());
        }
        if (request.getHidePoweredBy() != null) {
            // Check if agency is verified for this feature
            if (request.getHidePoweredBy() && !agency.getIsVerified()) {
                throw new ForbiddenException("Hide 'Powered By' requires an Enterprise plan");
            }
            settings.setHidePoweredBy(request.getHidePoweredBy());
        }

        settings = settingsRepository.save(settings);

        auditService.logAsync("WhiteLabelSettings", settings.getId(), "UPDATE", null,
                Map.of("agencyId", agency.getId().toString()));

        return mapToResponse(settings);
    }

    /**
     * Verify a domain.
     */
    @Transactional
    public DomainVerificationResponse verifyDomain(UUID organizationId, VerifyDomainRequest request) {
        Agency agency = agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));

        WhiteLabelSettings settings = settingsRepository.findByAgencyId(agency.getId())
                .orElseThrow(() -> new ResourceNotFoundException("WhiteLabelSettings", "agencyId", agency.getId()));

        boolean isCustomDomain = "custom_domain".equals(request.getDomainType());
        String configuredDomain = isCustomDomain ? settings.getCustomDomain() : settings.getEmailFromDomain();

        if (configuredDomain == null || !configuredDomain.equals(request.getDomain())) {
            throw new BusinessException("DOMAIN_MISMATCH",
                    "Domain does not match configured " + request.getDomainType());
        }

        // Perform DNS verification (simulated)
        boolean verified = performDnsVerification(request.getDomain(), request.getDomainType());

        if (verified) {
            if (isCustomDomain) {
                settings.setCustomDomainVerified(true);
                settings.setCustomDomainSslStatus("provisioning");
                // Trigger async SSL provisioning
                provisionSslCertificateAsync(agency.getId(), request.getDomain());
            } else {
                settings.setEmailFromDomainVerified(true);
            }
            settingsRepository.save(settings);
        }

        List<Map<String, String>> dnsRecords = isCustomDomain ?
                settings.getCustomDomainDnsRecords() :
                generateDnsRecords(request.getDomain(), request.getDomainType());

        List<DomainVerificationResponse.RequiredRecord> requiredRecords = dnsRecords.stream()
                .map(r -> DomainVerificationResponse.RequiredRecord.builder()
                        .type(r.get("type"))
                        .name(r.get("name"))
                        .value(r.get("value"))
                        .found(verified)
                        .build())
                .toList();

        DomainVerificationResponse.SslInfo sslInfo = null;
        if (isCustomDomain) {
            sslInfo = DomainVerificationResponse.SslInfo.builder()
                    .status(settings.getCustomDomainSslStatus())
                    .build();
        }

        return DomainVerificationResponse.builder()
                .domainType(request.getDomainType())
                .domain(request.getDomain())
                .verified(verified)
                .verifiedAt(verified ? Instant.now() : null)
                .verificationMethod("dns_txt")
                .requiredRecords(requiredRecords)
                .ssl(sslInfo)
                .checkCount(1)
                .lastCheckAt(Instant.now().toString())
                .build();
    }

    // Helper methods

    private WhiteLabelSettings createDefaultSettings(Agency agency) {
        WhiteLabelSettings settings = WhiteLabelSettings.builder()
                .agency(agency)
                .brandName(agency.getAgencyName())
                .build();
        return settingsRepository.save(settings);
    }

    private WhiteLabelSettingsResponse mapToResponse(WhiteLabelSettings settings) {
        List<WhiteLabelSettingsResponse.DnsRecord> dnsRecords = settings.getCustomDomainDnsRecords() != null ?
                settings.getCustomDomainDnsRecords().stream()
                        .map(r -> WhiteLabelSettingsResponse.DnsRecord.builder()
                                .type(r.get("type"))
                                .name(r.get("name"))
                                .value(r.get("value"))
                                .build())
                        .toList() :
                List.of();

        return WhiteLabelSettingsResponse.builder()
                .id(settings.getId())
                .agencyId(settings.getAgency().getId())
                .branding(WhiteLabelSettingsResponse.Branding.builder()
                        .brandName(settings.getBrandName())
                        .logoUrl(settings.getLogoUrl())
                        .logoDarkUrl(settings.getLogoDarkUrl())
                        .faviconUrl(settings.getFaviconUrl())
                        .primaryColor(settings.getPrimaryColor())
                        .secondaryColor(settings.getSecondaryColor())
                        .accentColor(settings.getAccentColor())
                        .fontFamily(settings.getFontFamily())
                        .customCss(settings.getCustomCss())
                        .build())
                .domain(WhiteLabelSettingsResponse.DomainConfig.builder()
                        .customDomain(settings.getCustomDomain())
                        .verified(settings.getCustomDomainVerified())
                        .sslStatus(settings.getCustomDomainSslStatus())
                        .dnsRecords(dnsRecords)
                        .build())
                .email(WhiteLabelSettingsResponse.EmailConfig.builder()
                        .fromName(settings.getEmailFromName())
                        .fromDomain(settings.getEmailFromDomain())
                        .domainVerified(settings.getEmailFromDomainVerified())
                        .replyTo(settings.getEmailReplyTo())
                        .build())
                .support(WhiteLabelSettingsResponse.SupportConfig.builder()
                        .email(settings.getSupportEmail())
                        .url(settings.getSupportUrl())
                        .privacyPolicyUrl(settings.getPrivacyPolicyUrl())
                        .termsUrl(settings.getTermsUrl())
                        .build())
                .hidePoweredBy(settings.getHidePoweredBy())
                .createdAt(settings.getCreatedAt())
                .updatedAt(settings.getUpdatedAt())
                .build();
    }

    private List<Map<String, String>> generateDnsRecords(String domain, String type) {
        String verificationToken = UUID.randomUUID().toString().substring(0, 16);

        if ("custom_domain".equals(type)) {
            return List.of(
                    Map.of(
                            "type", "CNAME",
                            "name", domain,
                            "value", "app.growlyt.com"
                    ),
                    Map.of(
                            "type", "TXT",
                            "name", "_growlyt." + domain,
                            "value", "growlyt-verify=" + verificationToken
                    )
            );
        } else {
            return List.of(
                    Map.of(
                            "type", "TXT",
                            "name", "_dmarc." + domain,
                            "value", "v=DMARC1; p=none; rua=mailto:dmarc@growlyt.com"
                    ),
                    Map.of(
                            "type", "TXT",
                            "name", domain,
                            "value", "v=spf1 include:_spf.growlyt.com ~all"
                    ),
                    Map.of(
                            "type", "CNAME",
                            "name", "em._domainkey." + domain,
                            "value", "em._domainkey.growlyt.com"
                    )
            );
        }
    }

    private boolean performDnsVerification(String domain, String domainType) {
        // In production, this would perform actual DNS lookups
        // For now, simulate verification
        log.info("Performing DNS verification for {} (type: {})", domain, domainType);
        return true;
    }

    @Async
    public void provisionSslCertificateAsync(UUID agencyId, String domain) {
        // In production, this would trigger SSL certificate provisioning via Let's Encrypt or similar
        log.info("Starting SSL provisioning for domain {} (agency: {})", domain, agencyId);

        try {
            // Simulate SSL provisioning delay
            Thread.sleep(5000);

            settingsRepository.findByAgencyId(agencyId).ifPresent(settings -> {
                settings.setCustomDomainSslStatus("active");
                settingsRepository.save(settings);
                log.info("SSL certificate provisioned for domain {}", domain);
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("SSL provisioning interrupted for domain {}", domain);
        }
    }
}
