package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity for Google Search Console connections for external sites (BE-349).
 */
@Entity
@Table(name = "external_gsc_connections",
        uniqueConstraints = @UniqueConstraint(columnNames = {"external_site_id"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalGscConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "external_site_id", nullable = false)
    private UUID externalSiteId;

    // GSC Property
    @Column(name = "property_url", nullable = false, length = 500)
    private String propertyUrl;

    @Column(name = "property_type", nullable = false, length = 50)
    @Builder.Default
    private String propertyType = "URL_PREFIX"; // URL_PREFIX, DOMAIN

    @Column(name = "verification_status", length = 50)
    @Builder.Default
    private String verificationStatus = "PENDING"; // PENDING, VERIFIED, FAILED

    // OAuth Tokens (encrypted)
    @Column(name = "access_token_encrypted", columnDefinition = "TEXT")
    private String accessTokenEncrypted;

    @Column(name = "refresh_token_encrypted", columnDefinition = "TEXT")
    private String refreshTokenEncrypted;

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    // Sync Status
    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "sync_status", length = 50)
    @Builder.Default
    private String syncStatus = "PENDING"; // PENDING, SYNCING, SYNCED, ERROR

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods
    public boolean isTokenExpired() {
        return tokenExpiresAt != null && Instant.now().isAfter(tokenExpiresAt);
    }

    public boolean isVerified() {
        return "VERIFIED".equals(verificationStatus);
    }

    public void markSynced() {
        this.syncStatus = "SYNCED";
        this.lastSyncAt = Instant.now();
    }

    public void markError() {
        this.syncStatus = "ERROR";
    }
}
