package com.growlyt.module.external.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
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
 * Entity representing a CMS connection for an external site.
 * Stores OAuth/API credentials and connection configuration.
 */
@Entity
@Table(name = "cms_connections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_site_id", nullable = false)
    private ExternalSite externalSite;

    // ========== Connection Type ==========

    @Column(name = "cms_type", nullable = false, length = 30)
    private String cmsType;

    @Column(name = "auth_type", nullable = false, length = 50)
    private String authType;

    // ========== Credentials (encrypted) ==========

    @Type(JsonType.class)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> credentials = new HashMap<>();

    // ========== OAuth Tokens (encrypted) ==========

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    @Column(columnDefinition = "TEXT[]")
    private String[] scopes;

    // ========== API Endpoint ==========

    @Column(name = "api_base_url", columnDefinition = "TEXT")
    private String apiBaseUrl;

    @Column(name = "api_version", length = 20)
    private String apiVersion;

    // ========== Status ==========

    @Column(length = 30)
    @Builder.Default
    private String status = CmsConnectionStatus.PENDING.name();

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "error_count")
    @Builder.Default
    private Integer errorCount = 0;

    // ========== Sync Settings ==========

    @Column(name = "sync_posts")
    @Builder.Default
    private Boolean syncPosts = true;

    @Column(name = "sync_pages")
    @Builder.Default
    private Boolean syncPages = true;

    @Column(name = "sync_media")
    @Builder.Default
    private Boolean syncMedia = true;

    @Column(name = "sync_categories")
    @Builder.Default
    private Boolean syncCategories = true;

    @Column(name = "auto_publish")
    @Builder.Default
    private Boolean autoPublish = false;

    // ========== Metadata ==========

    @Type(JsonType.class)
    @Column(name = "connection_metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> connectionMetadata = new HashMap<>();

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connected_by")
    private User connectedBy;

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
     * Get the external site ID.
     */
    public UUID getExternalSiteId() {
        return externalSite != null ? externalSite.getId() : null;
    }

    /**
     * Get CMS type as enum.
     */
    public ExternalSiteType getCmsTypeEnum() {
        try {
            return ExternalSiteType.valueOf(cmsType);
        } catch (IllegalArgumentException e) {
            return ExternalSiteType.CUSTOM;
        }
    }

    /**
     * Set CMS type from enum.
     */
    public void setCmsTypeEnum(ExternalSiteType type) {
        this.cmsType = type.name();
    }

    /**
     * Get auth type as enum.
     */
    public CmsAuthType getAuthTypeEnum() {
        try {
            return CmsAuthType.valueOf(authType.toUpperCase().replace("-", "_"));
        } catch (IllegalArgumentException e) {
            return CmsAuthType.API_KEY;
        }
    }

    /**
     * Set auth type from enum.
     */
    public void setAuthTypeEnum(CmsAuthType type) {
        this.authType = type.name().toLowerCase().replace("_", "-");
    }

    /**
     * Get status as enum.
     */
    public CmsConnectionStatus getStatusEnum() {
        try {
            return CmsConnectionStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return CmsConnectionStatus.PENDING;
        }
    }

    /**
     * Set status from enum.
     */
    public void setStatusEnum(CmsConnectionStatus newStatus) {
        this.status = newStatus.name();
    }

    /**
     * Check if connection is active and usable.
     */
    public boolean isConnected() {
        return CmsConnectionStatus.CONNECTED.name().equals(status);
    }

    /**
     * Check if OAuth token is expired.
     */
    public boolean isTokenExpired() {
        if (tokenExpiresAt == null) {
            return false;
        }
        return Instant.now().isAfter(tokenExpiresAt);
    }

    /**
     * Check if token needs refresh (within 24 hours of expiry).
     */
    public boolean needsTokenRefresh() {
        if (tokenExpiresAt == null) {
            return false;
        }
        return Instant.now().plusSeconds(86400).isAfter(tokenExpiresAt);
    }

    /**
     * Mark connection as connected.
     */
    public void markConnected() {
        this.status = CmsConnectionStatus.CONNECTED.name();
        this.lastVerifiedAt = Instant.now();
        this.errorMessage = null;
        this.errorCount = 0;
    }

    /**
     * Mark connection as having an error.
     */
    public void markError(String message) {
        this.status = CmsConnectionStatus.ERROR.name();
        this.errorMessage = message;
        this.errorCount = (this.errorCount != null ? this.errorCount : 0) + 1;
    }

    /**
     * Mark connection as expired.
     */
    public void markExpired() {
        this.status = CmsConnectionStatus.EXPIRED.name();
    }

    /**
     * Mark connection as disconnected.
     */
    public void markDisconnected() {
        this.status = CmsConnectionStatus.DISCONNECTED.name();
        this.accessToken = null;
        this.refreshToken = null;
        this.tokenExpiresAt = null;
    }

    /**
     * Increment error count.
     */
    public void incrementErrorCount() {
        this.errorCount = (this.errorCount != null ? this.errorCount : 0) + 1;
    }

    /**
     * Reset error count.
     */
    public void resetErrorCount() {
        this.errorCount = 0;
    }

    /**
     * Get scopes as list.
     */
    public List<String> getScopesList() {
        return scopes != null ? List.of(scopes) : List.of();
    }

    /**
     * Set scopes from list.
     */
    public void setScopesList(List<String> scopesList) {
        this.scopes = scopesList != null ? scopesList.toArray(new String[0]) : null;
    }
}
