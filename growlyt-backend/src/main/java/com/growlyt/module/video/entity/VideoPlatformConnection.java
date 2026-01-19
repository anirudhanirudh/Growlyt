package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * OAuth connection to video publishing platforms.
 */
@Entity
@Table(name = "video_platform_connections", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"organization_id", "platform"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoPlatformConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String platform;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "account_id")
    private String accountId;

    @Column(name = "channel_id")
    private String channelId;

    @Column(name = "channel_name")
    private String channelName;

    @Column(name = "channel_thumbnail_url", columnDefinition = "TEXT")
    private String channelThumbnailUrl;

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    @Type(ListArrayType.class)
    @Column(columnDefinition = "text[]")
    private List<String> scopes;

    @Column(name = "default_visibility")
    @Builder.Default
    private String defaultVisibility = "PUBLIC";

    @Column(name = "auto_publish")
    @Builder.Default
    private Boolean autoPublish = false;

    @Column(name = "default_playlist_id")
    private String defaultPlaylistId;

    @Column(name = "default_category")
    private String defaultCategory;

    @Column(name = "is_connected")
    @Builder.Default
    private Boolean isConnected = true;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "connection_error", columnDefinition = "TEXT")
    private String connectionError;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public VideoPlatform getPlatformEnum() {
        try {
            return VideoPlatform.valueOf(platform);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isTokenExpired() {
        return tokenExpiresAt != null && tokenExpiresAt.isBefore(Instant.now());
    }

    public boolean needsRefresh() {
        if (tokenExpiresAt == null) return false;
        // Refresh if token expires within 5 minutes
        return tokenExpiresAt.isBefore(Instant.now().plusSeconds(300));
    }

    public void updateTokens(String accessToken, String refreshToken, Instant expiresAt) {
        this.accessToken = accessToken;
        if (refreshToken != null) {
            this.refreshToken = refreshToken;
        }
        this.tokenExpiresAt = expiresAt;
        this.isConnected = true;
        this.connectionError = null;
    }

    public void markError(String error) {
        this.connectionError = error;
        this.isConnected = false;
    }

    public void recordUsage() {
        this.lastUsedAt = Instant.now();
    }
}
