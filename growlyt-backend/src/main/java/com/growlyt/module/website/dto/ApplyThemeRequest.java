package com.growlyt.module.website.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for applying a theme to a website.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyThemeRequest {

    @NotNull(message = "Theme ID is required")
    private UUID themeId;

    /**
     * If true, keep existing customizations; if false, reset to theme defaults.
     */
    @Builder.Default
    private Boolean keepCustomizations = false;

    /**
     * Custom colors to apply immediately.
     */
    private Map<String, String> brandColors;

    /**
     * Custom typography to apply immediately.
     */
    private Map<String, Object> typography;
}
