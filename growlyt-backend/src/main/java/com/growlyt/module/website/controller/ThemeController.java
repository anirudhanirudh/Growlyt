package com.growlyt.module.website.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.module.auth.security.UserPrincipal;
import com.growlyt.module.website.dto.*;
import com.growlyt.module.website.service.ThemeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for theme management and customization.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Themes", description = "Theme selection and customization APIs")
public class ThemeController {

    private final ThemeService themeService;

    // ========== Theme Catalog ==========

    /**
     * List all available themes.
     */
    @GetMapping("/api/v1/themes")
    @Operation(summary = "List themes", description = "Get all available themes")
    public ResponseEntity<ApiResponse<List<ThemeResponse>>> listThemes() {
        List<ThemeResponse> themes = themeService.listThemes();
        return ResponseEntity.ok(ApiResponse.success(themes));
    }

    /**
     * Get theme by ID.
     */
    @GetMapping("/api/v1/themes/{themeId}")
    @Operation(summary = "Get theme", description = "Get theme details by ID")
    public ResponseEntity<ApiResponse<ThemeResponse>> getTheme(@PathVariable UUID themeId) {
        ThemeResponse theme = themeService.getTheme(themeId);
        return ResponseEntity.ok(ApiResponse.success(theme));
    }

    /**
     * Get theme by slug.
     */
    @GetMapping("/api/v1/themes/slug/{slug}")
    @Operation(summary = "Get theme by slug", description = "Get theme details by slug")
    public ResponseEntity<ApiResponse<ThemeResponse>> getThemeBySlug(@PathVariable String slug) {
        ThemeResponse theme = themeService.getThemeBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(theme));
    }

    // ========== Website Theme Settings ==========

    /**
     * Apply a theme to a website.
     */
    @PutMapping("/api/v1/websites/{websiteId}/theme")
    @Operation(summary = "Apply theme", description = "Apply a theme to the website")
    public ResponseEntity<ApiResponse<ThemeSettingsResponse>> applyTheme(
            @PathVariable UUID websiteId,
            @Valid @RequestBody ApplyThemeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        ThemeSettingsResponse settings = themeService.applyTheme(
                websiteId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(settings, "Theme applied successfully"));
    }

    /**
     * Get current theme settings.
     */
    @GetMapping("/api/v1/websites/{websiteId}/theme/settings")
    @Operation(summary = "Get theme settings", description = "Get current theme customizations")
    public ResponseEntity<ApiResponse<ThemeSettingsResponse>> getThemeSettings(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        ThemeSettingsResponse settings = themeService.getThemeSettings(
                websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(settings));
    }

    /**
     * Update theme settings.
     */
    @PutMapping("/api/v1/websites/{websiteId}/theme/settings")
    @Operation(summary = "Update theme settings", description = "Update theme customizations")
    public ResponseEntity<ApiResponse<ThemeSettingsResponse>> updateThemeSettings(
            @PathVariable UUID websiteId,
            @Valid @RequestBody UpdateThemeSettingsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        ThemeSettingsResponse settings = themeService.updateThemeSettings(
                websiteId, request, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(settings, "Theme settings updated"));
    }

    /**
     * Reset theme settings to defaults.
     */
    @PostMapping("/api/v1/websites/{websiteId}/theme/reset")
    @Operation(summary = "Reset theme", description = "Reset theme settings to defaults")
    public ResponseEntity<ApiResponse<ThemeSettingsResponse>> resetThemeSettings(
            @PathVariable UUID websiteId,
            @AuthenticationPrincipal UserPrincipal principal) {

        ThemeSettingsResponse settings = themeService.resetThemeSettings(
                websiteId, principal.getOrganizationId());
        return ResponseEntity.ok(ApiResponse.success(settings, "Theme settings reset to defaults"));
    }
}
