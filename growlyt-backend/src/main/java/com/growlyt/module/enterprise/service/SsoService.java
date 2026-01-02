package com.growlyt.module.enterprise.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.enterprise.dto.*;
import com.growlyt.module.enterprise.entity.SsoConfiguration;
import com.growlyt.module.enterprise.repository.SsoConfigurationRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.organization.repository.RoleRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for SSO/SAML configuration and authentication.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SsoService {

    private final SsoConfigurationRepository ssoConfigRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final EnterpriseAuditService auditService;

    @Value("${app.base-url:http://localhost:3000}")
    private String baseUrl;

    /**
     * Get SSO configuration for organization.
     */
    @Transactional(readOnly = true)
    public SsoConfigResponse getSsoConfiguration(UUID organizationId, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "settings.view");

        return ssoConfigRepository.findByOrganization_Id(organizationId)
                .map(this::mapToSsoConfigResponse)
                .orElseGet(() -> createDefaultSsoResponse(org));
    }

    /**
     * Update SSO configuration.
     */
    @Transactional
    public SsoConfigResponse updateSsoConfiguration(UUID organizationId, SsoConfigRequest request, UUID userId) {
        Organization org = getOrganizationWithPermission(organizationId, userId, "settings.edit");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        SsoConfiguration config = ssoConfigRepository.findByOrganization_Id(organizationId)
                .orElseGet(() -> SsoConfiguration.builder()
                        .organization(org)
                        .provider(request.getProvider())
                        .build());

        // Update fields
        if (request.getProvider() != null) {
            config.setProvider(request.getProvider());
        }
        if (request.getIsEnabled() != null) {
            config.setIsEnabled(request.getIsEnabled());
        }
        if (request.getIsEnforced() != null) {
            config.setIsEnforced(request.getIsEnforced());
        }
        if (request.getMetadataUrl() != null) {
            config.setMetadataUrl(request.getMetadataUrl());
        }
        if (request.getEntityId() != null) {
            config.setEntityId(request.getEntityId());
        }
        if (request.getSsoUrl() != null) {
            config.setSsoUrl(request.getSsoUrl());
        }
        if (request.getSloUrl() != null) {
            config.setSloUrl(request.getSloUrl());
        }
        if (request.getCertificate() != null) {
            config.setCertificate(request.getCertificate());
        }
        if (request.getAutoProvisionUsers() != null) {
            config.setAutoProvisionUsers(request.getAutoProvisionUsers());
        }
        if (request.getDefaultRoleId() != null) {
            Role defaultRole = roleRepository.findById(request.getDefaultRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", request.getDefaultRoleId()));
            config.setDefaultRole(defaultRole);
        }
        if (request.getAllowedDomains() != null) {
            config.setAllowedDomains(request.getAllowedDomains());
        }
        if (request.getAttributeMapping() != null) {
            config.setAttributeMapping(request.getAttributeMapping());
        }

        config = ssoConfigRepository.save(config);

        auditService.logAction(org, user, "sso.update", "SsoConfiguration", config.getId(),
                config.getProvider(), Map.of("enabled", config.getIsEnabled(), "enforced", config.getIsEnforced()));

        log.info("SSO configuration updated for organization {}", organizationId);

        return mapToSsoConfigResponse(config);
    }

    /**
     * Test SSO configuration.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> testSsoConfiguration(UUID organizationId, UUID userId) {
        getOrganizationWithPermission(organizationId, userId, "settings.edit");

        SsoConfiguration config = ssoConfigRepository.findByOrganization_Id(organizationId)
                .orElseThrow(() -> new BusinessException("SSO_NOT_CONFIGURED", "SSO is not configured"));

        // Validate configuration
        List<String> errors = validateSsoConfiguration(config);
        if (!errors.isEmpty()) {
            return Map.of(
                    "success", false,
                    "errors", errors,
                    "message", "SSO configuration is incomplete"
            );
        }

        // Generate test URL
        String testUrl = generateSsoTestUrl(config);

        return Map.of(
                "success", true,
                "testUrl", testUrl,
                "message", "Configuration looks valid. Click the test URL to verify SSO login."
        );
    }

    /**
     * Get SP metadata for SAML.
     */
    @Transactional(readOnly = true)
    public String getSamlMetadata(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        String acsUrl = baseUrl + "/api/v1/auth/sso/saml/acs";
        String entityId = baseUrl + "/sp/" + org.getSlug();

        // Generate SAML SP metadata XML
        return String.format("""
                <?xml version="1.0" encoding="UTF-8"?>
                <md:EntityDescriptor xmlns:md="urn:oasis:names:tc:SAML:2.0:metadata"
                                     entityID="%s">
                    <md:SPSSODescriptor AuthnRequestsSigned="false"
                                        WantAssertionsSigned="true"
                                        protocolSupportEnumeration="urn:oasis:names:tc:SAML:2.0:protocol">
                        <md:NameIDFormat>urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress</md:NameIDFormat>
                        <md:AssertionConsumerService Binding="urn:oasis:names:tc:SAML:2.0:bindings:HTTP-POST"
                                                     Location="%s"
                                                     index="0"
                                                     isDefault="true"/>
                    </md:SPSSODescriptor>
                </md:EntityDescriptor>
                """, entityId, acsUrl);
    }

    // Helper methods

    private Organization getOrganizationWithPermission(UUID organizationId, UUID userId, String permission) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", organizationId));

        OrganizationMember member = memberRepository.findByOrganization_IdAndUser_Id(organizationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this organization"));

        if (!member.hasPermission(permission) && !member.hasPermission("*")) {
            throw new ForbiddenException("You do not have permission to perform this action");
        }

        return org;
    }

    private List<String> validateSsoConfiguration(SsoConfiguration config) {
        List<String> errors = new java.util.ArrayList<>();

        if (config.isSaml()) {
            if (config.getSsoUrl() == null && config.getMetadataUrl() == null) {
                errors.add("SSO URL or Metadata URL is required for SAML");
            }
            if (config.getCertificate() == null && config.getMetadataUrl() == null) {
                errors.add("Certificate is required when not using Metadata URL");
            }
        } else if (config.isOidc()) {
            // OIDC validation
        }

        return errors;
    }

    private String generateSsoTestUrl(SsoConfiguration config) {
        // Generate SSO initiation URL for testing
        return baseUrl + "/api/v1/auth/sso/initiate/" + config.getOrganization().getSlug() + "?test=true";
    }

    private SsoConfigResponse mapToSsoConfigResponse(SsoConfiguration config) {
        String acsUrl = baseUrl + "/api/v1/auth/sso/saml/acs";
        String entityId = baseUrl + "/sp/" + config.getOrganization().getSlug();
        String metadataUrl = baseUrl + "/api/v1/auth/sso/saml/metadata/" + config.getOrganization().getId();

        String status = "not_configured";
        if (config.getIsEnabled()) {
            status = config.getIsEnforced() ? "enforced" : "enabled";
        }

        return SsoConfigResponse.builder()
                .id(config.getId())
                .provider(config.getProvider())
                .isEnabled(config.getIsEnabled())
                .isEnforced(config.getIsEnforced())
                .status(status)
                .metadataUrl(config.getMetadataUrl())
                .entityId(config.getEntityId())
                .ssoUrl(config.getSsoUrl())
                .sloUrl(config.getSloUrl())
                .hasCertificate(config.getCertificate() != null)
                .spMetadataUrl(metadataUrl)
                .spEntityId(entityId)
                .acsUrl(acsUrl)
                .autoProvisionUsers(config.getAutoProvisionUsers())
                .defaultRoleId(config.getDefaultRole() != null ? config.getDefaultRole().getId() : null)
                .defaultRoleName(config.getDefaultRole() != null ? config.getDefaultRole().getName() : null)
                .allowedDomains(config.getAllowedDomains())
                .attributeMapping(config.getAttributeMapping())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    private SsoConfigResponse createDefaultSsoResponse(Organization org) {
        String acsUrl = baseUrl + "/api/v1/auth/sso/saml/acs";
        String entityId = baseUrl + "/sp/" + org.getSlug();
        String metadataUrl = baseUrl + "/api/v1/auth/sso/saml/metadata/" + org.getId();

        return SsoConfigResponse.builder()
                .provider("saml")
                .isEnabled(false)
                .isEnforced(false)
                .status("not_configured")
                .spMetadataUrl(metadataUrl)
                .spEntityId(entityId)
                .acsUrl(acsUrl)
                .autoProvisionUsers(true)
                .allowedDomains(List.of())
                .message("SSO is not configured for this organization")
                .build();
    }
}
