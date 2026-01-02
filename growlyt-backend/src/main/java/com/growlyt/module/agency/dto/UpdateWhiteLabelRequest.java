package com.growlyt.module.agency.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating white-label settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWhiteLabelRequest {

    @Size(min = 2, max = 255, message = "Brand name must be between 2 and 255 characters")
    private String brandName;

    @Size(max = 500, message = "Logo URL must be at most 500 characters")
    private String logoUrl;

    @Size(max = 500, message = "Dark logo URL must be at most 500 characters")
    private String logoDarkUrl;

    @Size(max = 500, message = "Favicon URL must be at most 500 characters")
    private String faviconUrl;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Primary color must be a valid hex color")
    private String primaryColor;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Secondary color must be a valid hex color")
    private String secondaryColor;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Accent color must be a valid hex color")
    private String accentColor;

    @Size(max = 100, message = "Font family must be at most 100 characters")
    private String fontFamily;

    @Size(max = 10000, message = "Custom CSS must be at most 10000 characters")
    private String customCss;

    @Size(max = 255, message = "Custom domain must be at most 255 characters")
    @Pattern(regexp = "^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*$",
             message = "Custom domain must be a valid domain name")
    private String customDomain;

    @Size(max = 100, message = "Email from name must be at most 100 characters")
    private String emailFromName;

    @Size(max = 255, message = "Email from domain must be at most 255 characters")
    @Pattern(regexp = "^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*$",
             message = "Email from domain must be a valid domain name")
    private String emailFromDomain;

    @Email(message = "Reply-to must be a valid email address")
    @Size(max = 255, message = "Reply-to must be at most 255 characters")
    private String emailReplyTo;

    @Email(message = "Support email must be a valid email address")
    @Size(max = 255, message = "Support email must be at most 255 characters")
    private String supportEmail;

    @Size(max = 500, message = "Support URL must be at most 500 characters")
    private String supportUrl;

    @Size(max = 500, message = "Privacy policy URL must be at most 500 characters")
    private String privacyPolicyUrl;

    @Size(max = 500, message = "Terms URL must be at most 500 characters")
    private String termsUrl;

    private Boolean hidePoweredBy;
}
