package com.growlyt.module.sales.entity;

/**
 * Type of sales meeting.
 */
public enum MeetingType {
    DISCOVERY("Discovery", "Initial discovery call to understand needs"),
    DEMO("Demo", "Product demonstration"),
    CONSULTATION("Consultation", "Consultation or strategy session"),
    FOLLOW_UP("Follow Up", "Follow-up meeting after initial contact"),
    PROPOSAL("Proposal", "Proposal presentation"),
    CLOSING("Closing", "Final closing meeting");

    private final String displayName;
    private final String description;

    MeetingType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
