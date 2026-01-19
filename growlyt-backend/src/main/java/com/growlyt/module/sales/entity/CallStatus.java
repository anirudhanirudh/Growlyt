package com.growlyt.module.sales.entity;

/**
 * Status of a voice call.
 */
public enum CallStatus {
    QUEUED("Queued", "Call is waiting to be initiated"),
    DIALING("Dialing", "Call is being dialed"),
    RINGING("Ringing", "Phone is ringing"),
    IN_PROGRESS("In Progress", "Call is connected and active"),
    COMPLETED("Completed", "Call has ended normally"),
    FAILED("Failed", "Call failed to connect"),
    NO_ANSWER("No Answer", "Call was not answered"),
    BUSY("Busy", "Line was busy"),
    VOICEMAIL("Voicemail", "Call went to voicemail"),
    HUMAN_ANSWERED("Human Answered", "Call was answered by a human");

    private final String displayName;
    private final String description;

    CallStatus(String displayName, String description) {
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
        return this == COMPLETED || this == FAILED || this == NO_ANSWER || this == BUSY || this == VOICEMAIL;
    }

    public boolean isActive() {
        return this == DIALING || this == RINGING || this == IN_PROGRESS || this == HUMAN_ANSWERED;
    }

    public boolean isSuccess() {
        return this == COMPLETED || this == HUMAN_ANSWERED;
    }
}
