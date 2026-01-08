package com.growlyt.module.external.entity;

/**
 * Enum representing CMS connection status.
 */
public enum CmsConnectionStatus {
    PENDING("Pending", "Connection setup in progress"),
    CONNECTED("Connected", "Connection established and verified"),
    DISCONNECTED("Disconnected", "Connection manually disconnected"),
    ERROR("Error", "Connection has errors"),
    EXPIRED("Expired", "OAuth tokens have expired");

    private final String displayName;
    private final String description;

    CmsConnectionStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if the connection is usable.
     */
    public boolean isUsable() {
        return this == CONNECTED;
    }

    /**
     * Check if the connection needs attention.
     */
    public boolean needsAttention() {
        return this == ERROR || this == EXPIRED;
    }
}
