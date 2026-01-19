package com.growlyt.module.ads.entity;

/**
 * Types of ad audiences.
 */
public enum AudienceType {
    CUSTOM("Custom Audience"),
    LOOKALIKE("Lookalike Audience"),
    SAVED("Saved Audience"),
    INTEREST("Interest-based Audience"),
    RETARGETING("Retargeting Audience");

    private final String displayName;

    AudienceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
