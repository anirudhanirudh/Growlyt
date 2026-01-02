package com.growlyt.module.differentiation.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * White label configuration for agency partners.
 */
@Entity
@Table(name = "agency_white_label_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgencyWhiteLabelConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_partner_id")
    private AgencyPartner agencyPartner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    // Branding
    @Column(name = "brand_name", nullable = false)
    private String brandName;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "logo_dark_url", length = 500)
    private String logoDarkUrl;

    @Column(name = "favicon_url", length = 500)
    private String faviconUrl;

    // Colors
    @Column(name = "primary_color", length = 7)
    @Builder.Default
    private String primaryColor = "#3B82F6";

    @Column(name = "secondary_color", length = 7)
    @Builder.Default
    private String secondaryColor = "#10B981";

    @Column(name = "accent_color", length = 7)
    @Builder.Default
    private String accentColor = "#F59E0B";

    // Domain
    @Column(name = "custom_domain")
    private String customDomain;

    @Column(name = "domain_verified")
    @Builder.Default
    private Boolean domainVerified = false;

    @Column(name = "ssl_provisioned")
    @Builder.Default
    private Boolean sslProvisioned = false;

    // Email
    @Column(name = "email_from_name")
    private String emailFromName;

    @Column(name = "email_from_address")
    private String emailFromAddress;

    @Column(name = "email_reply_to")
    private String emailReplyTo;

    // Legal
    @Column(name = "terms_url", length = 500)
    private String termsUrl;

    @Column(name = "privacy_url", length = 500)
    private String privacyUrl;

    @Column(name = "support_email")
    private String supportEmail;

    // Features
    @Column(name = "hide_powered_by")
    @Builder.Default
    private Boolean hidePoweredBy = false;

    @Column(name = "custom_login_page")
    @Builder.Default
    private Boolean customLoginPage = false;

    @Column(name = "custom_onboarding")
    @Builder.Default
    private Boolean customOnboarding = false;

    // Custom CSS/JS
    @Column(name = "custom_css", columnDefinition = "TEXT")
    private String customCss;

    @Column(name = "custom_js", columnDefinition = "TEXT")
    private String customJs;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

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
}
