package com.growlyt.module.ads.entity;

/**
 * Status values for ads, ad sets, and campaigns.
 */
public enum AdStatus {
    DRAFT("Draft"),
    PENDING_REVIEW("Pending Review"),
    ACTIVE("Active"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    ARCHIVED("Archived");

    private final String displayName;

    AdStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isEditable() {
        return this == DRAFT || this == PAUSED;
    }

    public boolean isLaunchable() {
        return this == DRAFT || this == PAUSED;
    }
}
