package com.growlyt.module.video.entity;

/**
 * Type of AI video provider.
 */
public enum ProviderType {
    AVATAR("Avatar/talking head generation"),
    TTS("Text-to-speech synthesis"),
    STT("Speech-to-text transcription"),
    LLM("Language model for script generation"),
    LIPSYNC("Lip synchronization"),
    VIDEO_COMPOSITION("Video composition and rendering");

    private final String description;

    ProviderType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
