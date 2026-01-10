package com.growlyt.common.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Service for AI completion calls (OpenAI/Anthropic).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {

    private final AiConfig aiConfig;
    private final WebClient aiWebClient;
    private final ObjectMapper objectMapper;

    /**
     * Generate AI completion with the configured provider using default max tokens (4096).
     */
    public String complete(String systemPrompt, String userPrompt) {
        return complete(systemPrompt, userPrompt, 4096);
    }

    /**
     * Generate AI completion with the configured provider and custom max tokens.
     * Use higher values for long-form content generation.
     */
    public String complete(String systemPrompt, String userPrompt, int maxTokens) {
        if (!aiConfig.isConfigured()) {
            log.warn("AI is not configured, returning empty response");
            return "";
        }

        if ("openai".equalsIgnoreCase(aiConfig.getProvider())) {
            return completeWithOpenAi(systemPrompt, userPrompt, maxTokens);
        } else if ("anthropic".equalsIgnoreCase(aiConfig.getProvider())) {
            return completeWithAnthropic(systemPrompt, userPrompt, maxTokens);
        }

        log.warn("Unknown AI provider: {}", aiConfig.getProvider());
        return "";
    }

    /**
     * Generate AI completion and parse as JSON using default max tokens.
     */
    public <T> T completeAsJson(String systemPrompt, String userPrompt, Class<T> responseType) {
        return completeAsJson(systemPrompt, userPrompt, responseType, 4096);
    }

    /**
     * Generate AI completion and parse as JSON with custom max tokens.
     * Use higher values for long-form content generation.
     */
    public <T> T completeAsJson(String systemPrompt, String userPrompt, Class<T> responseType, int maxTokens) {
        String response = complete(systemPrompt, userPrompt, maxTokens);
        if (response.isBlank()) {
            return null;
        }

        try {
            // Clean the response if it has markdown code blocks
            response = cleanJsonResponse(response);
            return objectMapper.readValue(response, responseType);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response as JSON: {}", e.getMessage());
            log.debug("Raw response: {}", response);
            return null;
        }
    }

    /**
     * Generate AI completion and parse as Map.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> completeAsMap(String systemPrompt, String userPrompt) {
        String response = complete(systemPrompt, userPrompt);
        if (response.isBlank()) {
            return Map.of();
        }

        try {
            response = cleanJsonResponse(response);
            return objectMapper.readValue(response, Map.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response as Map", e);
            return Map.of();
        }
    }

    private String completeWithOpenAi(String systemPrompt, String userPrompt, int maxTokens) {
        try {
            AiConfig.OpenAiConfig config = aiConfig.getOpenai();

            Map<String, Object> request = Map.of(
                    "model", config.getModel(),
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "temperature", 0.7,
                    "max_tokens", maxTokens
            );

            String response = aiWebClient.post()
                    .uri(config.getBaseUrl() + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(aiConfig.getTimeout())
                    .block();

            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode choices = root.path("choices");
                if (choices.isArray() && !choices.isEmpty()) {
                    return choices.get(0).path("message").path("content").asText("");
                }
            }

            return "";
        } catch (Exception e) {
            log.error("OpenAI API call failed", e);
            return "";
        }
    }

    private String completeWithAnthropic(String systemPrompt, String userPrompt, int maxTokens) {
        try {
            AiConfig.AnthropicConfig config = aiConfig.getAnthropic();

            Map<String, Object> request = Map.of(
                    "model", config.getModel(),
                    "max_tokens", maxTokens,
                    "system", systemPrompt,
                    "messages", List.of(
                            Map.of("role", "user", "content", userPrompt)
                    )
            );

            String response = aiWebClient.post()
                    .uri(config.getBaseUrl() + "/messages")
                    .header("x-api-key", config.getApiKey())
                    .header("anthropic-version", "2023-06-01")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(aiConfig.getTimeout())
                    .block();

            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode content = root.path("content");
                if (content.isArray() && !content.isEmpty()) {
                    return content.get(0).path("text").asText("");
                }
            }

            return "";
        } catch (Exception e) {
            log.error("Anthropic API call failed", e);
            return "";
        }
    }

    private String cleanJsonResponse(String response) {
        // Remove markdown code blocks
        if (response.startsWith("```json")) {
            response = response.substring(7);
        } else if (response.startsWith("```")) {
            response = response.substring(3);
        }
        if (response.endsWith("```")) {
            response = response.substring(0, response.length() - 3);
        }
        return response.trim();
    }

    /**
     * Check if AI is available.
     */
    public boolean isAvailable() {
        return aiConfig.isConfigured();
    }
}
