package com.growlyt.module.agency.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AgencyClient entity representing a client managed by an agency.
 */
@Entity
@Table(name = "agency_clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyClient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_organization_id", nullable = false)
    private Organization clientOrganization;

    @Column(name = "client_name", nullable = false)
    private String clientName;

    @Column(name = "client_slug", length = 100)
    private String clientSlug;

    @Column(length = 30)
    @Builder.Default
    private String status = "active";

    @Column(name = "plan_tier", nullable = false, length = 50)
    private String planTier;

    @Column(name = "seats_allocated")
    @Builder.Default
    private Integer seatsAllocated = 1;

    @Column(name = "monthly_fee", precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "onboarded_at")
    @Builder.Default
    private Instant onboardedAt = Instant.now();

    @Column(name = "last_activity_at")
    private Instant lastActivityAt;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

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
     * Check if the client is active.
     */
    public boolean isActive() {
        return "active".equals(status);
    }

    /**
     * Check if the client is paused.
     */
    public boolean isPaused() {
        return "paused".equals(status);
    }

    /**
     * Check if the client has churned.
     */
    public boolean isChurned() {
        return "churned".equals(status);
    }

    /**
     * Pause the client.
     */
    public void pause() {
        this.status = "paused";
        this.updatedAt = Instant.now();
    }

    /**
     * Resume the client.
     */
    public void resume() {
        this.status = "active";
        this.updatedAt = Instant.now();
    }

    /**
     * Mark client as churned.
     */
    public void markChurned() {
        this.status = "churned";
        this.updatedAt = Instant.now();
    }

    /**
     * Update last activity timestamp.
     */
    public void recordActivity() {
        this.lastActivityAt = Instant.now();
    }

    /**
     * Get the portal URL for this client.
     */
    public String getPortalUrl(String agencyDomain) {
        if (clientSlug != null && !clientSlug.isEmpty()) {
            return String.format("https://%s/%s", agencyDomain, clientSlug);
        }
        return null;
    }
}
