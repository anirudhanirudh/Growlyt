package com.growlyt.module.video.entity;

/**
 * Type of AI avatar.
 */
public enum AvatarType {
    STOCK("Pre-made stock avatar"),
    CUSTOM("Custom trained avatar"),
    PHOTO_AVATAR("Avatar created from uploaded photo (with training)"),
    INSTANT_PHOTO("Instant avatar from photo (no training required)"),
    VOICE_ONLY("No visual avatar, voice only");

    private final String description;

    AvatarType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean requiresPhoto() {
        return this == PHOTO_AVATAR || this == INSTANT_PHOTO;
    }

    public boolean requiresTraining() {
        return this == CUSTOM || this == PHOTO_AVATAR;
    }
}
