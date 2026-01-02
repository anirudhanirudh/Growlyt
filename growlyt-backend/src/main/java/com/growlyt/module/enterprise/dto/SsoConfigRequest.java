package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "SSO configuration request")
public class SsoConfigRequest {

    @NotBlank(message = "Provider is required")
    @Schema(description = "SSO provider type", example = "saml")
    private String provider;

    @Schema(description = "Enable SSO")
    private Boolean isEnabled;

    @Schema(description = "Enforce SSO (disable password login)")
    private Boolean isEnforced;

    @Schema(description = "SAML metadata URL")
    private String metadataUrl;

    @Schema(description = "Entity ID")
    private String entityId;

    @Schema(description = "SSO URL")
    private String ssoUrl;

    @Schema(description = "SLO URL")
    private String sloUrl;

    @Schema(description = "IdP certificate")
    private String certificate;

    @Schema(description = "Auto-provision new users")
    private Boolean autoProvisionUsers;

    @Schema(description = "Default role ID for new users")
    private UUID defaultRoleId;

    @Schema(description = "Allowed email domains")
    private List<String> allowedDomains;

    @Schema(description = "SAML attribute mapping")
    private Map<String, String> attributeMapping;
}
