package com.growlyt.module.competitor.entity;

/**
 * Status of a strategy recommendation.
 * Maps to PostgreSQL enum type 'recommendation_status'.
 */
public enum RecommendationStatus {
    PENDING,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    DISMISSED
}
