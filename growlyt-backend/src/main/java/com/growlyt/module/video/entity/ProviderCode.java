package com.growlyt.module.video.entity;

/**
 * Supported provider codes for AI video generation.
 */
public enum ProviderCode {
    // TTS Providers
    CHATTERBOX(ProviderType.TTS, ProviderTier.LOCAL_DEV, 95, "Chatterbox Turbo - MIT license, Apple Silicon optimized"),
    ORPHEUS(ProviderType.TTS, ProviderTier.LOCAL_DEV, 93, "Orpheus TTS - 100ms latency, streaming"),
    FISH_AUDIO(ProviderType.TTS, ProviderTier.LOCAL_DEV, 96, "Fish Audio S1 - #1 TTS-Arena"),
    EDGE_TTS(ProviderType.TTS, ProviderTier.FREE_CLOUD, 75, "Microsoft Edge TTS - Free, many languages"),
    ELEVENLABS(ProviderType.TTS, ProviderTier.PAY_PER_USE, 95, "ElevenLabs - Premium voice cloning"),
    OPENAI_TTS(ProviderType.TTS, ProviderTier.PAY_PER_USE, 88, "OpenAI TTS - Simple integration"),

    // Avatar Providers
    HALLO3(ProviderType.AVATAR, ProviderTier.FREE_CLOUD, 90, "Hallo3 - CVPR 2025, best quality"),
    HUNYUANVIDEO(ProviderType.AVATAR, ProviderTier.FREE_CLOUD, 88, "HunyuanVideo-Avatar - Tencent"),
    LIVEPORTRAIT(ProviderType.AVATAR, ProviderTier.FREE_CLOUD, 85, "LivePortrait - Fast, 30+ FPS"),
    SADTALKER(ProviderType.AVATAR, ProviderTier.FREE_CLOUD, 70, "SadTalker - Easy fallback"),
    HEYGEN(ProviderType.AVATAR, ProviderTier.PAY_PER_USE, 98, "HeyGen Avatar IV - Industry leading"),
    SYNTHESIA(ProviderType.AVATAR, ProviderTier.PAY_PER_USE, 95, "Synthesia Express-2 - Enterprise grade"),
    DID(ProviderType.AVATAR, ProviderTier.PAY_PER_USE, 96, "D-ID - Hyper-realistic from photo"),
    VIDNOZ(ProviderType.AVATAR, ProviderTier.FREE_CLOUD, 82, "Vidnoz - 100% free, 1900+ avatars"),
    A2E(ProviderType.AVATAR, ProviderTier.FREE_CLOUD, 78, "A2E - Unlimited free"),

    // STT Providers
    WHISPER_MLX(ProviderType.STT, ProviderTier.LOCAL_DEV, 95, "Whisper MLX - Apple Silicon"),
    HF_WHISPER(ProviderType.STT, ProviderTier.FREE_CLOUD, 95, "HuggingFace Whisper - Free"),
    DEEPGRAM(ProviderType.STT, ProviderTier.PAY_PER_USE, 96, "Deepgram - Real-time"),

    // LLM Providers
    GROQ(ProviderType.LLM, ProviderTier.FREE_CLOUD, 90, "Groq - Ultra-fast inference"),
    OLLAMA(ProviderType.LLM, ProviderTier.LOCAL_DEV, 85, "Ollama - Local models"),
    ANTHROPIC(ProviderType.LLM, ProviderTier.PAY_PER_USE, 98, "Claude - High quality scripts"),

    // Lip-Sync Providers
    SYNC_SO(ProviderType.LIPSYNC, ProviderTier.PAY_PER_USE, 98, "Sync.so - Natural lip-sync, 4K"),
    WAV2LIP(ProviderType.LIPSYNC, ProviderTier.SELF_HOSTED, 88, "Wav2Lip - Self-hosted"),
    MUSETALK(ProviderType.LIPSYNC, ProviderTier.SELF_HOSTED, 86, "MuseTalk - Real-time 30+ FPS");

    private final ProviderType type;
    private final ProviderTier tier;
    private final int qualityScore;
    private final String description;

    ProviderCode(ProviderType type, ProviderTier tier, int qualityScore, String description) {
        this.type = type;
        this.tier = tier;
        this.qualityScore = qualityScore;
        this.description = description;
    }

    public ProviderType getType() {
        return type;
    }

    public ProviderTier getTier() {
        return tier;
    }

    public int getQualityScore() {
        return qualityScore;
    }

    public String getDescription() {
        return description;
    }
}
