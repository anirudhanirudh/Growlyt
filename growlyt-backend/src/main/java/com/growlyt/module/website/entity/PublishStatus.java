package com.growlyt.module.website.entity;

/**
 * Status of a publishing operation.
 */
public enum PublishStatus {
    /**
     * Publish is pending/queued.
     */
    PENDING,

    /**
     * Publish is currently in progress.
     */
    IN_PROGRESS,

    /**
     * Publish completed successfully.
     */
    COMPLETED,

    /**
     * Publish failed.
     */
    FAILED
}
