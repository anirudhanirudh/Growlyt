package com.growlyt.module.external.entity;

/**
 * Enum representing CMS publish operation status.
 */
public enum CmsPublishStatus {
    PENDING("Pending", "Publish operation is queued"),
    PUBLISHING("Publishing", "Publish operation in progress"),
    PUBLISHED("Published", "Content successfully published"),
    FAILED("Failed", "Publish operation failed"),
    UPDATED("Updated", "Published content was updated"),
    DELETED("Deleted", "Published content was deleted");

    private final String displayName;
    private final String description;

    CmsPublishStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this status indicates success.
     */
    public boolean isSuccess() {
        return this == PUBLISHED || this == UPDATED || this == DELETED;
    }

    /**
     * Check if this status indicates an error.
     */
    public boolean isError() {
        return this == FAILED;
    }

    /**
     * Check if this status indicates operation is in progress.
     */
    public boolean isInProgress() {
        return this == PENDING || this == PUBLISHING;
    }
}
