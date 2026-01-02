package com.growlyt.module.organization.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Organization entity representing a company/team account.
 */
@Entity
@Table(name = "organizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "website_url")
    private String websiteUrl;

    @Column(length = 100)
    private String industry;

    @Column(name = "industry_vertical_id")
    private UUID industryVerticalId;

    @Column(name = "company_size", length = 50)
    private String companySize;

    @Column(length = 100)
    @Builder.Default
    private String timezone = "UTC";

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> settings = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "subscription_tier", columnDefinition = "subscription_tier")
    @Builder.Default
    private SubscriptionTier subscriptionTier = SubscriptionTier.STARTER;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "subscription_status", columnDefinition = "subscription_status")
    @Builder.Default
    private SubscriptionStatus subscriptionStatus = SubscriptionStatus.TRIALING;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;

    @Column(name = "stripe_customer_id", unique = true)
    private String stripeCustomerId;

    @Column(name = "stripe_subscription_id")
    private String stripeSubscriptionId;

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
     * Check if the organization is on a trial.
     */
    public boolean isOnTrial() {
        return subscriptionStatus == SubscriptionStatus.TRIALING &&
               trialEndsAt != null && Instant.now().isBefore(trialEndsAt);
    }

    /**
     * Check if the subscription is active.
     */
    public boolean hasActiveSubscription() {
        return subscriptionStatus == SubscriptionStatus.ACTIVE ||
               subscriptionStatus == SubscriptionStatus.TRIALING;
    }

    /**
     * Get member limit based on subscription tier.
     */
    public int getMemberLimit() {
        return switch (subscriptionTier) {
            case STARTER -> 3;
            case GROWTH -> 10;
            case SCALE -> 25;
            case ENTERPRISE -> 100;
            case AGENCY -> 500;
        };
    }

    /**
     * Get monthly article limit based on subscription tier.
     */
    public int getArticleLimit() {
        return switch (subscriptionTier) {
            case STARTER -> 10;
            case GROWTH -> 30;
            case SCALE -> -1; // Unlimited
            case ENTERPRISE -> -1;
            case AGENCY -> -1;
        };
    }

    /**
     * Get page views limit based on subscription tier.
     */
    public int getPageViewsLimit() {
        return switch (subscriptionTier) {
            case STARTER -> 5000;
            case GROWTH -> 50000;
            case SCALE -> 200000;
            case ENTERPRISE -> 1000000;
            case AGENCY -> 5000000;
        };
    }
}
