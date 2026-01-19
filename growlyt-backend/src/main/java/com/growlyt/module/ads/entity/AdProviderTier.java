package com.growlyt.module.ads.entity;

/**
 * Tier levels for AI ad providers.
 */
public enum AdProviderTier {
    FREE("Free Tier"),
    PAY_PER_USE("Pay Per Use"),
    SELF_HOSTED("Self-Hosted");

    private final String displayName;

    AdProviderTier(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
