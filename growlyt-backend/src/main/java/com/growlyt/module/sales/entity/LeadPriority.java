package com.growlyt.module.sales.entity;

/**
 * Priority level for sales leads.
 */
public enum LeadPriority {
    HOT("Hot", "High score, ready to buy", 80, 100),
    WARM("Warm", "Good score, needs nurturing", 50, 79),
    COLD("Cold", "Low score, long-term nurture", 0, 49);

    private final String displayName;
    private final String description;
    private final int minScore;
    private final int maxScore;

    LeadPriority(String displayName, String description, int minScore, int maxScore) {
        this.displayName = displayName;
        this.description = description;
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public static LeadPriority fromScore(int score) {
        if (score >= 80) {
            return HOT;
        } else if (score >= 50) {
            return WARM;
        } else {
            return COLD;
        }
    }
}
