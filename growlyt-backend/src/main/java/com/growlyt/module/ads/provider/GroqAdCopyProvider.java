package com.growlyt.module.ads.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Groq AI provider for generating ad copy using Llama models.
 * FREE tier: 30 requests/minute, 6000 tokens/minute
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GroqAdCopyProvider implements AdCopyLLMProvider {

    private static final String PROVIDER_CODE = "GROQ";
    private static final String PROVIDER_NAME = "Groq - Llama 3.2 70B";
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String DEFAULT_MODEL = "llama-3.2-70b-versatile";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${growlyt.ai.groq.api-key:}")
    private String apiKey;

    @Override
    public String getProviderCode() {
        return PROVIDER_CODE;
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isEmpty();
    }

    @Override
    public List<GeneratedText> generateHeadlines(AdCopyRequest request) {
        String prompt = buildHeadlinePrompt(request);
        return generateTexts(prompt, request.headlineCount(), request.maxHeadlineLength(), "headline");
    }

    @Override
    public List<GeneratedText> generateDescriptions(AdCopyRequest request) {
        String prompt = buildDescriptionPrompt(request);
        return generateTexts(prompt, request.descriptionCount(), request.maxDescriptionLength(), "description");
    }

    @Override
    public List<GeneratedText> generatePrimaryTexts(AdCopyRequest request) {
        String prompt = buildPrimaryTextPrompt(request);
        return generateTexts(prompt, 3, 500, "primary_text");
    }

    @Override
    public AdCopyResult generateAdCopy(AdCopyRequest request) {
        long startTime = System.currentTimeMillis();

        String combinedPrompt = buildCombinedPrompt(request);
        String response = callGroqApi(combinedPrompt);

        List<GeneratedText> headlines = new ArrayList<>();
        List<GeneratedText> descriptions = new ArrayList<>();
        List<GeneratedText> primaryTexts = new ArrayList<>();

        try {
            parseAdCopyResponse(response, headlines, descriptions, primaryTexts, request);
        } catch (Exception e) {
            log.error("Failed to parse Groq response: {}", e.getMessage());
            // Fallback: generate separately
            headlines = generateHeadlines(request);
            descriptions = generateDescriptions(request);
        }

        long generationTime = System.currentTimeMillis() - startTime;

        return new AdCopyResult(
            headlines,
            descriptions,
            primaryTexts,
            PROVIDER_CODE,
            DEFAULT_MODEL,
            generationTime
        );
    }

    private String buildHeadlinePrompt(AdCopyRequest request) {
        return String.format("""
            Generate %d compelling ad headlines for the following product/service:

            Product: %s
            Description: %s
            Target Audience: %s
            Objective: %s
            Tone: %s
            Keywords to include: %s
            Platform: %s
            Maximum length: %d characters

            Requirements:
            - Each headline must be unique and attention-grabbing
            - Include relevant keywords naturally
            - Match the specified tone
            - Stay within character limit
            - Focus on benefits and value proposition

            Output format: Return ONLY a JSON array of headline strings, no explanation.
            Example: ["Headline 1", "Headline 2", "Headline 3"]
            """,
            request.headlineCount(),
            request.productName(),
            request.productDescription(),
            request.targetAudience(),
            request.objective(),
            request.tone(),
            String.join(", ", request.keywords()),
            request.platform(),
            request.maxHeadlineLength()
        );
    }

    private String buildDescriptionPrompt(AdCopyRequest request) {
        return String.format("""
            Generate %d compelling ad descriptions for the following product/service:

            Product: %s
            Description: %s
            Target Audience: %s
            Objective: %s
            Tone: %s
            Keywords: %s
            Platform: %s
            Maximum length: %d characters

            Requirements:
            - Expand on the value proposition
            - Include a clear call-to-action
            - Use persuasive language
            - Stay within character limit

            Output format: Return ONLY a JSON array of description strings, no explanation.
            Example: ["Description 1", "Description 2"]
            """,
            request.descriptionCount(),
            request.productName(),
            request.productDescription(),
            request.targetAudience(),
            request.objective(),
            request.tone(),
            String.join(", ", request.keywords()),
            request.platform(),
            request.maxDescriptionLength()
        );
    }

    private String buildPrimaryTextPrompt(AdCopyRequest request) {
        return String.format("""
            Generate 3 engaging primary texts for a social media ad:

            Product: %s
            Description: %s
            Target Audience: %s
            Tone: %s

            Requirements:
            - Engaging opening line
            - Clear value proposition
            - Call-to-action
            - Suitable for social media feeds

            Output format: Return ONLY a JSON array of text strings, no explanation.
            """,
            request.productName(),
            request.productDescription(),
            request.targetAudience(),
            request.tone()
        );
    }

    private String buildCombinedPrompt(AdCopyRequest request) {
        return String.format("""
            Generate complete ad copy for the following product/service:

            Product: %s
            Description: %s
            Target Audience: %s
            Objective: %s
            Tone: %s
            Keywords: %s
            Platform: %s

            Generate the following:
            1. %d Headlines (max %d characters each)
            2. %d Descriptions (max %d characters each)
            3. 3 Primary texts for social (max 500 characters each)

            Output format: Return ONLY valid JSON with this structure:
            {
                "headlines": ["headline1", "headline2", ...],
                "descriptions": ["desc1", "desc2", ...],
                "primary_texts": ["text1", "text2", "text3"]
            }
            """,
            request.productName(),
            request.productDescription(),
            request.targetAudience(),
            request.objective(),
            request.tone(),
            String.join(", ", request.keywords()),
            request.platform(),
            request.headlineCount(),
            request.maxHeadlineLength(),
            request.descriptionCount(),
            request.maxDescriptionLength()
        );
    }

    private List<GeneratedText> generateTexts(String prompt, int count, int maxLength, String variant) {
        String response = callGroqApi(prompt);
        List<GeneratedText> results = new ArrayList<>();

        try {
            JsonNode jsonArray = objectMapper.readTree(response);
            if (jsonArray.isArray()) {
                int index = 0;
                for (JsonNode node : jsonArray) {
                    String text = node.asText().trim();
                    if (!text.isEmpty() && text.length() <= maxLength) {
                        results.add(new GeneratedText(
                            text,
                            text.length(),
                            0.9 - (index * 0.05), // Decreasing score for later items
                            variant + "_" + (index + 1)
                        ));
                        index++;
                        if (index >= count) break;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse Groq response for {}: {}", variant, e.getMessage());
        }

        return results;
    }

    private void parseAdCopyResponse(String response, List<GeneratedText> headlines,
                                     List<GeneratedText> descriptions, List<GeneratedText> primaryTexts,
                                     AdCopyRequest request) throws Exception {
        JsonNode root = objectMapper.readTree(response);

        if (root.has("headlines")) {
            int index = 0;
            for (JsonNode node : root.get("headlines")) {
                String text = node.asText().trim();
                if (!text.isEmpty() && text.length() <= request.maxHeadlineLength()) {
                    headlines.add(new GeneratedText(text, text.length(), 0.9 - (index * 0.05), "headline_" + (index + 1)));
                    index++;
                }
            }
        }

        if (root.has("descriptions")) {
            int index = 0;
            for (JsonNode node : root.get("descriptions")) {
                String text = node.asText().trim();
                if (!text.isEmpty() && text.length() <= request.maxDescriptionLength()) {
                    descriptions.add(new GeneratedText(text, text.length(), 0.9 - (index * 0.05), "description_" + (index + 1)));
                    index++;
                }
            }
        }

        if (root.has("primary_texts")) {
            int index = 0;
            for (JsonNode node : root.get("primary_texts")) {
                String text = node.asText().trim();
                if (!text.isEmpty()) {
                    primaryTexts.add(new GeneratedText(text, text.length(), 0.9 - (index * 0.05), "primary_text_" + (index + 1)));
                    index++;
                }
            }
        }
    }

    private String callGroqApi(String prompt) {
        if (!isAvailable()) {
            throw new IllegalStateException("Groq API key is not configured");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = Map.of(
            "model", DEFAULT_MODEL,
            "messages", List.of(
                Map.of("role", "system", "content", "You are an expert advertising copywriter. Generate compelling, conversion-focused ad copy. Always respond with valid JSON only."),
                Map.of("role", "user", "content", prompt)
            ),
            "temperature", 0.8,
            "max_tokens", 2000,
            "response_format", Map.of("type", "json_object")
        );

        try {
            String requestJson = objectMapper.writeValueAsString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                API_URL,
                HttpMethod.POST,
                entity,
                String.class
            );

            JsonNode responseJson = objectMapper.readTree(response.getBody());
            return responseJson.path("choices").get(0).path("message").path("content").asText();

        } catch (Exception e) {
            log.error("Error calling Groq API: {}", e.getMessage());
            throw new RuntimeException("Failed to generate ad copy: " + e.getMessage());
        }
    }
}
