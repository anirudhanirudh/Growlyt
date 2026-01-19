package com.growlyt.module.sales.entity;

/**
 * Validation status for contact information.
 */
public enum ValidationStatus {
    PENDING("Pending", "Validation not yet performed"),
    VALID("Valid", "Contact info is valid and deliverable"),
    INVALID("Invalid", "Contact info is invalid or undeliverable"),
    UNKNOWN("Unknown", "Validation result is inconclusive");

    private final String displayName;
    private final String description;

    ValidationStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isUsable() {
        return this == VALID || this == UNKNOWN;
    }
}
