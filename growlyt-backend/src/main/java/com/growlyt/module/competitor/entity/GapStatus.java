package com.growlyt.module.competitor.entity;

/**
 * Status of a comparison gap.
 * Maps to PostgreSQL enum type 'gap_status'.
 */
public enum GapStatus {
    IDENTIFIED,
    PLANNED,
    IN_PROGRESS,
    COMPLETED,
    DISMISSED
}
