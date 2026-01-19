package com.growlyt.module.video.entity;

/**
 * Status of a video project or generation task.
 */
public enum VideoStatus {
    DRAFT,
    GENERATING,
    READY,
    PUBLISHED,
    ARCHIVED,
    FAILED;

    public boolean isEditable() {
        return this == DRAFT || this == READY;
    }

    public boolean canGenerate() {
        return this == DRAFT || this == FAILED;
    }

    public boolean canPublish() {
        return this == READY;
    }
}
