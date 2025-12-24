package com.growlyt.module.onboarding.entity;

/**
 * Onboarding wizard steps.
 */
public enum OnboardingStepType {
    WELCOME,
    BUSINESS_INFO,
    BUSINESS_PROFILE,
    PERSONAS,
    AUDIT,
    ROI,
    GOALS,
    COMPLETE;

    /**
     * Get the next step in the sequence.
     */
    public OnboardingStepType next() {
        OnboardingStepType[] values = values();
        int nextIndex = this.ordinal() + 1;
        if (nextIndex >= values.length) {
            return COMPLETE;
        }
        return values[nextIndex];
    }

    /**
     * Get the previous step in the sequence.
     */
    public OnboardingStepType previous() {
        int prevIndex = this.ordinal() - 1;
        if (prevIndex < 0) {
            return WELCOME;
        }
        return values()[prevIndex];
    }

    /**
     * Check if this step is optional.
     */
    public boolean isOptional() {
        return this == AUDIT;
    }

    /**
     * Get step number (1-based).
     */
    public int getStepNumber() {
        return this.ordinal() + 1;
    }

    /**
     * Get total number of steps.
     */
    public static int getTotalSteps() {
        return values().length;
    }
}
