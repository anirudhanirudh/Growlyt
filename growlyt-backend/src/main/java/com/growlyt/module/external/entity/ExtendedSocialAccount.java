package com.growlyt.module.external.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Extended social platform accounts (YouTube, TikTok, Pinterest, Threads).
 * Follows pattern from SocialAccount entity.
 */
@Entity
@Table(name = "extended_social_accounts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtendedSocialAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "platform", nullable = false, length = 50)
    private String platform; // youtube, tiktok, pinterest, threads

    @Column(name = "platform_user_id")
    private String platformUserId;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "account_handle")
    private String accountHandle;

    @Column(name = "profile_image_url", columnDefinition = "TEXT")
    private String profileImageUrl;

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken; // encrypted

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken; // encrypted

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    @Column(name = "api_key", columnDefinition = "TEXT")
    private String apiKey; // encrypted (for platforms that use API keys)

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "scopes", columnDefinition = "text[]")
    @Builder.Default
    private List<String> scopes = new ArrayList<>();

    // YouTube-specific fields
    @Column(name = "youtube_channel_id", length = 100)
    private String youtubeChannelId;

    @Column(name = "youtube_upload_playlist_id", length = 100)
    private String youtubeUploadPlaylistId;

    // TikTok-specific fields
    @Column(name = "tiktok_open_id", length = 100)
    private String tiktokOpenId;

    // Pinterest-specific fields
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "pinterest_board_ids", columnDefinition = "text[]")
    @Builder.Default
    private List<String> pinterestBoardIds = new ArrayList<>();

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "follower_count")
    private Integer followerCount;

    @Column(name = "following_count")
    private Integer followingCount;

    @Column(name = "post_count")
    private Integer postCount;

    @Column(name = "stats_updated_at")
    private Instant statsUpdatedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Column(name = "connected_by")
    private UUID connectedBy;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if token needs refresh (expires within 5 minutes).
     */
    public boolean needsTokenRefresh() {
        if (tokenExpiresAt == null) {
            return false;
        }
        return Instant.now().plusSeconds(300).isAfter(tokenExpiresAt);
    }

    /**
     * Check if token is expired.
     */
    public boolean isTokenExpired() {
        if (tokenExpiresAt == null) {
            return false;
        }
        return Instant.now().isAfter(tokenExpiresAt);
    }

    /**
     * Platform enum for type safety.
     */
    public enum Platform {
        YOUTUBE("youtube"),
        TIKTOK("tiktok"),
        PINTEREST("pinterest"),
        THREADS("threads");

        private final String value;

        Platform(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Platform fromValue(String value) {
            for (Platform p : Platform.values()) {
                if (p.value.equalsIgnoreCase(value)) {
                    return p;
                }
            }
            throw new IllegalArgumentException("Unknown platform: " + value);
        }
    }
}
