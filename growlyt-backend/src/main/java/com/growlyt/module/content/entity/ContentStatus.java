package com.growlyt.module.content.entity;

/**
 * Status of content through its lifecycle.
 */
public enum ContentStatus {
    IDEA,       // Initial concept stage
    BRIEF,      // Content brief created
    DRAFT,      // Being written/edited
    REVIEW,     // Under review
    SCHEDULED,  // Approved and scheduled for publishing
    PUBLISHED,  // Live on the website
    ARCHIVED    // No longer active
}
