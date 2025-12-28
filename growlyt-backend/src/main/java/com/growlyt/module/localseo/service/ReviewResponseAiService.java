package com.growlyt.module.localseo.service;

import com.growlyt.module.localseo.dto.GenerateReviewResponseRequest;
import com.growlyt.module.localseo.dto.GeneratedReviewResponseResult;
import com.growlyt.module.localseo.entity.Review;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Service for AI-powered review response generation using Claude.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewResponseAiService {

    @Value("${anthropic.api-key:}")
    private String anthropicApiKey;

    @Value("${anthropic.model:claude-3-5-sonnet-20241022}")
    private String model;

    private final RestTemplate restTemplate;

    private static final String ANTHROPIC_API_URL = "https://api.anthropic.com/v1/messages";

    /**
     * Generate AI response for a review.
     */
    public GeneratedReviewResponseResult generateResponse(Review review, GenerateReviewResponseRequest request) {
        String tone = request.getTone() != null ? request.getTone() : "professional";
        boolean includeCallToAction = request.getIncludeCallToAction() != null && request.getIncludeCallToAction();
        boolean mentionSpecifics = request.getMentionSpecifics() != null && request.getMentionSpecifics();

        String prompt = buildPrompt(review, tone, includeCallToAction, mentionSpecifics, request.getCustomInstructions());

        try {
            if (anthropicApiKey == null || anthropicApiKey.isBlank()) {
                // Fallback to template-based response when API key is not configured
                return generateTemplateResponse(review, tone, includeCallToAction);
            }

            return callClaudeApi(prompt, tone);
        } catch (Exception e) {
            log.error("Error calling Claude API, falling back to template", e);
            return generateTemplateResponse(review, tone, includeCallToAction);
        }
    }

    private String buildPrompt(Review review, String tone, boolean includeCallToAction, boolean mentionSpecifics, String customInstructions) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("You are a professional business owner responding to a customer review. ");
        prompt.append("Generate a response that is ").append(tone).append(" in tone.\n\n");

        prompt.append("Review Details:\n");
        prompt.append("- Platform: ").append(review.getPlatform()).append("\n");
        prompt.append("- Rating: ").append(review.getRating()).append(" out of 5 stars\n");
        prompt.append("- Reviewer: ").append(review.getReviewerName()).append("\n");
        prompt.append("- Review Text: ").append(review.getReviewText()).append("\n\n");

        prompt.append("Requirements:\n");
        prompt.append("1. Address the reviewer by name if available\n");
        prompt.append("2. Thank them for their feedback\n");

        if (review.getRating().intValue() >= 4) {
            prompt.append("3. Express appreciation for the positive experience\n");
        } else if (review.getRating().intValue() <= 2) {
            prompt.append("3. Apologize for the negative experience and offer to make it right\n");
        } else {
            prompt.append("3. Acknowledge both positives and areas for improvement\n");
        }

        if (mentionSpecifics) {
            prompt.append("4. Reference specific details from the review\n");
        }

        if (includeCallToAction) {
            prompt.append("5. Include a call to action (e.g., visit again, contact us)\n");
        }

        prompt.append("6. Keep the response concise (2-4 sentences)\n");

        if (customInstructions != null && !customInstructions.isBlank()) {
            prompt.append("\nAdditional instructions: ").append(customInstructions).append("\n");
        }

        prompt.append("\nGenerate only the response text, no explanations or meta-commentary.");

        return prompt.toString();
    }

    private GeneratedReviewResponseResult callClaudeApi(String prompt, String tone) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", anthropicApiKey);
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("max_tokens", 500);
        requestBody.put("messages", List.of(
                Map.of("role", "user", "content", prompt)
        ));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.postForObject(ANTHROPIC_API_URL, request, Map.class);

        if (response != null && response.containsKey("content")) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
            if (!content.isEmpty()) {
                String text = (String) content.get(0).get("text");

                return GeneratedReviewResponseResult.builder()
                        .suggestedResponse(text.trim())
                        .alternatives(generateAlternatives(tone))
                        .tone(tone)
                        .keyPointsAddressed(extractKeyPoints(text))
                        .confidenceScore(0.95)
                        .build();
            }
        }

        throw new RuntimeException("Invalid response from Claude API");
    }

    private GeneratedReviewResponseResult generateTemplateResponse(Review review, String tone, boolean includeCallToAction) {
        String reviewerName = review.getReviewerName() != null ? review.getReviewerName() : "Valued Customer";
        int rating = review.getRating().intValue();

        StringBuilder response = new StringBuilder();

        // Greeting based on tone
        switch (tone) {
            case "friendly" -> response.append("Hi ").append(reviewerName).append("! ");
            case "apologetic" -> response.append("Dear ").append(reviewerName).append(", ");
            case "empathetic" -> response.append("Dear ").append(reviewerName).append(", ");
            default -> response.append("Dear ").append(reviewerName).append(", ");
        }

        // Thank you
        response.append("Thank you for taking the time to share your feedback. ");

        // Response based on rating
        if (rating >= 4) {
            switch (tone) {
                case "friendly" -> response.append("We're thrilled to hear about your positive experience! Your kind words mean a lot to our team. ");
                case "professional" -> response.append("We are pleased to know that your experience met your expectations. Your satisfaction is our priority. ");
                default -> response.append("We truly appreciate your positive review. It motivates us to continue delivering excellent service. ");
            }
        } else if (rating <= 2) {
            switch (tone) {
                case "apologetic" -> response.append("We sincerely apologize that your experience did not meet your expectations. This is not the standard we strive for. ");
                case "empathetic" -> response.append("We understand how disappointing this experience must have been for you, and we truly apologize. ");
                default -> response.append("We're sorry to hear about your experience. We take your feedback seriously and are committed to improving. ");
            }
            response.append("We would love the opportunity to make this right. ");
        } else {
            response.append("We appreciate both your positive feedback and constructive criticism. We're always looking for ways to improve. ");
        }

        // Call to action
        if (includeCallToAction) {
            if (rating >= 4) {
                response.append("We look forward to serving you again soon!");
            } else {
                response.append("Please reach out to us directly so we can address your concerns.");
            }
        }

        String suggestedResponse = response.toString().trim();

        return GeneratedReviewResponseResult.builder()
                .suggestedResponse(suggestedResponse)
                .alternatives(generateAlternatives(tone))
                .tone(tone)
                .keyPointsAddressed(List.of("Acknowledgment", "Gratitude", rating >= 4 ? "Appreciation" : "Apology"))
                .confidenceScore(0.85)
                .build();
    }

    private List<String> generateAlternatives(String tone) {
        // In production, these would be additional AI-generated alternatives
        return List.of(
                "Thank you for your feedback! We value every customer's experience and will use your input to improve.",
                "We appreciate you sharing your thoughts with us. Your feedback helps us serve you better."
        );
    }

    private List<String> extractKeyPoints(String text) {
        List<String> keyPoints = new ArrayList<>();
        if (text.toLowerCase().contains("thank")) {
            keyPoints.add("Gratitude expressed");
        }
        if (text.toLowerCase().contains("sorry") || text.toLowerCase().contains("apologize")) {
            keyPoints.add("Apology included");
        }
        if (text.toLowerCase().contains("improve") || text.toLowerCase().contains("better")) {
            keyPoints.add("Commitment to improvement");
        }
        if (text.toLowerCase().contains("visit") || text.toLowerCase().contains("contact") || text.toLowerCase().contains("reach out")) {
            keyPoints.add("Call to action");
        }
        return keyPoints;
    }
}
