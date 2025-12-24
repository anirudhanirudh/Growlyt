package com.growlyt.module.website.entity;

/**
 * Status of a website page.
 */
public enum PageStatus {
    /**
     * Page is in draft mode, not yet published.
     */
    DRAFT,

    /**
     * Page is published and live.
     */
    PUBLISHED,

    /**
     * Page is archived and no longer accessible.
     */
    ARCHIVED
}
