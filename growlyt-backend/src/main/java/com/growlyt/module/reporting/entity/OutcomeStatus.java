package com.growlyt.module.reporting.entity;

/**
 * Status of an action's outcome in the transparency log.
 */
public enum OutcomeStatus {
    PENDING,    // Outcome not yet measured
    SUCCESS,    // Action achieved expected outcome
    PARTIAL,    // Action partially achieved expected outcome
    FAILED      // Action did not achieve expected outcome
}
