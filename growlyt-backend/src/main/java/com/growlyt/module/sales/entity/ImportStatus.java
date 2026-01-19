package com.growlyt.module.sales.entity;

/**
 * Status of a lead import operation.
 */
public enum ImportStatus {
    PENDING("Pending", "Import is waiting to start"),
    PROCESSING("Processing", "Import is currently being processed"),
    VALIDATING("Validating", "Validating imported leads"),
    ENRICHING("Enriching", "Enriching imported leads"),
    COMPLETED("Completed", "Import completed successfully"),
    FAILED("Failed", "Import failed with errors"),
    CANCELLED("Cancelled", "Import was cancelled");

    private final String displayName;
    private final String description;

    ImportStatus(String displayName, String description) {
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
        return this == PROCESSING || this == VALIDATING || this == ENRICHING;
    }
}
