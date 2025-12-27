package com.growlyt.module.competitor.entity;

/**
 * Status of a competitor tracking.
 * Maps to PostgreSQL enum type 'competitor_status'.
 */
public enum CompetitorStatus {
    ACTIVE,
    PAUSED,
    ARCHIVED
}
