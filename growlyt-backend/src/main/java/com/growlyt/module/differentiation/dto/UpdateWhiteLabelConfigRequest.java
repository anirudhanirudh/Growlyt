package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

/**
 * Request DTO for updating white label configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWhiteLabelConfigRequest {

    // Branding
    private String brandName;

    @URL(message = "Logo URL must be a valid URL")
    private String logoUrl;

    @URL(message = "Dark logo URL must be a valid URL")
    private String logoDarkUrl;

    @URL(message = "Favicon URL must be a valid URL")
    private String faviconUrl;

    // Colors
    private String primaryColor;
    private String secondaryColor;
    private String accentColor;

    // Domain
    private String customDomain;

    // Email
    private String emailFromName;
    private String emailFromAddress;
    private String emailReplyTo;

    // Legal
    @URL(message = "Terms URL must be a valid URL")
    private String termsUrl;

    @URL(message = "Privacy URL must be a valid URL")
    private String privacyUrl;

    private String supportEmail;

    // Features
    private Boolean hidePoweredBy;
    private Boolean customLoginPage;
    private Boolean customOnboarding;

    // Custom CSS/JS
    private String customCss;
    private String customJs;
}
