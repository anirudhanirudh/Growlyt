package com.growlyt.module.website.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.*;
import com.growlyt.module.website.mapper.WebsiteMapper;
import com.growlyt.module.website.repository.WebsiteRepository;
import com.growlyt.module.website.repository.WebsiteThemeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for website management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebsiteService {

    private final WebsiteRepository websiteRepository;
    private final WebsiteThemeRepository themeRepository;
    private final OrganizationRepository organizationRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final WebsiteMapper websiteMapper;
    private final AuditService auditService;

    // Tier limits for websites
    private static final Map<SubscriptionTier, Integer> TIER_WEBSITE_LIMITS = Map.of(
            SubscriptionTier.STARTER, 2,
            SubscriptionTier.GROWTH, 2,
            SubscriptionTier.SCALE, 10,
            SubscriptionTier.ENTERPRISE, -1, // Unlimited
            SubscriptionTier.AGENCY, -1 // Unlimited
    );

    /**
     * List all websites for an organization.
     */
    @Transactional(readOnly = true)
    public Page<WebsiteListResponse> listWebsites(UUID organizationId, Pageable pageable) {
        Page<Website> websites = websiteRepository.findByOrganization_Id(organizationId, pageable);
        return websites.map(websiteMapper::toListResponse);
    }

    /**
     * Get all websites for an organization (no pagination).
     */
    @Transactional(readOnly = true)
    public List<WebsiteListResponse> getAllWebsites(UUID organizationId) {
        List<Website> websites = websiteRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId);
        return websiteMapper.toListResponses(websites);
    }

    /**
     * Get website by ID.
     */
    @Transactional(readOnly = true)
    public WebsiteResponse getWebsite(UUID websiteId, UUID organizationId) {
        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);
        return websiteMapper.toResponse(website);
    }

    /**
     * Create a new website.
     */
    @Transactional
    public WebsiteResponse createWebsite(CreateWebsiteRequest request, UUID organizationId) {
        log.info("Creating website: {} for organization: {}", request.getName(), organizationId);

        // Get organization
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        // Check tier limits
        validateTierLimits(organization, request.getType());

        // Check subdomain availability
        if (websiteRepository.existsBySubdomain(request.getSubdomain())) {
            throw new ConflictException("Subdomain", "subdomain", request.getSubdomain());
        }

        // Get business profile if provided
        BusinessProfile businessProfile = null;
        if (request.getBusinessProfileId() != null) {
            businessProfile = businessProfileRepository.findByIdAndOrganizationId(
                    request.getBusinessProfileId(), organizationId)
                    .orElseThrow(() -> new ResourceNotFoundException("BusinessProfile", request.getBusinessProfileId()));
        }

        // Get theme if provided
        WebsiteTheme theme = null;
        if (request.getThemeId() != null) {
            theme = themeRepository.findById(request.getThemeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Theme", request.getThemeId()));
        } else {
            // Get default theme based on website type
            String defaultThemeSlug = request.getType() == WebsiteType.COMPANY
                    ? "modern-business"
                    : "minimal-blog";
            theme = themeRepository.findBySlug(defaultThemeSlug).orElse(null);
        }

        // Build website
        Website website = Website.builder()
                .organization(organization)
                .businessProfile(businessProfile)
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .subdomain(request.getSubdomain().toLowerCase())
                .theme(theme)
                .status(WebsiteStatus.DRAFT)
                .generationStatus(GenerationStatus.PENDING)
                .build();

        // Apply theme defaults if theme exists
        if (theme != null) {
            website.setBrandColors(new HashMap<>(theme.getDefaultColors()));
            website.setTypography(new HashMap<>(theme.getDefaultTypography()));
            website.setThemeSettings(new HashMap<>(theme.getDefaultSettings()));
        }

        // Set default SEO from business profile
        if (businessProfile != null) {
            website.setSiteTitle(businessProfile.getBusinessName());
            website.setSiteDescription(businessProfile.getBusinessDescription());
        }

        // Generate URLs
        website.setPreviewUrl("https://" + request.getSubdomain() + ".growlyt.site");

        // Save website
        website = websiteRepository.save(website);

        // Log audit event
        auditService.logCreate("Website", website.getId(), website);

        log.info("Website created successfully: {}", website.getId());

        // If generateContent is true, trigger generation (handled separately)
        // This would normally trigger an async job, but for now we just return the website
        if (request.isGenerateContent() && businessProfile != null) {
            // Generation will be handled by WebsiteGenerationService in BE-062
            website.setGenerationStatus(GenerationStatus.PENDING);
            website = websiteRepository.save(website);
        }

        return websiteMapper.toResponse(website);
    }

    /**
     * Update a website.
     */
    @Transactional
    public WebsiteResponse updateWebsite(UUID websiteId, UpdateWebsiteRequest request, UUID organizationId) {
        log.info("Updating website: {} for organization: {}", websiteId, organizationId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        // Update basic fields
        if (request.getName() != null) {
            website.setName(request.getName());
        }
        if (request.getDescription() != null) {
            website.setDescription(request.getDescription());
        }

        // Update theme
        if (request.getThemeId() != null) {
            WebsiteTheme theme = themeRepository.findById(request.getThemeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Theme", request.getThemeId()));
            website.setTheme(theme);
        }

        // Update settings
        if (request.getThemeSettings() != null) {
            website.setThemeSettings(request.getThemeSettings());
        }
        if (request.getBrandColors() != null) {
            website.setBrandColors(request.getBrandColors());
        }
        if (request.getTypography() != null) {
            website.setTypography(request.getTypography());
        }
        if (request.getCustomCss() != null) {
            website.setCustomCss(request.getCustomCss());
        }

        // Update SEO
        if (request.getSeo() != null) {
            UpdateWebsiteRequest.SeoSettings seo = request.getSeo();
            if (seo.getSiteTitle() != null) {
                website.setSiteTitle(seo.getSiteTitle());
            }
            if (seo.getSiteDescription() != null) {
                website.setSiteDescription(seo.getSiteDescription());
            }
            if (seo.getFaviconUrl() != null) {
                website.setFaviconUrl(seo.getFaviconUrl());
            }
            if (seo.getOgImageUrl() != null) {
                website.setOgImageUrl(seo.getOgImageUrl());
            }
            if (seo.getRobotsTxt() != null) {
                website.setRobotsTxt(seo.getRobotsTxt());
            }
        }

        // Update analytics
        if (request.getAnalytics() != null) {
            UpdateWebsiteRequest.AnalyticsSettings analytics = request.getAnalytics();
            if (analytics.getGoogleAnalyticsId() != null) {
                website.setGoogleAnalyticsId(analytics.getGoogleAnalyticsId());
            }
            if (analytics.getGoogleTagManagerId() != null) {
                website.setGoogleTagManagerId(analytics.getGoogleTagManagerId());
            }
            if (analytics.getFacebookPixelId() != null) {
                website.setFacebookPixelId(analytics.getFacebookPixelId());
            }
            if (analytics.getCustomHeadScripts() != null) {
                website.setCustomHeadScripts(analytics.getCustomHeadScripts());
            }
            if (analytics.getCustomBodyScripts() != null) {
                website.setCustomBodyScripts(analytics.getCustomBodyScripts());
            }
        }

        website = websiteRepository.save(website);

        // Log audit event
        auditService.logUpdate("Website", website.getId(), null, website);

        log.info("Website updated successfully: {}", website.getId());

        return websiteMapper.toResponse(website);
    }

    /**
     * Delete a website.
     */
    @Transactional
    public void deleteWebsite(UUID websiteId, UUID organizationId) {
        log.info("Deleting website: {} for organization: {}", websiteId, organizationId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        // Check if published - require confirmation (handled by controller)
        if (website.isPublished()) {
            log.warn("Deleting published website: {}", websiteId);
        }

        // Archive instead of hard delete for safety
        website.setStatus(WebsiteStatus.ARCHIVED);
        websiteRepository.save(website);

        // Log audit event
        auditService.logDelete("Website", website.getId(), website);

        log.info("Website archived successfully: {}", website.getId());
    }

    /**
     * Hard delete a website (for admin use).
     */
    @Transactional
    public void hardDeleteWebsite(UUID websiteId, UUID organizationId) {
        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);
        websiteRepository.delete(website);
        log.info("Website hard deleted: {}", websiteId);
    }

    /**
     * Check subdomain availability.
     */
    @Transactional(readOnly = true)
    public boolean isSubdomainAvailable(String subdomain) {
        return !websiteRepository.existsBySubdomain(subdomain.toLowerCase());
    }

    /**
     * Get website count for organization.
     */
    @Transactional(readOnly = true)
    public long getWebsiteCount(UUID organizationId) {
        return websiteRepository.countByOrganization_Id(organizationId);
    }

    /**
     * Get website count by type for organization.
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getWebsiteCountByType(UUID organizationId) {
        long total = websiteRepository.countByOrganization_Id(organizationId);
        long company = websiteRepository.countByOrganization_IdAndType(organizationId, WebsiteType.COMPANY);
        long blog = websiteRepository.countByOrganization_IdAndType(organizationId, WebsiteType.BLOG);

        return Map.of(
            "total", total,
            "company", company,
            "blog", blog
        );
    }

    /**
     * Get website by subdomain.
     */
    @Transactional(readOnly = true)
    public Optional<WebsiteResponse> getWebsiteBySubdomain(String subdomain) {
        return websiteRepository.findBySubdomain(subdomain.toLowerCase())
                .map(websiteMapper::toResponse);
    }

    // ========== Private Helper Methods ==========

    private Website findWebsiteByIdAndOrg(UUID websiteId, UUID organizationId) {
        return websiteRepository.findByIdAndOrganization_Id(websiteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", websiteId));
    }

    private void validateTierLimits(Organization organization, WebsiteType type) {
        SubscriptionTier tier = organization.getSubscriptionTier();
        int limit = TIER_WEBSITE_LIMITS.getOrDefault(tier, 2);

        // Unlimited
        if (limit < 0) {
            return;
        }

        long currentCount = websiteRepository.countByOrganization_Id(organization.getId());
        if (currentCount >= limit) {
            throw new BusinessException("WEBSITE_LIMIT_REACHED",
                    "Your " + tier.name() + " plan allows a maximum of " + limit + " websites. " +
                    "Please upgrade to create more websites.");
        }

        // For Starter/Growth, only 1 of each type allowed
        if (tier == SubscriptionTier.STARTER || tier == SubscriptionTier.GROWTH) {
            boolean typeExists = websiteRepository.existsByOrganization_IdAndType(organization.getId(), type);
            if (typeExists) {
                throw new BusinessException("WEBSITE_TYPE_EXISTS",
                        "Your " + tier.name() + " plan allows only one " + type.name() + " website. " +
                        "Please upgrade to create additional websites of this type.");
            }
        }
    }
}
