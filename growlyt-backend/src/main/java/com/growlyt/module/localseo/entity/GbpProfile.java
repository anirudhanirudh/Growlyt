package com.growlyt.module.localseo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Google Business Profile entity for local SEO management.
 */
@Entity
@Table(name = "gbp_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GbpProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "location_id")
    private UUID locationId;

    @Column(name = "google_account_id")
    private String googleAccountId;

    @Column(name = "google_location_id")
    private String googleLocationId;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "category_primary")
    private String categoryPrimary;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "categories_secondary", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> categoriesSecondary = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "address", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> address = new HashMap<>();

    @Column(name = "phone")
    private String phone;

    @Column(name = "website")
    private String website;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "short_description", length = 750)
    private String shortDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hours", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> hours = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "special_hours", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> specialHours = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attributes", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "services", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> services = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "products", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> products = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "photos", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> photos = new ArrayList<>();

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "cover_url")
    private String coverUrl;

    @Column(name = "verification_status")
    @Builder.Default
    private String verificationStatus = "pending";

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "optimization_score")
    @Builder.Default
    private Integer optimizationScore = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "optimization_issues", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> optimizationIssues = new ArrayList<>();

    @Column(name = "google_access_token", columnDefinition = "TEXT")
    private String googleAccessToken;

    @Column(name = "google_refresh_token", columnDefinition = "TEXT")
    private String googleRefreshToken;

    @Column(name = "google_token_expires_at")
    private Instant googleTokenExpiresAt;

    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
