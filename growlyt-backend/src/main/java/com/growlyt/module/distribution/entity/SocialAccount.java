package com.growlyt.module.distribution.entity;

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
 * Connected social media accounts with OAuth tokens.
 */
@Entity
@Table(name = "social_accounts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "platform", nullable = false, length = 30)
    private String platform; // linkedin, twitter, facebook, instagram

    @Column(name = "account_type", nullable = false, length = 30)
    private String accountType; // personal, page, business

    @Column(name = "account_id", nullable = false)
    private String accountId; // platform's account ID

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "account_handle")
    private String accountHandle;

    @Column(name = "profile_image_url", length = 500)
    private String profileImageUrl;

    @Column(name = "access_token", nullable = false, columnDefinition = "TEXT")
    private String accessToken; // encrypted (AES-256)

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken; // encrypted (AES-256)

    @Column(name = "token_expires_at")
    private Instant tokenExpiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "scopes", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> scopes = new ArrayList<>();

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "follower_count")
    private Integer followerCount;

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
}
