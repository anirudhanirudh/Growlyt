package com.growlyt.module.ads.entity;

/**
 * Types of AI providers for ad generation.
 */
public enum AdProviderType {
    AD_COPY_LLM("Ad Copy LLM"),
    AD_IMAGE("Ad Image Generation"),
    AD_VIDEO("Ad Video Generation");

    private final String displayName;

    AdProviderType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
