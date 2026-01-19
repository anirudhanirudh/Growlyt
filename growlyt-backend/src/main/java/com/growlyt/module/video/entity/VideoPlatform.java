package com.growlyt.module.video.entity;

/**
 * Supported video publishing platforms.
 */
public enum VideoPlatform {
    YOUTUBE("YouTube", VideoFormat.LANDSCAPE, 12 * 3600), // 12 hours max
    TIKTOK("TikTok", VideoFormat.PORTRAIT, 600),          // 10 minutes max
    INSTAGRAM("Instagram Reels", VideoFormat.PORTRAIT, 90),
    LINKEDIN("LinkedIn", VideoFormat.LANDSCAPE, 600),
    FACEBOOK("Facebook", VideoFormat.LANDSCAPE, 240 * 60), // 4 hours max
    TWITTER("Twitter/X", VideoFormat.LANDSCAPE, 140);      // 2:20 max

    private final String displayName;
    private final VideoFormat defaultFormat;
    private final int maxDurationSeconds;

    VideoPlatform(String displayName, VideoFormat defaultFormat, int maxDurationSeconds) {
        this.displayName = displayName;
        this.defaultFormat = defaultFormat;
        this.maxDurationSeconds = maxDurationSeconds;
    }

    public String getDisplayName() {
        return displayName;
    }

    public VideoFormat getDefaultFormat() {
        return defaultFormat;
    }

    public int getMaxDurationSeconds() {
        return maxDurationSeconds;
    }
}
