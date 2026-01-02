package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.Role;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SSO/SAML configuration entity for enterprise authentication.
 */
@Entity
@Table(name = "sso_configurations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SsoConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false, unique = true)
    private Organization organization;

    @Column(nullable = false, length = 50)
    private String provider; // saml, oidc, google, azure, okta

    @Column(name = "is_enabled")
    @Builder.Default
    private Boolean isEnabled = false;

    @Column(name = "is_enforced")
    @Builder.Default
    private Boolean isEnforced = false;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> config = new HashMap<>();

    @Column(name = "metadata_url", length = 500)
    private String metadataUrl;

    @Column(name = "entity_id", length = 255)
    private String entityId;

    @Column(name = "sso_url", length = 500)
    private String ssoUrl;

    @Column(name = "slo_url", length = 500)
    private String sloUrl;

    @Column(columnDefinition = "text")
    private String certificate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_role_id")
    private Role defaultRole;

    @Column(name = "auto_provision_users")
    @Builder.Default
    private Boolean autoProvisionUsers = true;

    @Type(JsonType.class)
    @Column(name = "allowed_domains", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> allowedDomains = List.of();

    @Type(JsonType.class)
    @Column(name = "attribute_mapping", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> attributeMapping = new HashMap<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if SSO is configured and enabled.
     */
    public boolean isActive() {
        return isEnabled && (ssoUrl != null || metadataUrl != null);
    }

    /**
     * Check if email domain is allowed for SSO.
     */
    public boolean isDomainAllowed(String email) {
        if (allowedDomains == null || allowedDomains.isEmpty()) {
            return true;
        }
        String domain = email.substring(email.indexOf("@") + 1).toLowerCase();
        return allowedDomains.stream()
                .anyMatch(d -> d.equalsIgnoreCase(domain));
    }

    /**
     * Check if this is a SAML provider.
     */
    public boolean isSaml() {
        return "saml".equalsIgnoreCase(provider);
    }

    /**
     * Check if this is an OIDC provider.
     */
    public boolean isOidc() {
        return "oidc".equalsIgnoreCase(provider) ||
               "google".equalsIgnoreCase(provider) ||
               "azure".equalsIgnoreCase(provider);
    }
}
