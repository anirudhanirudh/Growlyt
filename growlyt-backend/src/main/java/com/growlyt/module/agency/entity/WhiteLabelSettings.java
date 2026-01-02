package com.growlyt.module.agency.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * WhiteLabelSettings entity for agency branding configuration.
 */
@Entity
@Table(name = "white_label_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhiteLabelSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false, unique = true)
    private Agency agency;

    @Column(name = "brand_name", nullable = false)
    private String brandName;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "logo_dark_url", length = 500)
    private String logoDarkUrl;

    @Column(name = "favicon_url", length = 500)
    private String faviconUrl;

    @Column(name = "primary_color", length = 7)
    @Builder.Default
    private String primaryColor = "#3b82f6";

    @Column(name = "secondary_color", length = 7)
    @Builder.Default
    private String secondaryColor = "#10b981";

    @Column(name = "accent_color", length = 7)
    @Builder.Default
    private String accentColor = "#f59e0b";

    @Column(name = "font_family", length = 100)
    @Builder.Default
    private String fontFamily = "Inter";

    @Column(name = "custom_css", columnDefinition = "TEXT")
    private String customCss;

    @Column(name = "custom_domain")
    private String customDomain;

    @Column(name = "custom_domain_verified")
    @Builder.Default
    private Boolean customDomainVerified = false;

    @Column(name = "custom_domain_ssl_status", length = 30)
    @Builder.Default
    private String customDomainSslStatus = "pending";

    @Type(JsonType.class)
    @Column(name = "custom_domain_dns_records", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, String>> customDomainDnsRecords = new ArrayList<>();

    @Column(name = "email_from_name", length = 100)
    private String emailFromName;

    @Column(name = "email_from_domain")
    private String emailFromDomain;

    @Column(name = "email_from_domain_verified")
    @Builder.Default
    private Boolean emailFromDomainVerified = false;

    @Column(name = "email_reply_to")
    private String emailReplyTo;

    @Column(name = "support_email")
    private String supportEmail;

    @Column(name = "support_url", length = 500)
    private String supportUrl;

    @Column(name = "privacy_policy_url", length = 500)
    private String privacyPolicyUrl;

    @Column(name = "terms_url", length = 500)
    private String termsUrl;

    @Column(name = "hide_powered_by")
    @Builder.Default
    private Boolean hidePoweredBy = false;

    // Domain verification fields
    @Column(name = "domain_verified")
    @Builder.Default
    private Boolean domainVerified = false;

    @Column(name = "domain_verified_at")
    private LocalDateTime domainVerifiedAt;

    @Column(name = "domain_check_count")
    @Builder.Default
    private Integer domainCheckCount = 0;

    @Column(name = "domain_last_checked_at")
    private LocalDateTime domainLastCheckedAt;

    // SSL certificate fields
    @Column(name = "ssl_status", length = 30)
    private String sslStatus;

    @Column(name = "ssl_certificate_id")
    private String sslCertificateId;

    @Column(name = "ssl_issued_at")
    private LocalDateTime sslIssuedAt;

    @Column(name = "ssl_expires_at")
    private LocalDateTime sslExpiresAt;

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
     * Check if custom domain is fully configured.
     */
    public boolean isCustomDomainReady() {
        return customDomain != null &&
               customDomainVerified &&
               "active".equals(customDomainSslStatus);
    }

    /**
     * Check if email domain is ready.
     */
    public boolean isEmailDomainReady() {
        return emailFromDomain != null && emailFromDomainVerified;
    }

    /**
     * Get the effective domain for client portals.
     */
    public String getEffectiveDomain(String defaultDomain) {
        if (isCustomDomainReady()) {
            return customDomain;
        }
        return defaultDomain;
    }

    /**
     * Generate a color palette map for frontend use.
     */
    public Map<String, String> getColorPalette() {
        return Map.of(
            "primary", primaryColor,
            "secondary", secondaryColor,
            "accent", accentColor
        );
    }
}
