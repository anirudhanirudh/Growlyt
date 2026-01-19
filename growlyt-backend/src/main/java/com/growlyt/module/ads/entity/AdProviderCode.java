package com.growlyt.module.ads.entity;

/**
 * Provider codes for AI ad generation services.
 */
public enum AdProviderCode {
    // LLM Providers
    GROQ("Groq", AdProviderType.AD_COPY_LLM, true),
    TOGETHER_AI("Together AI", AdProviderType.AD_COPY_LLM, true),
    OPENAI("OpenAI", AdProviderType.AD_COPY_LLM, false),

    // Image Providers
    POLLINATIONS("Pollinations", AdProviderType.AD_IMAGE, true),
    TOGETHER_AI_IMAGE("Together AI Image", AdProviderType.AD_IMAGE, true),
    HUGGINGFACE_SDXL("HuggingFace SDXL", AdProviderType.AD_IMAGE, true),
    IDEOGRAM("Ideogram", AdProviderType.AD_IMAGE, false),

    // Video Provider (Routes to MOD-18)
    MOD18_VIDEO("MOD-18 Video Engine", AdProviderType.AD_VIDEO, true);

    private final String displayName;
    private final AdProviderType type;
    private final boolean isFree;

    AdProviderCode(String displayName, AdProviderType type, boolean isFree) {
        this.displayName = displayName;
        this.type = type;
        this.isFree = isFree;
    }

    public String getDisplayName() {
        return displayName;
    }

    public AdProviderType getType() {
        return type;
    }

    public boolean isFree() {
        return isFree;
    }
}
