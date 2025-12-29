package com.growlyt.module.reporting.entity;

/**
 * Status of a business goal.
 */
public enum GoalStatus {
    ACTIVE,     // Goal is being tracked
    ACHIEVED,   // Goal was successfully met
    MISSED,     // Goal was not met by deadline
    PAUSED      // Goal tracking is temporarily paused
}
