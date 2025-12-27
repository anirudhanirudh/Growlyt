package com.growlyt.module.competitor.entity;

/**
 * Status of a content gap.
 * Maps to PostgreSQL enum type 'content_gap_status'.
 */
public enum ContentGapStatus {
    IDENTIFIED,
    PLANNED,
    IN_PROGRESS,
    COMPLETED,
    DISMISSED
}
