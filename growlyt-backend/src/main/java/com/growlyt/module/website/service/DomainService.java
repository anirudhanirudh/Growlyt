package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.*;
import com.growlyt.module.website.mapper.DomainMapper;
import com.growlyt.module.website.repository.DomainConfigRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for domain configuration management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DomainService {

    private final DomainConfigRepository domainConfigRepository;
    private final WebsiteRepository websiteRepository;
    private final DomainMapper domainMapper;
    private final AuditService auditService;

    // Custom domain limits by tier
    private static final Map<SubscriptionTier, Integer> TIER_DOMAIN_LIMITS = Map.of(
            SubscriptionTier.STARTER, 0,  // No custom domains
            SubscriptionTier.GROWTH, 1,   // 1 custom domain
            SubscriptionTier.SCALE, 5,    // 5 custom domains
            SubscriptionTier.ENTERPRISE, -1, // Unlimited
            SubscriptionTier.AGENCY, -1  // Unlimited
    );

    /**
     * List all domains for a website.
     */
    @Transactional(readOnly = true)
    public List<DomainConfigResponse> listDomains(UUID websiteId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);

        List<DomainConfig> domains = domainConfigRepository
                .findByWebsite_IdOrderByIsPrimaryDescCreatedAtAsc(websiteId);

        return domainMapper.toResponses(domains);
    }

    /**
     * Get domain by ID.
     */
    @Transactional(readOnly = true)
    public DomainConfigResponse getDomain(UUID websiteId, UUID domainId, UUID organizationId) {
        verifyWebsiteOwnership(websiteId, organizationId);

        DomainConfig domain = domainConfigRepository.findByIdAndWebsite_Id(domainId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Domain", domainId));

        return domainMapper.toResponse(domain);
    }

    /**
     * Add a custom domain.
     */
    @Transactional
    public DomainConfigResponse addDomain(UUID websiteId, AddDomainRequest request, UUID organizationId) {
        log.info("Adding domain {} to website {}", request.getDomain(), websiteId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        // Validate tier limits
        validateTierLimits(website);

        // Normalize domain
        String domain = normalizeDomain(request.getDomain());

        // Check if domain is already registered
        if (domainConfigRepository.existsByDomain(domain)) {
            throw new ConflictException("Domain", "domain", domain);
        }

        // Generate verification token
        String verificationToken = UUID.randomUUID().toString();

        // Create domain config
        DomainConfig domainConfig = DomainConfig.builder()
                .website(website)
                .domain(domain)
                .domainType(DomainType.CUSTOM)
                .verificationToken(verificationToken)
                .isPrimary(Boolean.TRUE.equals(request.getSetPrimary()))
                .build();

        // Generate required DNS records
        domainConfig.generateDnsRecords();

        // If setting as primary, remove primary from others
        if (Boolean.TRUE.equals(request.getSetPrimary())) {
            domainConfigRepository.findByWebsite_IdAndIsPrimaryTrue(websiteId)
                    .ifPresent(existing -> {
                        existing.removePrimary();
                        domainConfigRepository.save(existing);
                    });
        }

        domainConfig = domainConfigRepository.save(domainConfig);

        // Log audit event
        auditService.logCreate("DomainConfig", domainConfig.getId(), domainConfig);

        log.info("Domain added successfully: {}", domainConfig.getId());

        return domainMapper.toResponse(domainConfig);
    }

    /**
     * Remove a domain.
     */
    @Transactional
    public void removeDomain(UUID websiteId, UUID domainId, UUID organizationId) {
        log.info("Removing domain {} from website {}", domainId, websiteId);

        verifyWebsiteOwnership(websiteId, organizationId);

        DomainConfig domain = domainConfigRepository.findByIdAndWebsite_Id(domainId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Domain", domainId));

        // Can't remove subdomain
        if (domain.isSubdomain()) {
            throw new BusinessException("CANNOT_REMOVE_SUBDOMAIN", "The subdomain cannot be removed");
        }

        // If this is primary, update website's custom domain field
        if (Boolean.TRUE.equals(domain.getIsPrimary())) {
            Website website = domain.getWebsite();
            website.setCustomDomain(null);
            websiteRepository.save(website);
        }

        domainConfigRepository.delete(domain);

        // Log audit event
        auditService.logDelete("DomainConfig", domain.getId(), domain);

        log.info("Domain removed successfully: {}", domainId);
    }

    /**
     * Verify DNS configuration.
     */
    @Transactional
    public DomainConfigResponse verifyDns(UUID websiteId, UUID domainId, VerifyDnsRequest request, UUID organizationId) {
        log.info("Verifying DNS for domain {} in website {}", domainId, websiteId);

        verifyWebsiteOwnership(websiteId, organizationId);

        DomainConfig domain = domainConfigRepository.findByIdAndWebsite_Id(domainId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Domain", domainId));

        // Skip if already verified (unless forced)
        if (domain.isDnsVerified() && !Boolean.TRUE.equals(request.getForce())) {
            return domainMapper.toResponse(domain);
        }

        // Record the check
        domain.recordDnsCheck();

        // In production, this would actually check DNS records
        // For now, we'll simulate a successful verification
        boolean verified = simulateDnsCheck(domain);

        if (verified) {
            domain.verifyDns();
            domain = domainConfigRepository.save(domain);

            // Trigger SSL provisioning
            triggerSslProvisioning(domain.getId());

            log.info("DNS verified for domain {}", domain.getDomain());
        } else {
            domain = domainConfigRepository.save(domain);
            log.warn("DNS verification failed for domain {}", domain.getDomain());
        }

        return domainMapper.toResponse(domain);
    }

    /**
     * Set a domain as primary.
     */
    @Transactional
    public DomainConfigResponse setPrimaryDomain(UUID websiteId, UUID domainId, UUID organizationId) {
        log.info("Setting domain {} as primary for website {}", domainId, websiteId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        DomainConfig domain = domainConfigRepository.findByIdAndWebsite_Id(domainId, websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Domain", domainId));

        // Domain must be verified and have active SSL
        if (!domain.isDnsVerified()) {
            throw new BusinessException("DNS_NOT_VERIFIED", "DNS must be verified before setting as primary");
        }

        // Remove primary from other domains
        domainConfigRepository.findByWebsite_IdAndIsPrimaryTrue(websiteId)
                .ifPresent(existing -> {
                    existing.removePrimary();
                    domainConfigRepository.save(existing);
                });

        // Set this domain as primary
        domain.makePrimary();
        domain = domainConfigRepository.save(domain);

        // Update website's custom domain
        if (domain.isCustomDomain()) {
            website.setCustomDomain(domain.getDomain());
            websiteRepository.save(website);
        }

        // Log audit event
        auditService.logUpdate("DomainConfig", domain.getId(), null, domain);

        log.info("Domain {} set as primary", domain.getDomain());

        return domainMapper.toResponse(domain);
    }

    /**
     * Provision SSL certificate.
     */
    @Async("websiteGenerationExecutor")
    public void triggerSslProvisioning(UUID domainId) {
        try {
            Thread.sleep(500); // Small delay to ensure transaction commits

            DomainConfig domain = domainConfigRepository.findById(domainId).orElse(null);
            if (domain == null || !domain.isReadyForSsl()) {
                return;
            }

            log.info("Starting SSL provisioning for domain {}", domain.getDomain());

            domain.startSslProvisioning();
            domainConfigRepository.save(domain);

            // Simulate SSL provisioning
            Thread.sleep(2000);

            // In production, this would use Let's Encrypt or similar
            String certificateId = "cert_" + UUID.randomUUID().toString().substring(0, 8);
            Instant expiresAt = Instant.now().plusSeconds(90 * 24 * 60 * 60); // 90 days

            domain.completeSslProvisioning(certificateId, expiresAt);
            domainConfigRepository.save(domain);

            log.info("SSL provisioned for domain {}", domain.getDomain());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("SSL provisioning interrupted for domain {}", domainId);
            handleSslError(domainId);
        } catch (Exception e) {
            log.error("SSL provisioning failed for domain {}: {}", domainId, e.getMessage());
            handleSslError(domainId);
        }
    }

    /**
     * Handle SSL provisioning error.
     */
    private void handleSslError(UUID domainId) {
        try {
            DomainConfig domain = domainConfigRepository.findById(domainId).orElse(null);
            if (domain != null) {
                domain.failSslProvisioning();
                domainConfigRepository.save(domain);
            }
        } catch (Exception e) {
            log.error("Failed to record SSL failure: {}", e.getMessage());
        }
    }

    /**
     * Check if domain is available.
     */
    @Transactional(readOnly = true)
    public DomainAvailabilityResponse checkDomainAvailability(String domain) {
        String normalizedDomain = normalizeDomain(domain);
        boolean available = !domainConfigRepository.existsByDomain(normalizedDomain);

        return DomainAvailabilityResponse.builder()
                .domain(normalizedDomain)
                .available(available)
                .message(available ? "Domain is available" : "Domain is already registered")
                .build();
    }

    // ========== Private Helper Methods ==========

    private Website findWebsiteByIdAndOrg(UUID websiteId, UUID organizationId) {
        return websiteRepository.findByIdAndOrganization_Id(websiteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", websiteId));
    }

    private void verifyWebsiteOwnership(UUID websiteId, UUID organizationId) {
        if (!websiteRepository.existsByIdAndOrganization_Id(websiteId, organizationId)) {
            throw new ResourceNotFoundException("Website", websiteId);
        }
    }

    private void validateTierLimits(Website website) {
        SubscriptionTier tier = website.getOrganization().getSubscriptionTier();
        int limit = TIER_DOMAIN_LIMITS.getOrDefault(tier, 0);

        // Unlimited
        if (limit < 0) {
            return;
        }

        // No custom domains allowed
        if (limit == 0) {
            throw new BusinessException("CUSTOM_DOMAIN_NOT_ALLOWED",
                    "Custom domains are not available on the " + tier.name() + " plan. Please upgrade.");
        }

        // Check current count
        long currentCount = domainConfigRepository
                .countByWebsite_IdAndDomainType(website.getId(), DomainType.CUSTOM);

        if (currentCount >= limit) {
            throw new BusinessException("DOMAIN_LIMIT_REACHED",
                    "Your " + tier.name() + " plan allows a maximum of " + limit + " custom domain(s). " +
                    "Please upgrade to add more domains.");
        }
    }

    private String normalizeDomain(String domain) {
        if (domain == null) return null;

        // Remove protocol if present
        String normalized = domain.toLowerCase().trim();
        normalized = normalized.replaceFirst("^https?://", "");

        // Remove trailing slash
        normalized = normalized.replaceFirst("/$", "");

        // Remove www prefix for consistency (optional based on requirements)
        // normalized = normalized.replaceFirst("^www\\.", "");

        return normalized;
    }

    private boolean simulateDnsCheck(DomainConfig domain) {
        // In production, this would:
        // 1. Query DNS for the required CNAME record
        // 2. Query DNS for the verification TXT record
        // 3. Return true only if both are correctly configured

        // For now, always return true after 3 checks
        return domain.getDnsCheckCount() != null && domain.getDnsCheckCount() >= 1;
    }

    /**
     * Domain availability response.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DomainAvailabilityResponse {
        private String domain;
        private boolean available;
        private String message;
    }
}
