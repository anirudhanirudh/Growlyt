package com.growlyt.module.sales.provider;

import java.util.List;
import java.util.Map;

/**
 * Interface for Conversation AI providers.
 * Supports Groq (FREE), OpenAI, and self-hosted Ollama.
 */
public interface ConversationProvider {

    /**
     * Provider code (e.g., GROQ, OPENAI, OLLAMA)
     */
    String getProviderCode();

    /**
     * Quality score (0-100) for sales conversations
     */
    int getQualityScore();

    /**
     * Typical latency in milliseconds
     */
    int getLatencyMs();

    /**
     * Rate limit (requests per minute)
     */
    int getRateLimitPerMinute();

    /**
     * Generate a response for a sales conversation
     */
    ConversationResponse generateResponse(ConversationRequest request);

    /**
     * Generate an email based on context
     */
    EmailGenerationResponse generateEmail(EmailGenerationRequest request);

    /**
     * Generate a sales script
     */
    ScriptGenerationResponse generateScript(ScriptGenerationRequest request);

    /**
     * Analyze a call transcript
     */
    CallAnalysisResponse analyzeCall(CallAnalysisRequest request);

    /**
     * Test connectivity to the provider
     */
    boolean testConnection();

    // Request/Response records

    record ConversationRequest(
            String leadContext,
            String scriptContext,
            List<ConversationTurn> history,
            String currentInput,
            String objective,
            Map<String, Object> additionalParams
    ) {}

    record ConversationTurn(
            String speaker,
            String text,
            double timestamp
    ) {}

    record ConversationResponse(
            String text,
            String emotion,
            String detectedObjection,
            String suggestedAction,
            double confidence,
            double costEstimate
    ) {}

    record EmailGenerationRequest(
            String leadContext,
            String purpose,
            String previousInteraction,
            String tone,
            Map<String, Object> personalizationData
    ) {}

    record EmailGenerationResponse(
            String subject,
            String body,
            List<String> usedFields,
            String sentiment
    ) {}

    record ScriptGenerationRequest(
            String businessContext,
            String targetAudience,
            List<String> valueProps,
            List<String> competitors,
            String scriptType,
            String tone,
            int maxDurationSeconds
    ) {}

    record ScriptGenerationResponse(
            List<Map<String, Object>> openingLines,
            List<String> discoveryQuestions,
            List<Map<String, Object>> valuePropositions,
            Map<String, List<String>> objectionHandlers,
            List<String> closingLines,
            String voicemailScript
    ) {}

    record CallAnalysisRequest(
            String transcript,
            List<TranscriptSegment> segments,
            String scriptContext
    ) {}

    record TranscriptSegment(
            String speaker,
            String text,
            double startTime,
            double endTime
    ) {}

    record CallAnalysisResponse(
            double sentimentScore,
            double talkRatio,
            List<String> objectionsRaised,
            boolean objectionsHandled,
            List<KeyMoment> keyMoments,
            int qualificationScore,
            String nextBestAction,
            String summary
    ) {}

    record KeyMoment(
            int timeSeconds,
            String type,
            String text
    ) {}
}
