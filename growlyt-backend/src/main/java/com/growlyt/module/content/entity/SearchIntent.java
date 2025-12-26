package com.growlyt.module.content.entity;

/**
 * Search intent classification for keywords.
 */
public enum SearchIntent {
    INFORMATIONAL,  // User wants to learn/understand something
    COMMERCIAL,     // User is researching before purchase
    TRANSACTIONAL,  // User is ready to buy/take action
    NAVIGATIONAL    // User is looking for a specific website/page
}
