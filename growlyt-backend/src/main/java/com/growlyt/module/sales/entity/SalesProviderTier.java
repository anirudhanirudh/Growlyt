package com.growlyt.module.sales.entity;

/**
 * Provider tier indicating cost and capability level for sales AI.
 * Aligned with MOD-18 Video Engine for shared voice stack.
 */
public enum SalesProviderTier {
    LOCAL_DEV("Local Development", "Mac M3 Pro with Chatterbox TTS, Whisper MLX, Groq LLM - $0 cost", 0, 95),
    FREE("Free Cloud", "Groq FREE tier, HuggingFace Spaces - $0 cost", 0, 92),
    FREE_CLOUD("Free Cloud Fallback", "Colab, Kaggle - rate limited", 0, 85),
    PAY_PER_USE("Pay Per Use", "ElevenLabs, Deepgram, OpenAI - usage based pricing", -1, 95),
    SELF_HOSTED("Self-Hosted", "RTX 4090 with local models - fixed cost", 0, 95);

    private final String displayName;
    private final String description;
    private final int baseCostPerMinute; // -1 means varies by provider
    private final int typicalQuality;

    SalesProviderTier(String displayName, String description, int baseCostPerMinute, int typicalQuality) {
        this.displayName = displayName;
        this.description = description;
        this.baseCostPerMinute = baseCostPerMinute;
        this.typicalQuality = typicalQuality;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getBaseCostPerMinute() {
        return baseCostPerMinute;
    }

    public int getTypicalQuality() {
        return typicalQuality;
    }

    public boolean isFree() {
        return this == LOCAL_DEV || this == FREE || this == FREE_CLOUD || this == SELF_HOSTED;
    }
}
