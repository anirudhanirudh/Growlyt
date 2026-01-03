package com.growlyt.module.enterprise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "SSO configuration response")
public class SsoConfigResponse {

    private UUID id;
    private String provider;
    private boolean isEnabled;
    private boolean isEnforced;
    private String status;

    // IdP Configuration
    private String metadataUrl;
    private String entityId;
    private String ssoUrl;
    private String sloUrl;
    private boolean hasCertificate;

    // SP Metadata
    private String spMetadataUrl;
    private String spEntityId;
    private String acsUrl;

    // Settings
    private boolean autoProvisionUsers;
    private UUID defaultRoleId;
    private String defaultRoleName;
    private List<String> allowedDomains;
    private Map<String, String> attributeMapping;

    private Instant createdAt;
    private Instant updatedAt;
    private String message;
}
