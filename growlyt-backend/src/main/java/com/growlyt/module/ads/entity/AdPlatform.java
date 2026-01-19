package com.growlyt.module.ads.entity;

/**
 * Supported advertising platforms.
 */
public enum AdPlatform {
    GOOGLE_ADS("Google Ads"),
    META("Meta (Facebook/Instagram)"),
    LINKEDIN("LinkedIn"),
    TWITTER("Twitter/X"),
    TIKTOK("TikTok");

    private final String displayName;

    AdPlatform(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
