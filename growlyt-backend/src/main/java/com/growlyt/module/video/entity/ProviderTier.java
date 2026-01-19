package com.growlyt.module.video.entity;

/**
 * Provider tier indicating cost and capability level.
 */
public enum ProviderTier {
    LOCAL_DEV("Local development", "Mac M3 Pro with Chatterbox TTS, Whisper MLX, Groq LLM", 0, 95),
    FREE_CLOUD("Free cloud", "HuggingFace Spaces, Colab, Kaggle", 0, 85),
    PAY_PER_USE("Pay per use", "ElevenLabs, Replicate, Deepgram, HeyGen", -1, 95),
    SELF_HOSTED("Self-hosted", "RTX 4090 with local models", 0, 90);

    private final String displayName;
    private final String description;
    private final int baseCostPerMinute; // -1 means varies by provider
    private final int typicalQuality;

    ProviderTier(String displayName, String description, int baseCostPerMinute, int typicalQuality) {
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
        return this == LOCAL_DEV || this == FREE_CLOUD || this == SELF_HOSTED;
    }
}
