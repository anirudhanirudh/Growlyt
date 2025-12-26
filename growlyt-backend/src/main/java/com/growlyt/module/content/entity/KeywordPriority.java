package com.growlyt.module.content.entity;

/**
 * Priority classification for keywords based on strategic value.
 */
public enum KeywordPriority {
    QUICK_WIN,        // Low difficulty, high intent - easy to rank
    AUTHORITY_BUILDER, // Higher difficulty but builds topical authority
    LONG_TERM,        // Valuable but requires sustained effort
    MONITOR           // Track but don't actively target yet
}
