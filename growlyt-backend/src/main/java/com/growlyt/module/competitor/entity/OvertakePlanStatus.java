package com.growlyt.module.competitor.entity;

/**
 * Status of an overtake plan.
 * Maps to PostgreSQL enum type 'overtake_plan_status'.
 */
public enum OvertakePlanStatus {
    DRAFT,
    ACTIVE,
    PAUSED,
    COMPLETED,
    ABANDONED
}
