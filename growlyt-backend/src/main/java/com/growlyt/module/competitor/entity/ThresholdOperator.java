package com.growlyt.module.competitor.entity;

/**
 * Threshold operators for alert conditions.
 * Maps to PostgreSQL enum type 'threshold_operator'.
 */
public enum ThresholdOperator {
    GT,      // greater than
    LT,      // less than
    EQ,      // equals
    GTE,     // greater than or equal
    LTE,     // less than or equal
    PCT_CHANGE  // percentage change
}
