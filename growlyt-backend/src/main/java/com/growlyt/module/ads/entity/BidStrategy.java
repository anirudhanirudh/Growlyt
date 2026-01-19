package com.growlyt.module.ads.entity;

/**
 * Bidding strategies for ad campaigns.
 */
public enum BidStrategy {
    MANUAL_CPC("Manual CPC"),
    MAXIMIZE_CLICKS("Maximize Clicks"),
    MAXIMIZE_CONVERSIONS("Maximize Conversions"),
    TARGET_CPA("Target CPA"),
    TARGET_ROAS("Target ROAS"),
    LOWEST_COST("Lowest Cost"),
    COST_CAP("Cost Cap");

    private final String displayName;

    BidStrategy(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
