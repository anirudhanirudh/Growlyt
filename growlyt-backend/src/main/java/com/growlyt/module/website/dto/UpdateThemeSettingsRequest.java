package com.growlyt.module.website.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for updating theme settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateThemeSettingsRequest {

    /**
     * Brand colors (primary, secondary, accent, etc.).
     */
    private Map<String, String> brandColors;

    /**
     * Typography settings (headings, body, etc.).
     */
    private Map<String, Object> typography;

    /**
     * Theme-specific settings.
     */
    private Map<String, Object> themeSettings;

    /**
     * Custom CSS (max 50KB).
     */
    @Size(max = 51200, message = "Custom CSS must be at most 50KB")
    private String customCss;
}
