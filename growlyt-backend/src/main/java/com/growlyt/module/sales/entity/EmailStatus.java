package com.growlyt.module.sales.entity;

/**
 * Status of an email outreach.
 */
public enum EmailStatus {
    DRAFT("Draft", "Email is in draft state"),
    QUEUED("Queued", "Email is scheduled to be sent"),
    SENDING("Sending", "Email is currently being sent"),
    SENT("Sent", "Email has been sent"),
    FAILED("Failed", "Email failed to send"),
    DELIVERED("Delivered", "Email was delivered to recipient"),
    OPENED("Opened", "Email was opened by recipient"),
    CLICKED("Clicked", "Recipient clicked a link in the email"),
    REPLIED("Replied", "Recipient replied to the email"),
    BOUNCED("Bounced", "Email bounced and was not delivered"),
    UNSUBSCRIBED("Unsubscribed", "Recipient unsubscribed"),
    SPAM("Spam", "Email was marked as spam");

    private final String displayName;
    private final String description;

    EmailStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDelivered() {
        return this == DELIVERED || this == OPENED || this == CLICKED || this == REPLIED;
    }

    public boolean isEngaged() {
        return this == OPENED || this == CLICKED || this == REPLIED;
    }

    public boolean shouldStopSequence() {
        return this == REPLIED || this == BOUNCED || this == UNSUBSCRIBED || this == SPAM;
    }
}
