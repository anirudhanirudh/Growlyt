package com.growlyt.module.reporting.entity;

/**
 * Revenue attribution models.
 */
public enum AttributionModel {
    FIRST_TOUCH,   // 100% credit to first content interaction
    LAST_TOUCH,    // 100% credit to last content interaction
    LINEAR,        // Equal credit across all touchpoints
    TIME_DECAY     // More credit to recent touchpoints
}
