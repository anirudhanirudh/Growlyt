package com.growlyt.module.sales.entity;

/**
 * Outcome of a completed voice call.
 */
public enum CallOutcome {
    MEETING_BOOKED("Meeting Booked", "Prospect agreed to a meeting", true),
    CALLBACK_REQUESTED("Callback Requested", "Prospect asked for a callback", true),
    INTERESTED("Interested", "Prospect showed interest but no commitment", true),
    NOT_INTERESTED("Not Interested", "Prospect declined the offer", false),
    WRONG_NUMBER("Wrong Number", "Reached wrong person or number", false),
    GATEKEEPER("Gatekeeper", "Spoke with gatekeeper, not decision maker", false),
    VOICEMAIL_LEFT("Voicemail Left", "Left a voicemail message", false),
    NO_ANSWER("No Answer", "Call was not answered", false),
    DNC_REQUESTED("DNC Requested", "Prospect requested to be added to DNC", false);

    private final String displayName;
    private final String description;
    private final boolean positive;

    CallOutcome(String displayName, String description, boolean positive) {
        this.displayName = displayName;
        this.description = description;
        this.positive = positive;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPositive() {
        return positive;
    }

    public boolean requiresFollowUp() {
        return this == CALLBACK_REQUESTED || this == INTERESTED || this == GATEKEEPER || this == VOICEMAIL_LEFT;
    }
}
