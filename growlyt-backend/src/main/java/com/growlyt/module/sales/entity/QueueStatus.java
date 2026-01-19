package com.growlyt.module.sales.entity;

/**
 * Status of a call queue item.
 */
public enum QueueStatus {
    PENDING("Pending", "Waiting to be processed"),
    IN_PROGRESS("In Progress", "Currently being processed"),
    COMPLETED("Completed", "Successfully completed"),
    FAILED("Failed", "Failed after max attempts"),
    CANCELLED("Cancelled", "Manually cancelled"),
    PAUSED("Paused", "Temporarily paused");

    private final String displayName;
    private final String description;

    QueueStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }

    public boolean isActive() {
        return this == PENDING || this == IN_PROGRESS;
    }
}
