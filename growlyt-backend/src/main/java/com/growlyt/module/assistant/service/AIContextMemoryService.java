package com.growlyt.module.assistant.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.AssistantContext;
import com.growlyt.module.assistant.repository.AssistantContextRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for AI context memory functionality.
 * Maintains and utilizes business context for personalized responses.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIContextMemoryService {

    private final AssistantContextRepository contextRepository;
    private final AssistantMapper mapper;

    // Context type constants
    public static final String CONTEXT_TYPE_BUSINESS_INFO = "business_info";
    public static final String CONTEXT_TYPE_PREFERENCE = "preference";
    public static final String CONTEXT_TYPE_DECISION = "decision";
    public static final String CONTEXT_TYPE_OUTCOME = "outcome";

    // Context source constants
    public static final String SOURCE_USER_STATED = "user_stated";
    public static final String SOURCE_INFERRED = "inferred";
    public static final String SOURCE_FEEDBACK = "feedback";

    /**
     * Get all active context for an organization.
     */
    public List<ContextResponse> getActiveContext(UUID organizationId) {
        List<AssistantContext> contexts = contextRepository.findActiveContext(organizationId, Instant.now());
        return mapper.toContextResponseList(contexts);
    }

    /**
     * Get context by type.
     */
    public List<ContextResponse> getContextByType(UUID organizationId, String contextType) {
        List<AssistantContext> contexts = contextRepository.findByType(organizationId, contextType, Instant.now());
        return mapper.toContextResponseList(contexts);
    }

    /**
     * Get business info context.
     */
    public List<ContextResponse> getBusinessInfo(UUID organizationId) {
        List<AssistantContext> contexts = contextRepository.findBusinessInfo(organizationId);
        return mapper.toContextResponseList(contexts);
    }

    /**
     * Add or update context.
     */
    @Transactional
    public ContextResponse addContext(UUID organizationId, ContextRequest request) {
        return addContext(organizationId, request.getContextType(), request.getContextKey(),
                request.getContextValue(), SOURCE_USER_STATED, request.getExpiresAt());
    }

    /**
     * Add or update context with full parameters.
     */
    @Transactional
    public ContextResponse addContext(UUID organizationId, String contextType, String contextKey,
                                       String contextValue, String source, Instant expiresAt) {
        // Check if context already exists
        Optional<AssistantContext> existing = contextRepository
                .findByOrganizationIdAndContextTypeAndContextKey(organizationId, contextType, contextKey);

        AssistantContext context;
        if (existing.isPresent()) {
            context = existing.get();
            context.setContextValue(contextValue);
            context.setSource(source);
            context.setIsActive(true);
            if (expiresAt != null) {
                context.setExpiresAt(expiresAt);
            }
            // Increase confidence for user-stated context
            if (SOURCE_USER_STATED.equals(source)) {
                context.setConfidence(BigDecimal.ONE);
            }
        } else {
            BigDecimal confidence = SOURCE_USER_STATED.equals(source)
                    ? BigDecimal.ONE
                    : new BigDecimal("0.75");

            context = AssistantContext.builder()
                    .organizationId(organizationId)
                    .contextType(contextType)
                    .contextKey(contextKey)
                    .contextValue(contextValue)
                    .source(source)
                    .confidence(confidence)
                    .expiresAt(expiresAt)
                    .build();
        }

        context = contextRepository.save(context);
        return mapper.toContextResponse(context);
    }

    /**
     * Add inferred context with confidence score.
     */
    @Transactional
    public ContextResponse addInferredContext(UUID organizationId, String contextType, String contextKey,
                                               String contextValue, double confidence, UUID conversationId) {
        Optional<AssistantContext> existing = contextRepository
                .findByOrganizationIdAndContextTypeAndContextKey(organizationId, contextType, contextKey);

        AssistantContext context;
        if (existing.isPresent()) {
            context = existing.get();
            // Only update if new confidence is higher
            if (confidence > context.getConfidence().doubleValue()) {
                context.setContextValue(contextValue);
                context.setConfidence(BigDecimal.valueOf(confidence));
                context.setRelatedConversationId(conversationId);
            }
        } else {
            context = AssistantContext.builder()
                    .organizationId(organizationId)
                    .contextType(contextType)
                    .contextKey(contextKey)
                    .contextValue(contextValue)
                    .source(SOURCE_INFERRED)
                    .confidence(BigDecimal.valueOf(confidence))
                    .relatedConversationId(conversationId)
                    .build();
        }

        context = contextRepository.save(context);
        return mapper.toContextResponse(context);
    }

    /**
     * Update context from feedback.
     */
    @Transactional
    public void updateContextFromFeedback(UUID organizationId, String contextKey, String correction) {
        // Find existing context
        List<AssistantContext> contexts = contextRepository.findActiveContext(organizationId, Instant.now());

        for (AssistantContext context : contexts) {
            if (context.getContextKey().equals(contextKey)) {
                context.setContextValue(correction);
                context.setSource(SOURCE_FEEDBACK);
                context.setConfidence(BigDecimal.ONE); // Full confidence from user correction
                contextRepository.save(context);
                break;
            }
        }

        // If no existing context, create new one
        addContext(organizationId, CONTEXT_TYPE_PREFERENCE, contextKey, correction,
                SOURCE_FEEDBACK, null);
    }

    /**
     * Delete context entry.
     */
    @Transactional
    public void deleteContext(UUID organizationId, UUID contextId) {
        AssistantContext context = contextRepository.findById(contextId)
                .filter(c -> c.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Context not found"));

        contextRepository.delete(context);
    }

    /**
     * Deactivate context entry.
     */
    @Transactional
    public void deactivateContext(UUID organizationId, UUID contextId) {
        AssistantContext context = contextRepository.findById(contextId)
                .filter(c -> c.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Context not found"));

        context.setIsActive(false);
        contextRepository.save(context);
    }

    /**
     * Build context string for AI prompt.
     */
    public String getContextForPrompt(UUID organizationId) {
        List<AssistantContext> contexts = contextRepository.findActiveContext(organizationId, Instant.now());

        if (contexts.isEmpty()) {
            return "";
        }

        // Group by type
        Map<String, List<AssistantContext>> grouped = contexts.stream()
                .collect(Collectors.groupingBy(AssistantContext::getContextType));

        StringBuilder prompt = new StringBuilder();

        // Business info
        if (grouped.containsKey(CONTEXT_TYPE_BUSINESS_INFO)) {
            prompt.append("Business Information:\n");
            for (AssistantContext ctx : grouped.get(CONTEXT_TYPE_BUSINESS_INFO)) {
                prompt.append("- ").append(ctx.getContextKey()).append(": ").append(ctx.getContextValue()).append("\n");
            }
            prompt.append("\n");
        }

        // Preferences
        if (grouped.containsKey(CONTEXT_TYPE_PREFERENCE)) {
            prompt.append("User Preferences:\n");
            for (AssistantContext ctx : grouped.get(CONTEXT_TYPE_PREFERENCE)) {
                prompt.append("- ").append(ctx.getContextKey()).append(": ").append(ctx.getContextValue()).append("\n");
            }
            prompt.append("\n");
        }

        // Recent decisions
        if (grouped.containsKey(CONTEXT_TYPE_DECISION)) {
            List<AssistantContext> decisions = grouped.get(CONTEXT_TYPE_DECISION);
            // Only include recent decisions (last 5)
            List<AssistantContext> recentDecisions = decisions.stream()
                    .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                    .limit(5)
                    .toList();

            prompt.append("Recent Decisions:\n");
            for (AssistantContext ctx : recentDecisions) {
                prompt.append("- ").append(ctx.getContextKey()).append(": ").append(ctx.getContextValue()).append("\n");
            }
            prompt.append("\n");
        }

        // Outcomes (for learning)
        if (grouped.containsKey(CONTEXT_TYPE_OUTCOME)) {
            List<AssistantContext> outcomes = grouped.get(CONTEXT_TYPE_OUTCOME);
            // Only include recent outcomes (last 3)
            List<AssistantContext> recentOutcomes = outcomes.stream()
                    .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                    .limit(3)
                    .toList();

            prompt.append("Past Outcomes (for reference):\n");
            for (AssistantContext ctx : recentOutcomes) {
                prompt.append("- ").append(ctx.getContextKey()).append(": ").append(ctx.getContextValue()).append("\n");
            }
        }

        return prompt.toString();
    }

    /**
     * Count active context entries.
     */
    public long countActiveContext(UUID organizationId) {
        return contextRepository.countActiveContext(organizationId, Instant.now());
    }

    /**
     * Initialize default business context from onboarding.
     */
    @Transactional
    public void initializeFromOnboarding(UUID organizationId, Map<String, String> businessInfo) {
        for (Map.Entry<String, String> entry : businessInfo.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isBlank()) {
                addContext(organizationId, CONTEXT_TYPE_BUSINESS_INFO, entry.getKey(),
                        entry.getValue(), SOURCE_USER_STATED, null);
            }
        }
    }

    /**
     * Extract and store context from conversation.
     */
    @Transactional
    public void extractContextFromConversation(UUID organizationId, UUID conversationId,
                                                String userMessage, String assistantResponse) {
        // Simple pattern matching for context extraction
        String lowerMessage = userMessage.toLowerCase();

        // Extract industry mentions
        if (lowerMessage.contains("we are") || lowerMessage.contains("our business") ||
                lowerMessage.contains("we specialize")) {
            addInferredContext(organizationId, CONTEXT_TYPE_BUSINESS_INFO,
                    "business_description", userMessage, 0.7, conversationId);
        }

        // Extract preferences
        if (lowerMessage.contains("i prefer") || lowerMessage.contains("we prefer") ||
                lowerMessage.contains("i like") || lowerMessage.contains("i want")) {
            String preference = extractPreference(userMessage);
            if (preference != null) {
                addInferredContext(organizationId, CONTEXT_TYPE_PREFERENCE,
                        "stated_preference", preference, 0.8, conversationId);
            }
        }

        // Extract focus areas
        if (lowerMessage.contains("focus on") || lowerMessage.contains("priority") ||
                lowerMessage.contains("important to us")) {
            addInferredContext(organizationId, CONTEXT_TYPE_PREFERENCE,
                    "focus_area", userMessage, 0.75, conversationId);
        }
    }

    /**
     * Record a decision made in conversation.
     */
    @Transactional
    public void recordDecision(UUID organizationId, UUID conversationId,
                                String decisionType, String decision) {
        String key = decisionType + "_" + Instant.now().toEpochMilli();
        addContext(organizationId, CONTEXT_TYPE_DECISION, key, decision,
                SOURCE_USER_STATED, Instant.now().plusSeconds(86400 * 30)); // 30 days expiry
    }

    /**
     * Record an outcome for learning.
     */
    @Transactional
    public void recordOutcome(UUID organizationId, String actionType, String outcome,
                               boolean successful) {
        String key = actionType + "_outcome_" + Instant.now().toEpochMilli();
        String value = (successful ? "SUCCESS: " : "FAILED: ") + outcome;
        addContext(organizationId, CONTEXT_TYPE_OUTCOME, key, value,
                SOURCE_INFERRED, Instant.now().plusSeconds(86400 * 90)); // 90 days expiry
    }

    /**
     * Cleanup expired context (scheduled job).
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour
    @Transactional
    public void cleanupExpiredContext() {
        int deactivated = contextRepository.deactivateExpiredContext(Instant.now());
        if (deactivated > 0) {
            log.info("Deactivated {} expired context entries", deactivated);
        }
    }

    // ============================================
    // Private Helper Methods
    // ============================================

    private String extractPreference(String message) {
        // Simple extraction - in production, use NLP
        String[] words = message.split("\\s+");
        StringBuilder preference = new StringBuilder();
        boolean capture = false;

        for (String word : words) {
            String lower = word.toLowerCase();
            if (lower.contains("prefer") || lower.contains("like") || lower.contains("want")) {
                capture = true;
                continue;
            }
            if (capture) {
                if (word.length() > 2) {
                    preference.append(word).append(" ");
                }
            }
        }

        String result = preference.toString().trim();
        return result.isEmpty() ? null : result;
    }
}
