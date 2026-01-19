package com.growlyt.module.video.entity;

/**
 * Video quality settings.
 */
public enum VideoQuality {
    DRAFT("720p", 720, 1280, "2 Mbps", "Preview quality"),
    STANDARD("1080p", 1080, 1920, "5 Mbps", "Social media"),
    HIGH("1080p", 1080, 1920, "10 Mbps", "YouTube/Premium"),
    UHD_4K("4K", 2160, 3840, "25 Mbps", "Professional");

    private final String label;
    private final int height;
    private final int width;
    private final String bitrate;
    private final String useCase;

    VideoQuality(String label, int height, int width, String bitrate, String useCase) {
        this.label = label;
        this.height = height;
        this.width = width;
        this.bitrate = bitrate;
        this.useCase = useCase;
    }

    public String getLabel() {
        return label;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public String getBitrate() {
        return bitrate;
    }

    public String getUseCase() {
        return useCase;
    }

    public String getResolution() {
        return width + "x" + height;
    }
}
