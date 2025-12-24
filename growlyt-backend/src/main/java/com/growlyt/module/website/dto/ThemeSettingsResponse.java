package com.growlyt.module.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for website theme settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThemeSettingsResponse {

    private UUID websiteId;
    private UUID themeId;
    private String themeName;

    // Colors
    private Map<String, String> brandColors;

    // Typography
    private Map<String, Object> typography;

    // Layout settings
    private Map<String, Object> themeSettings;

    // Custom CSS
    private String customCss;

    // Preview
    private String previewUrl;
}
