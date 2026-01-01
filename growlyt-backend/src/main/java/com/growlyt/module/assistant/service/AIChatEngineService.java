package com.growlyt.module.assistant.service;

import com.growlyt.common.exception.RateLimitExceededException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.*;
import com.growlyt.module.assistant.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service for AI chat engine functionality.
 * Handles chat message processing, streaming responses, and conversation management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIChatEngineService {

    private final AssistantConversationRepository conversationRepository;
    private final AssistantMessageRepository messageRepository;
    private final AssistantTokenUsageRepository tokenUsageRepository;
    private final AssistantPreferencesRepository preferencesRepository;
    private final AIContextMemoryService contextMemoryService;
    private final AIFunctionCallingService functionCallingService;
    private final AssistantMapper mapper;
    private final RestTemplate restTemplate;

    @Value("${ai.anthropic.api-key:}")
    private String anthropicApiKey;

    @Value("${ai.anthropic.model:claude-3-5-sonnet-20241022}")
    private String anthropicModel;

    @Value("${ai.openai.api-key:}")
    private String openaiApiKey;

    @Value("${ai.openai.model:gpt-4-turbo-preview}")
    private String openaiModel;

    private static final int MAX_MESSAGES_PER_HOUR = 100;
    private static final int CONTEXT_MESSAGE_LIMIT = 10;
    private static final ExecutorService streamExecutor = Executors.newCachedThreadPool();

    /**
     * Process a chat message and return a streaming response.
     */
    public SseEmitter processMessageStreaming(UUID organizationId, UUID userId, ChatRequest request) {
        SseEmitter emitter = new SseEmitter(120000L); // 2 minute timeout

        streamExecutor.execute(() -> {
            try {
                // Check rate limit
                checkRateLimit(userId);

                // Get or create conversation
                AssistantConversation conversation = getOrCreateConversation(
                        organizationId, userId, request.getConversationId());

                // Save user message
                AssistantMessage userMessage = saveUserMessage(conversation.getId(), request.getMessage());

                // Get conversation context
                List<AssistantMessage> contextMessages = getContextMessages(conversation.getId());

                // Get business context
                String businessContext = contextMemoryService.getContextForPrompt(organizationId);

                // Get user preferences
                AssistantPreferences preferences = getOrCreatePreferences(userId, organizationId);

                // Build system prompt
                String systemPrompt = buildSystemPrompt(businessContext, preferences);

                // Stream response from AI
                long startTime = System.currentTimeMillis();
                StringBuilder fullResponse = new StringBuilder();

                // Send start event
                emitter.send(SseEmitter.event()
                        .name("start")
                        .data(Map.of(
                                "conversationId", conversation.getId(),
                                "messageId", userMessage.getId()
                        )));

                // Call AI and stream response
                streamAIResponse(systemPrompt, contextMessages, request.getMessage(), emitter, fullResponse);

                long responseTime = System.currentTimeMillis() - startTime;

                // Save assistant message
                AssistantMessage assistantMessage = saveAssistantMessage(
                        conversation.getId(),
                        fullResponse.toString(),
                        anthropicModel,
                        estimateTokens(fullResponse.toString()),
                        (int) responseTime
                );

                // Update token usage
                updateTokenUsage(organizationId, userId, anthropicModel,
                        estimateTokens(request.getMessage()),
                        estimateTokens(fullResponse.toString()));

                // Check for function calls in response
                ChatResponse.PendingAction pendingAction = functionCallingService.parseAndCreateAction(
                        organizationId, conversation.getId(), assistantMessage.getId(), fullResponse.toString());

                // Send complete event
                Map<String, Object> completeData = new HashMap<>();
                completeData.put("conversationId", conversation.getId());
                completeData.put("messageId", assistantMessage.getId());
                completeData.put("tokensUsed", assistantMessage.getTokensUsed());
                completeData.put("responseTimeMs", responseTime);
                if (pendingAction != null) {
                    completeData.put("pendingAction", pendingAction);
                }

                emitter.send(SseEmitter.event()
                        .name("complete")
                        .data(completeData));

                emitter.complete();

            } catch (RateLimitExceededException e) {
                sendError(emitter, "RATE_LIMIT_EXCEEDED", e.getMessage());
            } catch (Exception e) {
                log.error("Error processing chat message", e);
                sendError(emitter, "PROCESSING_ERROR", "Failed to process message: " + e.getMessage());
            }
        });

        emitter.onCompletion(() -> log.debug("SSE stream completed"));
        emitter.onTimeout(() -> {
            log.warn("SSE stream timed out");
            emitter.complete();
        });
        emitter.onError(e -> log.error("SSE stream error", e));

        return emitter;
    }

    /**
     * Process a chat message and return a complete response (non-streaming).
     */
    @Transactional
    public ChatResponse processMessage(UUID organizationId, UUID userId, ChatRequest request) {
        // Check rate limit
        checkRateLimit(userId);

        // Get or create conversation
        AssistantConversation conversation = getOrCreateConversation(
                organizationId, userId, request.getConversationId());

        // Save user message
        AssistantMessage userMessage = saveUserMessage(conversation.getId(), request.getMessage());

        // Get conversation context
        List<AssistantMessage> contextMessages = getContextMessages(conversation.getId());

        // Get business context
        String businessContext = contextMemoryService.getContextForPrompt(organizationId);

        // Get user preferences
        AssistantPreferences preferences = getOrCreatePreferences(userId, organizationId);

        // Build system prompt
        String systemPrompt = buildSystemPrompt(businessContext, preferences);

        // Call AI
        long startTime = System.currentTimeMillis();
        String aiResponse = callAI(systemPrompt, contextMessages, request.getMessage());
        long responseTime = System.currentTimeMillis() - startTime;

        // Save assistant message
        int tokens = estimateTokens(aiResponse);
        AssistantMessage assistantMessage = saveAssistantMessage(
                conversation.getId(), aiResponse, anthropicModel, tokens, (int) responseTime);

        // Update token usage
        updateTokenUsage(organizationId, userId, anthropicModel,
                estimateTokens(request.getMessage()), tokens);

        // Check for function calls
        ChatResponse.PendingAction pendingAction = functionCallingService.parseAndCreateAction(
                organizationId, conversation.getId(), assistantMessage.getId(), aiResponse);

        // Build response
        return ChatResponse.builder()
                .conversationId(conversation.getId())
                .messageId(assistantMessage.getId())
                .response(ChatResponse.ResponseContent.builder()
                        .content(aiResponse)
                        .contentType("text")
                        .build())
                .pendingAction(pendingAction)
                .tokensUsed(tokens)
                .responseTimeMs((int) responseTime)
                .modelUsed(anthropicModel)
                .createdAt(assistantMessage.getCreatedAt())
                .build();
    }

    /**
     * Get conversations for a user.
     */
    public Page<ConversationResponse> getConversations(UUID organizationId, UUID userId, Pageable pageable) {
        Page<AssistantConversation> conversations = conversationRepository
                .findByOrganizationIdAndUserIdAndStatusOrderByLastMessageAtDesc(
                        organizationId, userId, "active", pageable);
        return conversations.map(mapper::toConversationResponseBasic);
    }

    /**
     * Get a conversation with messages.
     */
    public ConversationResponse getConversation(UUID organizationId, UUID userId, UUID conversationId) {
        AssistantConversation conversation = conversationRepository
                .findByIdAndOrganizationIdAndUserId(conversationId, organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        List<AssistantMessage> messages = messageRepository
                .findByConversationIdOrderByCreatedAtAsc(conversationId);

        ConversationResponse response = mapper.toConversationResponse(conversation);
        response.setMessages(mapper.toMessageResponseList(messages));
        return response;
    }

    /**
     * Delete a conversation.
     */
    @Transactional
    public void deleteConversation(UUID organizationId, UUID userId, UUID conversationId) {
        AssistantConversation conversation = conversationRepository
                .findByIdAndOrganizationIdAndUserId(conversationId, organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        conversation.setStatus("deleted");
        conversationRepository.save(conversation);
    }

    /**
     * Star/unstar a conversation.
     */
    @Transactional
    public ConversationResponse toggleStar(UUID organizationId, UUID userId, UUID conversationId) {
        AssistantConversation conversation = conversationRepository
                .findByIdAndOrganizationIdAndUserId(conversationId, organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        conversation.setIsStarred(!conversation.getIsStarred());
        conversation = conversationRepository.save(conversation);
        return mapper.toConversationResponseBasic(conversation);
    }

    /**
     * Archive a conversation.
     */
    @Transactional
    public ConversationResponse archiveConversation(UUID organizationId, UUID userId, UUID conversationId) {
        AssistantConversation conversation = conversationRepository
                .findByIdAndOrganizationIdAndUserId(conversationId, organizationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        conversation.setStatus("archived");
        conversation = conversationRepository.save(conversation);
        return mapper.toConversationResponseBasic(conversation);
    }

    /**
     * Search conversations.
     */
    public Page<ConversationResponse> searchConversations(UUID userId, String query, Pageable pageable) {
        Page<AssistantConversation> conversations = conversationRepository
                .searchByTitle(userId, "active", query, pageable);
        return conversations.map(mapper::toConversationResponseBasic);
    }

    // ============================================
    // Private Helper Methods
    // ============================================

    private void checkRateLimit(UUID userId) {
        Integer messagesCount = tokenUsageRepository.getTotalMessagesForUserToday(userId, LocalDate.now());
        if (messagesCount != null && messagesCount >= MAX_MESSAGES_PER_HOUR) {
            throw new RateLimitExceededException(
                    "Rate limit exceeded. Maximum " + MAX_MESSAGES_PER_HOUR + " messages per hour.", 3600);
        }
    }

    private AssistantConversation getOrCreateConversation(UUID organizationId, UUID userId, UUID conversationId) {
        if (conversationId != null) {
            return conversationRepository.findByIdAndOrganizationIdAndUserId(conversationId, organizationId, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        }

        AssistantConversation conversation = AssistantConversation.builder()
                .organizationId(organizationId)
                .userId(userId)
                .status("active")
                .build();
        return conversationRepository.save(conversation);
    }

    private AssistantMessage saveUserMessage(UUID conversationId, String content) {
        AssistantMessage message = AssistantMessage.builder()
                .conversationId(conversationId)
                .role("user")
                .content(content)
                .contentType("text")
                .build();
        return messageRepository.save(message);
    }

    private AssistantMessage saveAssistantMessage(UUID conversationId, String content,
                                                   String model, int tokens, int responseTimeMs) {
        AssistantMessage message = AssistantMessage.builder()
                .conversationId(conversationId)
                .role("assistant")
                .content(content)
                .contentType("text")
                .modelUsed(model)
                .tokensUsed(tokens)
                .responseTimeMs(responseTimeMs)
                .build();
        return messageRepository.save(message);
    }

    private List<AssistantMessage> getContextMessages(UUID conversationId) {
        return messageRepository.findLastMessages(conversationId, PageRequest.of(0, CONTEXT_MESSAGE_LIMIT));
    }

    private AssistantPreferences getOrCreatePreferences(UUID userId, UUID organizationId) {
        return preferencesRepository.findByUserIdAndOrganizationId(userId, organizationId)
                .orElseGet(() -> {
                    AssistantPreferences prefs = AssistantPreferences.createDefault(userId, organizationId);
                    return preferencesRepository.save(prefs);
                });
    }

    private String buildSystemPrompt(String businessContext, AssistantPreferences preferences) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an AI marketing assistant for Growlyt, a comprehensive digital marketing platform. ");
        prompt.append("Your role is to help users understand their marketing performance, provide strategic advice, ");
        prompt.append("and help them execute marketing actions.\n\n");

        // Add business context
        if (businessContext != null && !businessContext.isEmpty()) {
            prompt.append("BUSINESS CONTEXT:\n").append(businessContext).append("\n\n");
        }

        // Add response style preference
        prompt.append("RESPONSE STYLE: ");
        switch (preferences.getResponseStyle()) {
            case "concise" -> prompt.append("Be brief and to the point. Use bullet points when possible.");
            case "detailed" -> prompt.append("Provide comprehensive explanations with examples and reasoning.");
            default -> prompt.append("Balance detail with clarity. Be informative but not overwhelming.");
        }
        prompt.append("\n");

        // Add tone preference
        prompt.append("TONE: ");
        switch (preferences.getTone()) {
            case "casual" -> prompt.append("Be friendly and conversational, like a helpful colleague.");
            case "formal" -> prompt.append("Be professional and formal, suitable for executive communication.");
            default -> prompt.append("Be professional but approachable.");
        }
        prompt.append("\n\n");

        // Add capabilities
        prompt.append("CAPABILITIES:\n");
        prompt.append("- Query and analyze marketing data (SEO rankings, traffic, content performance, leads)\n");
        prompt.append("- Create content briefs and schedule social posts\n");
        prompt.append("- Generate reports and insights\n");
        prompt.append("- Provide strategic recommendations\n\n");

        // Add function calling instructions
        prompt.append("When the user asks for actions (create content, schedule posts, run reports), ");
        prompt.append("describe what you would do and ask for confirmation before executing.\n\n");

        prompt.append("IMPORTANT: Always be helpful, accurate, and focused on marketing outcomes. ");
        prompt.append("If you don't have specific data, acknowledge it and provide general guidance.");

        return prompt.toString();
    }

    private String callAI(String systemPrompt, List<AssistantMessage> contextMessages, String userMessage) {
        // Try Anthropic first
        if (anthropicApiKey != null && !anthropicApiKey.isEmpty()) {
            try {
                return callAnthropic(systemPrompt, contextMessages, userMessage);
            } catch (Exception e) {
                log.warn("Anthropic API call failed, falling back to OpenAI", e);
            }
        }

        // Fallback to OpenAI
        if (openaiApiKey != null && !openaiApiKey.isEmpty()) {
            return callOpenAI(systemPrompt, contextMessages, userMessage);
        }

        // Mock response for development
        return generateMockResponse(userMessage);
    }

    private String callAnthropic(String systemPrompt, List<AssistantMessage> contextMessages, String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", anthropicApiKey);
        headers.set("anthropic-version", "2023-06-01");

        List<Map<String, String>> messages = new ArrayList<>();

        // Add context messages
        for (AssistantMessage msg : contextMessages) {
            messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
        }

        // Add current user message
        messages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> requestBody = Map.of(
                "model", anthropicModel,
                "max_tokens", 4096,
                "system", systemPrompt,
                "messages", messages
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    "https://api.anthropic.com/v1/messages",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getBody() != null) {
                List<Map<String, Object>> content = (List<Map<String, Object>>) response.getBody().get("content");
                if (content != null && !content.isEmpty()) {
                    return (String) content.get(0).get("text");
                }
            }
        } catch (Exception e) {
            log.error("Error calling Anthropic API", e);
            throw e;
        }

        return "I apologize, but I couldn't generate a response. Please try again.";
    }

    private String callOpenAI(String systemPrompt, List<AssistantMessage> contextMessages, String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openaiApiKey);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));

        // Add context messages
        for (AssistantMessage msg : contextMessages) {
            messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
        }

        // Add current user message
        messages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> requestBody = Map.of(
                "model", openaiModel,
                "messages", messages,
                "max_tokens", 4096
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    "https://api.openai.com/v1/chat/completions",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getBody() != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    return message.get("content");
                }
            }
        } catch (Exception e) {
            log.error("Error calling OpenAI API", e);
            throw e;
        }

        return "I apologize, but I couldn't generate a response. Please try again.";
    }

    private void streamAIResponse(String systemPrompt, List<AssistantMessage> contextMessages,
                                   String userMessage, SseEmitter emitter, StringBuilder fullResponse) {
        // For simplicity, we'll call the non-streaming API and simulate streaming
        // In production, you'd use the streaming endpoints
        String response = callAI(systemPrompt, contextMessages, userMessage);

        // Simulate streaming by sending chunks
        String[] words = response.split(" ");
        StringBuilder chunk = new StringBuilder();
        int chunkSize = 5; // words per chunk

        for (int i = 0; i < words.length; i++) {
            chunk.append(words[i]).append(" ");
            fullResponse.append(words[i]).append(" ");

            if ((i + 1) % chunkSize == 0 || i == words.length - 1) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("chunk")
                            .data(Map.of("content", chunk.toString())));
                    chunk = new StringBuilder();
                    Thread.sleep(50); // Small delay for streaming effect
                } catch (IOException | InterruptedException e) {
                    log.warn("Error sending SSE chunk", e);
                }
            }
        }
    }

    private String generateMockResponse(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();

        if (lowerMessage.contains("seo") || lowerMessage.contains("ranking")) {
            return "Based on your current SEO performance:\n\n" +
                    "**Key Metrics (Last 30 Days)**\n" +
                    "- Organic traffic: 32,000 visitors (+8.2%)\n" +
                    "- Keywords ranking: 2,100 total\n" +
                    "- Top 10 rankings: 180 keywords (+15)\n" +
                    "- Average position: 18.5 (improved by 2.3)\n\n" +
                    "**Highlights**\n" +
                    "- Your top content continues to perform well\n" +
                    "- You've gained 150 new keyword rankings this month\n\n" +
                    "Would you like me to show you detailed keyword rankings or create a content optimization task?";
        }

        if (lowerMessage.contains("content") || lowerMessage.contains("article")) {
            return "Here's your content performance summary:\n\n" +
                    "**Top Performing Content**\n" +
                    "1. \"Complete Guide to Business Taxes 2024\" - 5,200 views, 23 leads\n" +
                    "2. \"Startup Financial Planning 101\" - 3,100 views, 15 leads\n" +
                    "3. \"Tax Deductions for Founders\" - 2,800 views, 12 leads\n\n" +
                    "**Recommendations**\n" +
                    "- Consider refreshing content older than 6 months\n" +
                    "- Your tax-related content performs exceptionally well\n\n" +
                    "Would you like me to create a content brief for a new article?";
        }

        if (lowerMessage.contains("lead") || lowerMessage.contains("conversion")) {
            return "Here's your lead generation summary:\n\n" +
                    "**Last 30 Days**\n" +
                    "- Total leads captured: 156 (+12%)\n" +
                    "- Conversion rate: 3.2%\n" +
                    "- Top lead sources:\n" +
                    "  - Organic search: 89 (57%)\n" +
                    "  - Direct: 34 (22%)\n" +
                    "  - Social: 33 (21%)\n\n" +
                    "**Hot Leads**: 12 leads scored 80+ and ready for follow-up\n\n" +
                    "Would you like to see the lead details or optimize your conversion funnel?";
        }

        // Default response
        return "I'm your AI marketing assistant! I can help you with:\n\n" +
                "- **SEO Analysis**: Check your rankings, traffic, and optimization opportunities\n" +
                "- **Content Strategy**: Get content performance data and create new briefs\n" +
                "- **Lead Management**: View lead data, scores, and conversion metrics\n" +
                "- **Strategic Advice**: Get recommendations based on your data\n\n" +
                "What would you like to explore?";
    }

    private void updateTokenUsage(UUID organizationId, UUID userId, String model,
                                   int inputTokens, int outputTokens) {
        LocalDate today = LocalDate.now();
        AssistantTokenUsage usage = tokenUsageRepository
                .findByOrganizationIdAndUserIdAndUsageDateAndModel(organizationId, userId, today, model)
                .orElseGet(() -> AssistantTokenUsage.builder()
                        .organizationId(organizationId)
                        .userId(userId)
                        .usageDate(today)
                        .model(model)
                        .build());

        usage.addUsage(inputTokens, outputTokens);
        tokenUsageRepository.save(usage);
    }

    private int estimateTokens(String text) {
        // Rough estimate: ~4 characters per token for English
        return text.length() / 4;
    }

    private void sendError(SseEmitter emitter, String code, String message) {
        try {
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(Map.of("code", code, "message", message)));
            emitter.complete();
        } catch (IOException e) {
            log.error("Failed to send error event", e);
            emitter.completeWithError(e);
        }
    }
}
