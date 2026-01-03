package com.growlyt.module.agency.service;

import com.growlyt.module.agency.dto.DomainVerificationResponse;
import com.growlyt.module.agency.dto.VerifyDomainRequest;
import com.growlyt.module.agency.entity.Agency;
import com.growlyt.module.agency.entity.WhiteLabelSettings;
import com.growlyt.module.agency.repository.WhiteLabelSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.xbill.DNS.*;
import org.xbill.DNS.Record;

import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service for domain verification and SSL certificate provisioning.
 * Handles DNS record verification and integration with SSL providers.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DomainVerificationService {

    private static final String VERIFICATION_PREFIX = "_growlyt-verify";
    private static final String EXPECTED_CNAME_TARGET = "portal.growlyt.com";
    private static final Duration DNS_TIMEOUT = Duration.ofSeconds(10);

    private final WhiteLabelSettingsRepository whiteLabelSettingsRepository;

    /**
     * Verify a custom domain for an agency.
     */
    @Transactional
    public DomainVerificationResponse verifyDomain(Agency agency, VerifyDomainRequest request) {
        log.info("Verifying domain {} for agency {}", request.getDomain(), agency.getId());

        WhiteLabelSettings settings = whiteLabelSettingsRepository
                .findByAgencyId(agency.getId())
                .orElseThrow(() -> new IllegalStateException("White-label settings not found"));

        String domain = request.getDomain().toLowerCase().trim();

        // Validate domain format
        if (!isValidDomain(domain)) {
            return buildErrorResponse(domain, "Invalid domain format");
        }

        // Check for required DNS records
        List<DomainVerificationResponse.RequiredRecord> requiredRecords = new ArrayList<>();

        // Check CNAME record
        DomainVerificationResponse.RequiredRecord cnameRecord = verifyCnameRecord(domain);
        requiredRecords.add(cnameRecord);

        // Check TXT verification record
        String verificationToken = generateVerificationToken(agency.getId());
        DomainVerificationResponse.RequiredRecord txtRecord = verifyTxtRecord(domain, verificationToken);
        requiredRecords.add(txtRecord);

        // Determine overall verification status
        boolean allRecordsFound = requiredRecords.stream().allMatch(DomainVerificationResponse.RequiredRecord::isFound);

        // Update settings if verified
        if (allRecordsFound) {
            settings.setDomainVerified(true);
            settings.setDomainVerifiedAt(LocalDateTime.now());
            whiteLabelSettingsRepository.save(settings);

            // Trigger SSL certificate provisioning asynchronously
            provisionSslCertificateAsync(agency.getId(), domain);
        }

        // Increment check count
        int checkCount = settings.getDomainCheckCount() != null ? settings.getDomainCheckCount() + 1 : 1;
        settings.setDomainCheckCount(checkCount);
        settings.setDomainLastCheckedAt(LocalDateTime.now());
        whiteLabelSettingsRepository.save(settings);

        return DomainVerificationResponse.builder()
                .domainType("custom_domain")
                .domain(domain)
                .verified(allRecordsFound)
                .verifiedAt(allRecordsFound ? Instant.now() : null)
                .verificationMethod("DNS")
                .requiredRecords(requiredRecords)
                .ssl(buildSslInfo(settings))
                .checkCount(checkCount)
                .lastCheckAt(Instant.now().toString())
                .build();
    }

    /**
     * Generate the expected DNS records for a domain.
     */
    public List<Map<String, String>> getRequiredDnsRecords(Agency agency, String domain) {
        String verificationToken = generateVerificationToken(agency.getId());

        List<Map<String, String>> records = new ArrayList<>();

        // CNAME record
        Map<String, String> cnameRecord = new HashMap<>();
        cnameRecord.put("type", "CNAME");
        cnameRecord.put("name", domain);
        cnameRecord.put("value", EXPECTED_CNAME_TARGET);
        records.add(cnameRecord);

        // TXT verification record
        Map<String, String> txtRecord = new HashMap<>();
        txtRecord.put("type", "TXT");
        txtRecord.put("name", VERIFICATION_PREFIX + "." + domain);
        txtRecord.put("value", "growlyt-verify=" + verificationToken);
        records.add(txtRecord);

        return records;
    }

    /**
     * Verify CNAME record points to our portal.
     */
    private DomainVerificationResponse.RequiredRecord verifyCnameRecord(String domain) {
        try {
            Lookup lookup = new Lookup(domain, Type.CNAME);
            lookup.setResolver(new SimpleResolver());
            Record[] records = lookup.run();

            if (records != null && records.length > 0) {
                for (Record record : records) {
                    if (record instanceof CNAMERecord cnameRecord) {
                        String target = cnameRecord.getTarget().toString(true);
                        if (target.equalsIgnoreCase(EXPECTED_CNAME_TARGET) ||
                            target.equalsIgnoreCase(EXPECTED_CNAME_TARGET + ".")) {
                            return DomainVerificationResponse.RequiredRecord.builder()
                                    .type("CNAME")
                                    .name(domain)
                                    .value(EXPECTED_CNAME_TARGET)
                                    .found(true)
                                    .build();
                        }
                    }
                }
            }

            // Also check if A record resolves (for apex domains)
            if (checkARecord(domain)) {
                return DomainVerificationResponse.RequiredRecord.builder()
                        .type("CNAME")
                        .name(domain)
                        .value(EXPECTED_CNAME_TARGET)
                        .found(true)
                        .build();
            }
        } catch (Exception e) {
            log.warn("DNS lookup failed for domain {}: {}", domain, e.getMessage());
        }

        return DomainVerificationResponse.RequiredRecord.builder()
                .type("CNAME")
                .name(domain)
                .value(EXPECTED_CNAME_TARGET)
                .found(false)
                .build();
    }

    /**
     * Check A record for apex domains.
     */
    private boolean checkARecord(String domain) {
        try {
            InetAddress[] addresses = InetAddress.getAllByName(domain);
            // In production, you would check if these IPs match your infrastructure
            return addresses != null && addresses.length > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verify TXT record for domain ownership.
     */
    private DomainVerificationResponse.RequiredRecord verifyTxtRecord(String domain, String verificationToken) {
        String expectedValue = "growlyt-verify=" + verificationToken;
        String txtDomain = VERIFICATION_PREFIX + "." + domain;

        try {
            Lookup lookup = new Lookup(txtDomain, Type.TXT);
            lookup.setResolver(new SimpleResolver());
            Record[] records = lookup.run();

            if (records != null && records.length > 0) {
                for (Record record : records) {
                    if (record instanceof TXTRecord txtRecord) {
                        List<String> strings = txtRecord.getStrings();
                        for (String str : strings) {
                            if (str.equals(expectedValue)) {
                                return DomainVerificationResponse.RequiredRecord.builder()
                                        .type("TXT")
                                        .name(txtDomain)
                                        .value(expectedValue)
                                        .found(true)
                                        .build();
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("TXT record lookup failed for {}: {}", txtDomain, e.getMessage());
        }

        return DomainVerificationResponse.RequiredRecord.builder()
                .type("TXT")
                .name(txtDomain)
                .value(expectedValue)
                .found(false)
                .build();
    }

    /**
     * Generate verification token for an agency.
     */
    private String generateVerificationToken(UUID agencyId) {
        // Simple token based on agency ID - in production use HMAC
        return agencyId.toString().replace("-", "").substring(0, 16);
    }

    /**
     * Validate domain format.
     */
    private boolean isValidDomain(String domain) {
        if (domain == null || domain.isEmpty()) {
            return false;
        }

        // Basic domain validation
        String domainRegex = "^[a-z0-9]+([-\\.]{1}[a-z0-9]+)*\\.[a-z]{2,}$";
        return domain.matches(domainRegex);
    }

    /**
     * Build error response.
     */
    private DomainVerificationResponse buildErrorResponse(String domain, String error) {
        return DomainVerificationResponse.builder()
                .domainType("custom_domain")
                .domain(domain)
                .verified(false)
                .verificationMethod("DNS")
                .requiredRecords(Collections.emptyList())
                .checkCount(0)
                .lastCheckAt(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Build SSL info from settings.
     */
    private DomainVerificationResponse.SslInfo buildSslInfo(WhiteLabelSettings settings) {
        if (settings.getSslStatus() == null) {
            return null;
        }

        return DomainVerificationResponse.SslInfo.builder()
                .status(settings.getSslStatus())
                .certificateId(settings.getSslCertificateId())
                .issuedAt(settings.getSslIssuedAt() != null ? settings.getSslIssuedAt().toString() : null)
                .expiresAt(settings.getSslExpiresAt() != null ? settings.getSslExpiresAt().toString() : null)
                .build();
    }

    /**
     * Provision SSL certificate asynchronously.
     */
    @Async
    public void provisionSslCertificateAsync(UUID agencyId, String domain) {
        log.info("Provisioning SSL certificate for domain {} (agency {})", domain, agencyId);

        try {
            // In production, this would integrate with Let's Encrypt, AWS ACM, or Cloudflare
            // For now, we simulate the provisioning process

            WhiteLabelSettings settings = whiteLabelSettingsRepository
                    .findByAgencyId(agencyId)
                    .orElseThrow();

            // Set status to provisioning
            settings.setSslStatus("provisioning");
            whiteLabelSettingsRepository.save(settings);

            // Simulate certificate provisioning delay
            Thread.sleep(5000);

            // Update with certificate info
            settings.setSslStatus("active");
            settings.setSslCertificateId(UUID.randomUUID().toString());
            settings.setSslIssuedAt(LocalDateTime.now());
            settings.setSslExpiresAt(LocalDateTime.now().plusDays(90)); // Let's Encrypt style
            whiteLabelSettingsRepository.save(settings);

            log.info("SSL certificate provisioned for domain {}", domain);

        } catch (Exception e) {
            log.error("Failed to provision SSL certificate for domain {}", domain, e);

            try {
                WhiteLabelSettings settings = whiteLabelSettingsRepository
                        .findByAgencyId(agencyId)
                        .orElseThrow();
                settings.setSslStatus("failed");
                whiteLabelSettingsRepository.save(settings);
            } catch (Exception ex) {
                log.error("Failed to update SSL status", ex);
            }
        }
    }

    /**
     * Refresh SSL certificate.
     */
    @Transactional
    public void refreshSslCertificate(Agency agency) {
        WhiteLabelSettings settings = whiteLabelSettingsRepository
                .findByAgencyId(agency.getId())
                .orElseThrow(() -> new IllegalStateException("White-label settings not found"));

        if (settings.getCustomDomain() == null || !settings.getDomainVerified()) {
            throw new IllegalStateException("Domain must be verified before refreshing SSL");
        }

        // Check if certificate needs renewal (within 30 days of expiry)
        if (settings.getSslExpiresAt() != null &&
            settings.getSslExpiresAt().isAfter(LocalDateTime.now().plusDays(30))) {
            log.info("SSL certificate does not need renewal yet");
            return;
        }

        provisionSslCertificateAsync(agency.getId(), settings.getCustomDomain());
    }
}
