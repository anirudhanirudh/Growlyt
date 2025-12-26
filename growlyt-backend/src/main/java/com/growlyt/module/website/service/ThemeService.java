package com.growlyt.module.website.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsiteTheme;
import com.growlyt.module.website.mapper.ThemeMapper;
import com.growlyt.module.website.repository.WebsiteRepository;
import com.growlyt.module.website.repository.WebsiteThemeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service for theme management and customization.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThemeService {

    private final WebsiteThemeRepository themeRepository;
    private final WebsiteRepository websiteRepository;
    private final ThemeMapper themeMapper;
    private final AuditService auditService;

    /**
     * List all available themes.
     */
    @Transactional(readOnly = true)
    public List<ThemeResponse> listThemes() {
        List<WebsiteTheme> themes = themeRepository.findByIsActiveTrueOrderByNameAsc();
        return themeMapper.toResponses(themes);
    }

    /**
     * List non-premium themes.
     */
    @Transactional(readOnly = true)
    public List<ThemeResponse> listNonPremiumThemes() {
        List<WebsiteTheme> themes = themeRepository.findByIsActiveTrueAndIsPremiumFalseOrderByNameAsc();
        return themeMapper.toResponses(themes);
    }

    /**
     * Get theme by ID.
     */
    @Transactional(readOnly = true)
    public ThemeResponse getTheme(UUID themeId) {
        WebsiteTheme theme = themeRepository.findById(themeId)
                .orElseThrow(() -> new ResourceNotFoundException("Theme", themeId));
        return themeMapper.toResponse(theme);
    }

    /**
     * Get theme by slug.
     */
    @Transactional(readOnly = true)
    public ThemeResponse getThemeBySlug(String slug) {
        WebsiteTheme theme = themeRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Theme", "slug", slug));
        return themeMapper.toResponse(theme);
    }

    /**
     * Apply theme to a website.
     */
    @Transactional
    public ThemeSettingsResponse applyTheme(UUID websiteId, ApplyThemeRequest request, UUID organizationId) {
        log.info("Applying theme {} to website {}", request.getThemeId(), websiteId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);
        WebsiteTheme theme = themeRepository.findById(request.getThemeId())
                .orElseThrow(() -> new ResourceNotFoundException("Theme", request.getThemeId()));

        website.setTheme(theme);

        // Apply defaults unless keeping customizations
        if (!Boolean.TRUE.equals(request.getKeepCustomizations())) {
            website.setBrandColors(new HashMap<>(theme.getDefaultColors()));
            website.setTypography(new HashMap<>(theme.getDefaultTypography()));
            website.setThemeSettings(new HashMap<>(theme.getDefaultSettings()));
        }

        // Apply any provided customizations
        if (request.getBrandColors() != null) {
            Map<String, String> colors = website.getBrandColors();
            if (colors == null) colors = new HashMap<>();
            colors.putAll(request.getBrandColors());
            website.setBrandColors(colors);
        }

        if (request.getTypography() != null) {
            Map<String, Object> typography = website.getTypography();
            if (typography == null) typography = new HashMap<>();
            typography.putAll(request.getTypography());
            website.setTypography(typography);
        }

        website = websiteRepository.save(website);

        // Log audit event
        auditService.logUpdate("Website", website.getId(), null,
                Map.of("themeApplied", theme.getName()));

        log.info("Theme {} applied to website {}", theme.getName(), websiteId);

        return buildThemeSettingsResponse(website);
    }

    /**
     * Get current theme settings for a website.
     */
    @Transactional(readOnly = true)
    public ThemeSettingsResponse getThemeSettings(UUID websiteId, UUID organizationId) {
        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);
        return buildThemeSettingsResponse(website);
    }

    /**
     * Update theme settings for a website.
     */
    @Transactional
    public ThemeSettingsResponse updateThemeSettings(UUID websiteId, UpdateThemeSettingsRequest request, UUID organizationId) {
        log.info("Updating theme settings for website {}", websiteId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);

        // Update colors
        if (request.getBrandColors() != null) {
            Map<String, String> colors = website.getBrandColors();
            if (colors == null) colors = new HashMap<>();
            colors.putAll(request.getBrandColors());
            website.setBrandColors(colors);
        }

        // Update typography
        if (request.getTypography() != null) {
            Map<String, Object> typography = website.getTypography();
            if (typography == null) typography = new HashMap<>();
            typography.putAll(request.getTypography());
            website.setTypography(typography);
        }

        // Update theme settings
        if (request.getThemeSettings() != null) {
            Map<String, Object> settings = website.getThemeSettings();
            if (settings == null) settings = new HashMap<>();
            settings.putAll(request.getThemeSettings());
            website.setThemeSettings(settings);
        }

        // Update custom CSS
        if (request.getCustomCss() != null) {
            website.setCustomCss(request.getCustomCss());
        }

        website = websiteRepository.save(website);

        // Log audit event
        auditService.logUpdate("Website", website.getId(), null, website);

        log.info("Theme settings updated for website {}", websiteId);

        return buildThemeSettingsResponse(website);
    }

    /**
     * Reset theme settings to defaults.
     */
    @Transactional
    public ThemeSettingsResponse resetThemeSettings(UUID websiteId, UUID organizationId) {
        log.info("Resetting theme settings for website {}", websiteId);

        Website website = findWebsiteByIdAndOrg(websiteId, organizationId);
        WebsiteTheme theme = website.getTheme();

        if (theme != null) {
            website.setBrandColors(new HashMap<>(theme.getDefaultColors()));
            website.setTypography(new HashMap<>(theme.getDefaultTypography()));
            website.setThemeSettings(new HashMap<>(theme.getDefaultSettings()));
        }
        website.setCustomCss(null);

        website = websiteRepository.save(website);

        // Log audit event
        auditService.logUpdate("Website", website.getId(), null,
                Map.of("themeReset", true));

        log.info("Theme settings reset for website {}", websiteId);

        return buildThemeSettingsResponse(website);
    }

    // ========== Private Helper Methods ==========

    private Website findWebsiteByIdAndOrg(UUID websiteId, UUID organizationId) {
        return websiteRepository.findByIdAndOrganization_Id(websiteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", websiteId));
    }

    private ThemeSettingsResponse buildThemeSettingsResponse(Website website) {
        return ThemeSettingsResponse.builder()
                .websiteId(website.getId())
                .themeId(website.getTheme() != null ? website.getTheme().getId() : null)
                .themeName(website.getTheme() != null ? website.getTheme().getName() : null)
                .brandColors(website.getBrandColors())
                .typography(website.getTypography())
                .themeSettings(website.getThemeSettings())
                .customCss(website.getCustomCss())
                .previewUrl(website.getPreviewUrl())
                .build();
    }
}
