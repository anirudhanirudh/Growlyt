package com.growlyt.module.video.entity;

/**
 * Type of video content.
 */
public enum VideoType {
    FULL_VIDEO("Full-length video", 120, 600),
    SHORT_FORM("Short-form content", 15, 90),
    TESTIMONIAL("Customer testimonial", 30, 180),
    EXPLAINER("Explainer video", 60, 300),
    TUTORIAL("Tutorial/How-to", 120, 600),
    PROMOTIONAL("Promotional content", 30, 120);

    private final String description;
    private final int minDurationSeconds;
    private final int maxDurationSeconds;

    VideoType(String description, int minDurationSeconds, int maxDurationSeconds) {
        this.description = description;
        this.minDurationSeconds = minDurationSeconds;
        this.maxDurationSeconds = maxDurationSeconds;
    }

    public String getDescription() {
        return description;
    }

    public int getMinDurationSeconds() {
        return minDurationSeconds;
    }

    public int getMaxDurationSeconds() {
        return maxDurationSeconds;
    }
}
