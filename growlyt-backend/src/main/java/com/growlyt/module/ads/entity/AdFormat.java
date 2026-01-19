package com.growlyt.module.ads.entity;

/**
 * Ad format types.
 */
public enum AdFormat {
    SEARCH("Search Ad"),
    DISPLAY("Display Ad"),
    VIDEO("Video Ad"),
    CAROUSEL("Carousel Ad"),
    SINGLE_IMAGE("Single Image Ad"),
    STORY("Story Ad"),
    RESPONSIVE("Responsive Ad"),
    NATIVE("Native Ad");

    private final String displayName;

    AdFormat(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
