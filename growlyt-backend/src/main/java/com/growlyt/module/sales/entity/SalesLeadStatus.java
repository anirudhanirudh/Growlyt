package com.growlyt.module.sales.entity;

/**
 * Status of a sales lead in the pipeline.
 */
public enum SalesLeadStatus {
    NEW("New", "Lead has been created but not processed"),
    VALIDATING("Validating", "Contact info is being validated"),
    VALIDATED("Validated", "Contact info has been verified"),
    ENRICHED("Enriched", "Lead data has been enriched"),
    SCORED("Scored", "Lead has been scored and prioritized"),
    QUEUED("Queued", "Lead is in the call queue"),
    CONTACTING("Contacting", "Currently being contacted"),
    CONTACTED("Contacted", "Has been contacted at least once"),
    QUALIFIED("Qualified", "Lead has been qualified"),
    MEETING_SCHEDULED("Meeting Scheduled", "A meeting has been booked"),
    MEETING_HELD("Meeting Held", "Meeting has been completed"),
    OPPORTUNITY("Opportunity", "Converted to sales opportunity"),
    WON("Won", "Deal has been closed won"),
    LOST("Lost", "Deal has been closed lost"),
    UNQUALIFIED("Unqualified", "Lead did not meet qualification criteria"),
    DO_NOT_CONTACT("Do Not Contact", "Lead has requested no further contact");

    private final String displayName;
    private final String description;

    SalesLeadStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isContactable() {
        return this != DO_NOT_CONTACT && this != LOST && this != WON && this != UNQUALIFIED;
    }

    public boolean isActive() {
        return this != LOST && this != WON && this != UNQUALIFIED && this != DO_NOT_CONTACT;
    }

    public boolean isConverted() {
        return this == OPPORTUNITY || this == WON;
    }
}
