package com.growlyt.module.competitor.entity;

/**
 * Context where a link appears on a page.
 * Maps to PostgreSQL enum type 'link_context'.
 */
public enum LinkContext {
    BODY,
    NAVIGATION,
    FOOTER,
    SIDEBAR,
    HEADER,
    AUTHOR
}
