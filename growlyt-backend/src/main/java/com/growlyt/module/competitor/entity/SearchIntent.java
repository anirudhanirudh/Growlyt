package com.growlyt.module.competitor.entity;

/**
 * Search intent classification for content.
 * Maps to PostgreSQL enum type 'search_intent'.
 */
public enum SearchIntent {
    INFORMATIONAL,
    COMMERCIAL,
    TRANSACTIONAL,
    NAVIGATIONAL
}
