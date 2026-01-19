package com.growlyt.module.sales.entity;

/**
 * Status of a sales meeting.
 */
public enum MeetingStatus {
    SCHEDULED("Scheduled", "Meeting is scheduled"),
    CONFIRMED("Confirmed", "Attendee has confirmed"),
    RESCHEDULED("Rescheduled", "Meeting has been rescheduled"),
    CANCELLED("Cancelled", "Meeting has been cancelled"),
    COMPLETED("Completed", "Meeting has been held"),
    NO_SHOW("No Show", "Attendee did not show up");

    private final String displayName;
    private final String description;

    MeetingStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return this == SCHEDULED || this == CONFIRMED || this == RESCHEDULED;
    }

    public boolean isTerminal() {
        return this == CANCELLED || this == COMPLETED || this == NO_SHOW;
    }

    public boolean isSuccessful() {
        return this == COMPLETED;
    }
}
