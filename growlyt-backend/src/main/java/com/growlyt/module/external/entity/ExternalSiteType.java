package com.growlyt.module.external.entity;

/**
 * Enum representing supported external website/CMS types.
 */
public enum ExternalSiteType {
    WORDPRESS("WordPress", "wordpress"),
    WIX("Wix", "wix"),
    SHOPIFY("Shopify", "shopify"),
    WEBFLOW("Webflow", "webflow"),
    SQUARESPACE("Squarespace", "squarespace"),
    GHOST("Ghost", "ghost"),
    CUSTOM("Custom", "custom"),
    HEADLESS("Headless CMS", "headless");

    private final String displayName;
    private final String code;

    ExternalSiteType(String displayName, String code) {
        this.displayName = displayName;
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return code;
    }

    /**
     * Check if this site type supports direct API publishing.
     */
    public boolean supportsDirectPublishing() {
        return this == WORDPRESS || this == WIX || this == SHOPIFY ||
               this == WEBFLOW || this == GHOST || this == HEADLESS;
    }

    /**
     * Check if this site type requires webhook-based publishing.
     */
    public boolean requiresWebhook() {
        return this == CUSTOM;
    }
}
