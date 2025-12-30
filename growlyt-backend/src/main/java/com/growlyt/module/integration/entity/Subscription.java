package com.growlyt.module.integration.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a subscription record backed by Stripe.
 */
@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stripe_customer_id")
    private StripeCustomer stripeCustomer;

    @Column(name = "stripe_subscription_id", unique = true, length = 255)
    private String stripeSubscriptionId;

    @Column(name = "plan_id", nullable = false, length = 100)
    private String planId;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "current_period_start")
    private Instant currentPeriodStart;

    @Column(name = "current_period_end")
    private Instant currentPeriodEnd;

    @Column(name = "cancel_at_period_end")
    @Builder.Default
    private Boolean cancelAtPeriodEnd = false;

    @Column(name = "canceled_at")
    private Instant canceledAt;

    @Column(name = "trial_start")
    private Instant trialStart;

    @Column(name = "trial_end")
    private Instant trialEnd;

    @Column
    @Builder.Default
    private Integer quantity = 1;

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
     * Check if the subscription is active.
     */
    public boolean isActive() {
        return "active".equals(status) || "trialing".equals(status);
    }

    /**
     * Check if the subscription is in trial.
     */
    public boolean isTrialing() {
        return "trialing".equals(status) && trialEnd != null && Instant.now().isBefore(trialEnd);
    }

    /**
     * Check if the subscription is past due.
     */
    public boolean isPastDue() {
        return "past_due".equals(status);
    }

    /**
     * Check if the subscription is canceled.
     */
    public boolean isCanceled() {
        return "canceled".equals(status);
    }

    /**
     * Check if the subscription is scheduled for cancellation.
     */
    public boolean isScheduledForCancellation() {
        return Boolean.TRUE.equals(cancelAtPeriodEnd) && currentPeriodEnd != null;
    }

    /**
     * Get days remaining in current period.
     */
    public int getDaysRemaining() {
        if (currentPeriodEnd == null) {
            return 0;
        }
        long millis = currentPeriodEnd.toEpochMilli() - Instant.now().toEpochMilli();
        return Math.max(0, (int) (millis / (24 * 60 * 60 * 1000)));
    }
}
