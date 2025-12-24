package com.growlyt.module.organization.entity;

/**
 * Subscription status enum.
 * Maps to PostgreSQL enum type 'subscription_status'.
 */
public enum SubscriptionStatus {
    TRIALING,
    ACTIVE,
    PAST_DUE,
    CANCELED,
    CANCELING,
    UNPAID
}
