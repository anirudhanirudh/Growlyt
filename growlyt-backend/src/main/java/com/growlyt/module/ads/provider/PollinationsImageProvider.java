package com.growlyt.module.ads.provider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Pollinations.ai provider for generating ad images using Flux model.
 * FREE: Unlimited requests, no API key required
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PollinationsImageProvider implements AdImageGenProvider {

    private static final String PROVIDER_CODE = "POLLINATIONS";
    private static final String PROVIDER_NAME = "Pollinations - Flux";
    private static final String BASE_URL = "https://image.pollinations.ai/prompt/";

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
        return true; // Always available - no API key required
    }

    @Override
    public ImageGenResult generateImage(ImageGenRequest request) {
        long startTime = System.currentTimeMillis();

        // Build the enhanced prompt for ad images
        String enhancedPrompt = buildAdImagePrompt(request);

        // Build the Pollinations URL with parameters
        String imageUrl = buildPollinationsUrl(enhancedPrompt, request);

        long generationTime = System.currentTimeMillis() - startTime;

        return new ImageGenResult(
            imageUrl,
            imageUrl, // Pollinations generates a single URL
            request.width() > 0 ? request.width() : 1024,
            request.height() > 0 ? request.height() : 1024,
            request.aspectRatio() != null ? request.aspectRatio() : "1:1",
            PROVIDER_CODE,
            "flux",
            generationTime,
            String.valueOf(request.seed())
        );
    }

    private String buildAdImagePrompt(ImageGenRequest request) {
        StringBuilder promptBuilder = new StringBuilder();

        // Add the base prompt
        promptBuilder.append(request.prompt());

        // Add style modifiers for ad-quality images
        if (request.style() != null && !request.style().isEmpty()) {
            promptBuilder.append(", ").append(request.style()).append(" style");
        }

        // Add quality enhancers
        promptBuilder.append(", professional advertising photography");
        promptBuilder.append(", high quality, sharp focus, clean background");
        promptBuilder.append(", commercial grade, polished finish");

        // Add negative prompt handling in the prompt itself
        if (request.negativePrompt() != null && !request.negativePrompt().isEmpty()) {
            // Note: Pollinations doesn't have native negative prompt support,
            // but we can try to work around it
            promptBuilder.append(", NOT ").append(request.negativePrompt());
        }

        return promptBuilder.toString();
    }

    private String buildPollinationsUrl(String prompt, ImageGenRequest request) {
        try {
            String encodedPrompt = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
            StringBuilder urlBuilder = new StringBuilder(BASE_URL);
            urlBuilder.append(encodedPrompt);

            // Add parameters
            urlBuilder.append("?");

            // Width and height
            int width = request.width() > 0 ? request.width() : getDefaultWidth(request.aspectRatio());
            int height = request.height() > 0 ? request.height() : getDefaultHeight(request.aspectRatio());
            urlBuilder.append("width=").append(width);
            urlBuilder.append("&height=").append(height);

            // Seed for reproducibility
            if (request.seed() > 0) {
                urlBuilder.append("&seed=").append(request.seed());
            } else {
                urlBuilder.append("&seed=").append(System.currentTimeMillis() % 1000000);
            }

            // Model
            urlBuilder.append("&model=flux");

            // Disable caching for unique results
            urlBuilder.append("&nologo=true");

            return urlBuilder.toString();

        } catch (Exception e) {
            log.error("Error building Pollinations URL: {}", e.getMessage());
            throw new RuntimeException("Failed to build image URL: " + e.getMessage());
        }
    }

    private int getDefaultWidth(String aspectRatio) {
        if (aspectRatio == null) return 1024;
        return switch (aspectRatio) {
            case "16:9" -> 1920;
            case "9:16" -> 1080;
            case "4:3" -> 1024;
            case "3:4" -> 768;
            case "1:1" -> 1024;
            case "4:5" -> 1080;
            case "1.91:1" -> 1200; // Facebook/LinkedIn
            default -> 1024;
        };
    }

    private int getDefaultHeight(String aspectRatio) {
        if (aspectRatio == null) return 1024;
        return switch (aspectRatio) {
            case "16:9" -> 1080;
            case "9:16" -> 1920;
            case "4:3" -> 768;
            case "3:4" -> 1024;
            case "1:1" -> 1024;
            case "4:5" -> 1350;
            case "1.91:1" -> 628; // Facebook/LinkedIn
            default -> 1024;
        };
    }
}
