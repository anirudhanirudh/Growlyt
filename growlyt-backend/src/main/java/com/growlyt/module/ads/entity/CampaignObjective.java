package com.growlyt.module.ads.entity;

/**
 * Campaign objectives for ad campaigns.
 */
public enum CampaignObjective {
    AWARENESS("Brand Awareness"),
    TRAFFIC("Drive Traffic"),
    ENGAGEMENT("Increase Engagement"),
    LEADS("Generate Leads"),
    CONVERSIONS("Drive Conversions"),
    SALES("Maximize Sales");

    private final String displayName;

    CampaignObjective(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
