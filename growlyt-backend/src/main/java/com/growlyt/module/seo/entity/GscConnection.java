package com.growlyt.module.seo.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.website.entity.Website;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Google Search Console connection entity.
 */
@Entity
@Table(name = "gsc_connections")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GscConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false, unique = true)
    private Website website;

    @Column(name = "property_url", nullable = false, columnDefinition = "TEXT")
    private String propertyUrl;

    @Column(name = "property_type", length = 50)
    private String propertyType;

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    @Type(ListArrayType.class)
    @Column(columnDefinition = "text[]")
    @Builder.Default
    private List<String> scopes = new ArrayList<>();

    @Column(name = "google_account_email", length = 255)
    private String googleAccountEmail;

    @Column(name = "google_account_id", length = 100)
    private String googleAccountId;

    @Column(name = "is_connected")
    @Builder.Default
    private Boolean isConnected = false;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "sync_error", columnDefinition = "TEXT")
    private String syncError;

    @Column(name = "auto_sync_enabled")
    @Builder.Default
    private Boolean autoSyncEnabled = true;

    @Column(name = "sync_frequency_hours")
    @Builder.Default
    private Integer syncFrequencyHours = 24;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public void connect(String accessToken, String refreshToken, Instant expiresAt, String email, String accountId) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenExpiresAt = expiresAt;
        this.googleAccountEmail = email;
        this.googleAccountId = accountId;
        this.isConnected = true;
        this.syncError = null;
    }

    public void disconnect() {
        this.accessToken = null;
        this.refreshToken = null;
        this.tokenExpiresAt = null;
        this.isConnected = false;
    }

    public boolean isTokenExpired() {
        return tokenExpiresAt != null && tokenExpiresAt.isBefore(Instant.now());
    }

    public void recordSyncSuccess() {
        this.lastSyncAt = Instant.now();
        this.syncError = null;
    }

    public void recordSyncError(String error) {
        this.syncError = error;
    }

    public void updateTokens(String accessToken, String refreshToken, Instant expiresAt) {
        this.accessToken = accessToken;
        if (refreshToken != null) {
            this.refreshToken = refreshToken;
        }
        this.tokenExpiresAt = expiresAt;
    }
}
