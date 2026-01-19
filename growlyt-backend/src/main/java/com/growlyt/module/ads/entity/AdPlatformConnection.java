package com.growlyt.module.ads.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing a connection to an advertising platform (OAuth).
 */
@Entity
@Table(name = "ad_platform_connections")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdPlatformConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String platform;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    @Column
    @Builder.Default
    private String currency = "USD";

    @Column
    private String timezone;

    @Column(name = "is_mcc")
    @Builder.Default
    private Boolean isMcc = false;

    @Column(name = "parent_account_id")
    private String parentAccountId;

    @Column(name = "is_connected")
    @Builder.Default
    private Boolean isConnected = true;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "sync_error", columnDefinition = "TEXT")
    private String syncError;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public AdPlatform getPlatformEnum() {
        try {
            return AdPlatform.valueOf(platform);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isTokenExpired() {
        if (tokenExpiresAt == null) {
            return false;
        }
        return Instant.now().isAfter(tokenExpiresAt);
    }

    public boolean needsReconnect() {
        return !isConnected || isTokenExpired();
    }
}
