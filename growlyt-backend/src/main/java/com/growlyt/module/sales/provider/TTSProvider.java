package com.growlyt.module.sales.provider;

import java.util.List;
import java.util.Map;

/**
 * Interface for Text-to-Speech providers.
 * Supports Chatterbox (95/100), Orpheus (93/100), ElevenLabs, and others.
 */
public interface TTSProvider {

    /**
     * Provider code (e.g., CHATTERBOX, ORPHEUS, ELEVENLABS)
     */
    String getProviderCode();

    /**
     * Quality score (0-100)
     */
    int getQualityScore();

    /**
     * Typical latency in milliseconds
     */
    int getLatencyMs();

    /**
     * Whether this provider supports streaming audio
     */
    boolean supportsStreaming();

    /**
     * Whether this provider supports voice cloning
     */
    boolean supportsVoiceCloning();

    /**
     * Whether this provider supports emotion control tags
     */
    boolean supportsEmotionControl();

    /**
     * Synthesize text to audio
     */
    TTSResult synthesize(TTSRequest request);

    /**
     * Synthesize text to audio with streaming
     */
    default TTSStreamResult synthesizeStream(TTSRequest request) {
        throw new UnsupportedOperationException("Streaming not supported by this provider");
    }

    /**
     * Clone a voice from audio sample
     */
    default VoiceCloneResult cloneVoice(VoiceCloneRequest request) {
        throw new UnsupportedOperationException("Voice cloning not supported by this provider");
    }

    /**
     * List available voices
     */
    List<VoiceInfo> listVoices();

    /**
     * Test connectivity to the provider
     */
    boolean testConnection();

    // Request/Response records

    record TTSRequest(
            String text,
            String voiceId,
            String emotion,
            Double speed,
            Double pitch,
            String outputFormat,
            Map<String, Object> additionalParams
    ) {
        public TTSRequest(String text, String voiceId) {
            this(text, voiceId, null, null, null, "mp3", Map.of());
        }
    }

    record TTSResult(
            String audioUrl,
            byte[] audioData,
            String format,
            double durationSeconds,
            int characterCount,
            double costEstimate
    ) {}

    record TTSStreamResult(
            String streamUrl,
            String sessionId
    ) {}

    record VoiceCloneRequest(
            String name,
            String audioUrl,
            byte[] audioData,
            Map<String, Object> options
    ) {}

    record VoiceCloneResult(
            String voiceId,
            String name,
            String status,
            int qualityScore
    ) {}

    record VoiceInfo(
            String voiceId,
            String name,
            String gender,
            String language,
            String accent,
            String previewUrl,
            boolean isCloned,
            Map<String, Object> metadata
    ) {}

    record VoiceOption(
            String voiceId,
            String name,
            String gender,
            String language,
            String accent,
            String providerCode,
            String previewUrl,
            int qualityScore,
            boolean supportsStreaming,
            boolean supportsEmotions
    ) {}
}
