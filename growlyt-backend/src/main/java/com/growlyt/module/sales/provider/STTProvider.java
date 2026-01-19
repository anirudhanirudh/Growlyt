package com.growlyt.module.sales.provider;

import java.util.List;
import java.util.Map;

/**
 * Interface for Speech-to-Text providers.
 * Supports Whisper MLX (local), Deepgram, and others.
 */
public interface STTProvider {

    /**
     * Provider code (e.g., WHISPER_MLX, DEEPGRAM, ASSEMBLY_AI)
     */
    String getProviderCode();

    /**
     * Accuracy score (0-100)
     */
    int getAccuracyScore();

    /**
     * Typical latency in milliseconds
     */
    int getLatencyMs();

    /**
     * Whether this provider supports real-time streaming transcription
     */
    boolean supportsStreaming();

    /**
     * Whether this provider supports speaker diarization
     */
    boolean supportsDiarization();

    /**
     * Transcribe audio file
     */
    TranscriptionResult transcribe(TranscriptionRequest request);

    /**
     * Start real-time streaming transcription
     */
    default StreamingSession startStreamingSession(StreamingConfig config) {
        throw new UnsupportedOperationException("Streaming not supported by this provider");
    }

    /**
     * Test connectivity to the provider
     */
    boolean testConnection();

    // Request/Response records

    record TranscriptionRequest(
            String audioUrl,
            byte[] audioData,
            String language,
            boolean enableDiarization,
            boolean enablePunctuation,
            Map<String, Object> additionalParams
    ) {
        public TranscriptionRequest(String audioUrl) {
            this(audioUrl, null, "en", false, true, Map.of());
        }
    }

    record TranscriptionResult(
            String text,
            List<TranscriptSegment> segments,
            String language,
            double durationSeconds,
            double confidence,
            double costEstimate
    ) {}

    record TranscriptSegment(
            String speaker,
            String text,
            double startTime,
            double endTime,
            double confidence
    ) {}

    record StreamingConfig(
            String language,
            boolean enableDiarization,
            boolean enableInterimResults,
            String callbackUrl
    ) {}

    record StreamingSession(
            String sessionId,
            String websocketUrl
    ) {}
}
