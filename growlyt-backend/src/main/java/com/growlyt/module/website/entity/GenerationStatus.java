package com.growlyt.module.website.entity;

/**
 * Status of a website/content generation task.
 */
public enum GenerationStatus {
    /**
     * Task is pending/not started.
     */
    PENDING,

    /**
     * Task is queued for processing.
     */
    QUEUED,

    /**
     * Task is currently in progress.
     */
    IN_PROGRESS,

    /**
     * Task completed successfully.
     */
    COMPLETED,

    /**
     * Task failed.
     */
    FAILED,

    /**
     * Task was cancelled.
     */
    CANCELLED
}
