package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an external website not hosted by Growlyt.
 * Supports WordPress, Wix, Shopify, Webflow, Squarespace, Ghost, Custom, and Headless CMS sites.
 */
@Entity
@Table(name = "external_sites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalSite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // ========== Site Information ==========

    @Column(nullable = false)
    private String name;

    @Column(name = "site_url", nullable = false, columnDefinition = "TEXT")
    private String siteUrl;

    @Column(name = "site_type", nullable = false, length = 30)
    private String siteType;

    // ========== Technical Details ==========

    @Column(name = "detected_cms", length = 100)
    private String detectedCms;

    @Column(name = "detected_cms_version", length = 50)
    private String detectedCmsVersion;

    @Column(name = "has_ssl")
    @Builder.Default
    private Boolean hasSsl = false;

    @Column(name = "is_mobile_friendly")
    private Boolean isMobileFriendly;

    // ========== Analytics Integration ==========

    @Column(name = "ga4_property_id", length = 50)
    private String ga4PropertyId;

    @Column(name = "gsc_property_url", columnDefinition = "TEXT")
    private String gscPropertyUrl;

    @Column(name = "ga4_connected")
    @Builder.Default
    private Boolean ga4Connected = false;

    @Column(name = "gsc_connected")
    @Builder.Default
    private Boolean gscConnected = false;

    // ========== Local SEO ==========

    @Column(name = "gbp_profile_id")
    private UUID gbpProfileId;

    // ========== Status ==========

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_crawl_at")
    private Instant lastCrawlAt;

    @Column(name = "last_publish_at")
    private Instant lastPublishAt;

    // ========== Verification ==========

    @Column(name = "verification_method", length = 50)
    private String verificationMethod;

    @Column(name = "verification_token")
    private String verificationToken;

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    // ========== Metadata ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = new HashMap<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // ========== Helper Methods ==========

    /**
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the site type as enum.
     */
    public ExternalSiteType getSiteTypeEnum() {
        try {
            return ExternalSiteType.valueOf(siteType);
        } catch (IllegalArgumentException e) {
            return ExternalSiteType.CUSTOM;
        }
    }

    /**
     * Set site type from enum.
     */
    public void setSiteTypeEnum(ExternalSiteType type) {
        this.siteType = type.name();
    }

    /**
     * Get verification method as enum.
     */
    public VerificationMethod getVerificationMethodEnum() {
        if (verificationMethod == null) {
            return null;
        }
        try {
            return VerificationMethod.valueOf(verificationMethod);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Set verification method from enum.
     */
    public void setVerificationMethodEnum(VerificationMethod method) {
        this.verificationMethod = method != null ? method.name() : null;
    }

    /**
     * Check if CMS connection is established.
     */
    public boolean hasCmsConnection() {
        // This will be determined by checking if CmsConnection exists
        return false;
    }

    /**
     * Check if any analytics is connected.
     */
    public boolean hasAnalyticsConnected() {
        return Boolean.TRUE.equals(ga4Connected) || Boolean.TRUE.equals(gscConnected);
    }

    /**
     * Generate a verification token.
     */
    public void generateVerificationToken() {
        this.verificationToken = "growlyt-verify-" + UUID.randomUUID().toString().substring(0, 16);
    }

    /**
     * Mark site as verified.
     */
    public void markVerified() {
        this.isVerified = true;
        this.verifiedAt = Instant.now();
    }

    /**
     * Get the normalized base URL.
     */
    public String getBaseUrl() {
        if (siteUrl == null) {
            return null;
        }
        String url = siteUrl.toLowerCase().trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        // Remove trailing slash
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }
}
