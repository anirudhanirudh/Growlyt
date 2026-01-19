package com.growlyt.module.video.entity;

/**
 * Video aspect ratio format.
 */
public enum VideoFormat {
    LANDSCAPE("16:9", 1920, 1080),
    PORTRAIT("9:16", 1080, 1920),
    SQUARE("1:1", 1080, 1080);

    private final String aspectRatio;
    private final int width;
    private final int height;

    VideoFormat(String aspectRatio, int width, int height) {
        this.aspectRatio = aspectRatio;
        this.width = width;
        this.height = height;
    }

    public String getAspectRatio() {
        return aspectRatio;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public static VideoFormat forPlatform(VideoPlatform platform) {
        return switch (platform) {
            case YOUTUBE -> LANDSCAPE;
            case TIKTOK, INSTAGRAM -> PORTRAIT;
            case LINKEDIN, FACEBOOK, TWITTER -> LANDSCAPE;
        };
    }
}
