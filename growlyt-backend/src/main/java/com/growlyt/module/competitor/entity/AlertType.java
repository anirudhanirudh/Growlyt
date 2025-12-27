package com.growlyt.module.competitor.entity;

/**
 * Types of competitor alerts.
 * Maps to PostgreSQL enum type 'alert_type'.
 */
public enum AlertType {
    CONTENT_PUBLISHED,
    RANKING_CHANGE,
    TRAFFIC_CHANGE,
    BACKLINK_ACQUIRED,
    NEW_COMPETITOR
}
