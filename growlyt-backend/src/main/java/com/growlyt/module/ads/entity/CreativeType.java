package com.growlyt.module.ads.entity;

/**
 * Types of ad creatives.
 */
public enum CreativeType {
    IMAGE("Single Image"),
    VIDEO("Video"),
    CAROUSEL("Carousel"),
    HTML5("HTML5"),
    RESPONSIVE("Responsive");

    private final String displayName;

    CreativeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
