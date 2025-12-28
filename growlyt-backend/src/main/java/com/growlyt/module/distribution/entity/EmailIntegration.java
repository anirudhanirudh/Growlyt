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
 * Email marketing platform integrations.
 */
@Entity
@Table(name = "email_integrations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "platform", nullable = false, length = 50)
    private String platform; // mailchimp, convertkit, activecampaign, klaviyo, growlyt_native

    @Column(name = "api_key", columnDefinition = "TEXT")
    private String apiKey; // encrypted (AES-256)

    @Column(name = "api_secret", columnDefinition = "TEXT")
    private String apiSecret; // encrypted (AES-256)

    @Column(name = "account_id")
    private String accountId;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "server_prefix", length = 50)
    private String serverPrefix; // for Mailchimp (e.g., us14)

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "lists_synced", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> listsSynced = new ArrayList<>(); // [{id, name, memberCount}]

    @Column(name = "default_list_id")
    private String defaultListId;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "sync_status", length = 30)
    @Builder.Default
    private String syncStatus = "pending"; // pending, syncing, synced, error

    @Column(name = "sync_error", columnDefinition = "TEXT")
    private String syncError;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @Column(name = "webhook_secret", columnDefinition = "TEXT")
    private String webhookSecret;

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
     * Mark sync as started.
     */
    public void startSync() {
        this.syncStatus = "syncing";
        this.syncError = null;
    }

    /**
     * Mark sync as complete.
     */
    public void completeSync(List<Map<String, Object>> lists) {
        this.syncStatus = "synced";
        this.lastSyncAt = Instant.now();
        this.listsSynced = lists;
        this.syncError = null;
    }

    /**
     * Mark sync as failed.
     */
    public void failSync(String error) {
        this.syncStatus = "error";
        this.syncError = error;
    }

    /**
     * Get total subscriber count across all lists.
     */
    public int getTotalSubscribers() {
        if (listsSynced == null || listsSynced.isEmpty()) {
            return 0;
        }
        return listsSynced.stream()
                .mapToInt(list -> {
                    Object count = list.get("memberCount");
                    if (count instanceof Number) {
                        return ((Number) count).intValue();
                    }
                    return 0;
                })
                .sum();
    }
}
