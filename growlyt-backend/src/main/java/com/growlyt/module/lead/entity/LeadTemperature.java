package com.growlyt.module.lead.entity;

/**
 * Lead temperature based on score.
 * HOT: score >= 80
 * WARM: score >= 50 AND score < 80
 * COLD: score < 50
 */
public enum LeadTemperature {
    HOT,
    WARM,
    COLD;

    /**
     * Calculate temperature from score.
     */
    public static LeadTemperature fromScore(int score) {
        if (score >= 80) {
            return HOT;
        } else if (score >= 50) {
            return WARM;
        } else {
            return COLD;
        }
    }
}
