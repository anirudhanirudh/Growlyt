package com.growlyt.module.sales.entity;

/**
 * Type of sales script.
 */
public enum ScriptType {
    COLD_CALL("Cold Call", "Initial outreach to new prospects"),
    FOLLOW_UP("Follow Up", "Following up on previous interaction"),
    QUALIFICATION("Qualification", "Qualifying lead interest and fit"),
    DEMO_BOOKING("Demo Booking", "Booking a product demonstration"),
    REACTIVATION("Reactivation", "Re-engaging dormant leads"),
    REFERRAL("Referral", "Reaching out to referrals"),
    INBOUND("Inbound", "Responding to inbound inquiries");

    private final String displayName;
    private final String description;

    ScriptType(String displayName, String description) {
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
