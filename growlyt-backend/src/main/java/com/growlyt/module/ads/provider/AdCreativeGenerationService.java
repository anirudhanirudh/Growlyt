package com.growlyt.module.ads.provider;

import com.growlyt.module.ads.dto.GenerateCreativeRequest;
import com.growlyt.module.ads.dto.GeneratedCreativeResponse;
import com.growlyt.module.ads.entity.AiAdProvider;
import com.growlyt.module.ads.repository.AiAdProviderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service that orchestrates creative generation using available AI providers.
 * Defaults to FREE providers: Groq for copy, Pollinations for images.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdCreativeGenerationService {

    private final GroqAdCopyProvider groqAdCopyProvider;
    private final PollinationsImageProvider pollinationsImageProvider;
    private final AiAdProviderRepository aiAdProviderRepository;

    /**
     * Generate ad copy using the best available LLM provider
     */
    public GeneratedCreativeResponse generateAdCopy(GenerateCreativeRequest request, UUID organizationId) {
        log.info("Generating ad copy for organization: {}", organizationId);

        // Build the request for the LLM provider
        AdCopyLLMProvider.AdCopyRequest copyRequest = new AdCopyLLMProvider.AdCopyRequest(
            request.getProductName(),
            request.getProductDescription(),
            request.getTargetAudience(),
            request.getObjective(),
            request.getTone() != null ? request.getTone() : "professional",
            request.getKeywords() != null ? request.getKeywords() : List.of(),
            "generic", // platform
            request.getVariations() != null ? request.getVariations() : 5, // headline count
            3, // description count
            30, // max headline length
            90 // max description length
        );

        // Use Groq as the default FREE provider
        AdCopyLLMProvider.AdCopyResult result = groqAdCopyProvider.generateAdCopy(copyRequest);

        // Convert to response format
        List<GeneratedCreativeResponse.GeneratedCopy> headlines = new ArrayList<>();
        for (AdCopyLLMProvider.GeneratedText text : result.headlines()) {
            headlines.add(GeneratedCreativeResponse.GeneratedCopy.builder()
                .text(text.text())
                .characterCount(text.characterCount())
                .score(text.score())
                .variant(text.variant())
                .build());
        }

        List<GeneratedCreativeResponse.GeneratedCopy> descriptions = new ArrayList<>();
        for (AdCopyLLMProvider.GeneratedText text : result.descriptions()) {
            descriptions.add(GeneratedCreativeResponse.GeneratedCopy.builder()
                .text(text.text())
                .characterCount(text.characterCount())
                .score(text.score())
                .variant(text.variant())
                .build());
        }

        List<GeneratedCreativeResponse.GeneratedCopy> primaryTexts = new ArrayList<>();
        for (AdCopyLLMProvider.GeneratedText text : result.primaryTexts()) {
            primaryTexts.add(GeneratedCreativeResponse.GeneratedCopy.builder()
                .text(text.text())
                .characterCount(text.characterCount())
                .score(text.score())
                .variant(text.variant())
                .build());
        }

        return GeneratedCreativeResponse.builder()
            .creativeType("AD_COPY")
            .headlines(headlines)
            .descriptions(descriptions)
            .primaryTexts(primaryTexts)
            .providerCode(result.providerCode())
            .providerName(groqAdCopyProvider.getProviderName())
            .modelUsed(result.modelUsed())
            .generationTimeMs(result.generationTimeMs())
            .prompt(request.getPrompt())
            .build();
    }

    /**
     * Generate ad image using the best available image provider
     */
    public GeneratedCreativeResponse generateAdImage(GenerateCreativeRequest request, UUID organizationId) {
        log.info("Generating ad image for organization: {}", organizationId);

        // Build the image generation request
        String aspectRatio = request.getAspectRatio() != null ? request.getAspectRatio() : "1:1";
        int width = request.getWidth() != null ? request.getWidth() : 0;
        int height = request.getHeight() != null ? request.getHeight() : 0;

        AdImageGenProvider.ImageGenRequest imageRequest = new AdImageGenProvider.ImageGenRequest(
            request.getPrompt(),
            null, // negative prompt
            width,
            height,
            aspectRatio,
            request.getImageStyle(),
            "flux",
            (int) (System.currentTimeMillis() % 1000000), // seed
            30, // steps
            7.5 // guidance scale
        );

        // Use Pollinations as the default FREE provider
        AdImageGenProvider.ImageGenResult result = pollinationsImageProvider.generateImage(imageRequest);

        return GeneratedCreativeResponse.builder()
            .creativeType("AD_IMAGE")
            .imageUrl(result.imageUrl())
            .thumbnailUrl(result.thumbnailUrl())
            .aspectRatio(result.aspectRatio())
            .width(result.width())
            .height(result.height())
            .providerCode(result.providerCode())
            .providerName(pollinationsImageProvider.getProviderName())
            .modelUsed(result.modelUsed())
            .generationTimeMs(result.generationTimeMs())
            .prompt(request.getPrompt())
            .metadata(Map.of("seed", result.seed()))
            .build();
    }

    /**
     * Generate both copy and image for a complete ad creative
     */
    public GeneratedCreativeResponse generateCompleteCreative(GenerateCreativeRequest request, UUID organizationId) {
        log.info("Generating complete ad creative for organization: {}", organizationId);

        // Generate copy
        GeneratedCreativeResponse copyResult = generateAdCopy(request, organizationId);

        // Build image prompt from the ad copy context
        String imagePrompt = buildImagePromptFromContext(request);
        request.setPrompt(imagePrompt);

        // Generate image
        GeneratedCreativeResponse imageResult = generateAdImage(request, organizationId);

        // Combine results
        return GeneratedCreativeResponse.builder()
            .creativeType("COMPLETE")
            .headlines(copyResult.getHeadlines())
            .descriptions(copyResult.getDescriptions())
            .primaryTexts(copyResult.getPrimaryTexts())
            .imageUrl(imageResult.getImageUrl())
            .thumbnailUrl(imageResult.getThumbnailUrl())
            .aspectRatio(imageResult.getAspectRatio())
            .width(imageResult.getWidth())
            .height(imageResult.getHeight())
            .providerCode("GROQ+POLLINATIONS")
            .providerName("Groq + Pollinations")
            .modelUsed("llama-3.2-70b + flux")
            .generationTimeMs(copyResult.getGenerationTimeMs() + imageResult.getGenerationTimeMs())
            .build();
    }

    private String buildImagePromptFromContext(GenerateCreativeRequest request) {
        StringBuilder prompt = new StringBuilder();

        if (request.getProductName() != null) {
            prompt.append("Professional advertisement for ").append(request.getProductName());
        } else if (request.getPrompt() != null) {
            prompt.append(request.getPrompt());
        } else {
            prompt.append("Professional advertisement image");
        }

        if (request.getProductDescription() != null) {
            prompt.append(", featuring ").append(request.getProductDescription());
        }

        prompt.append(", clean modern design, suitable for digital advertising");

        return prompt.toString();
    }

    /**
     * Get the best available provider for a given type
     */
    public AiAdProvider getBestProvider(String providerType, UUID organizationId) {
        return aiAdProviderRepository.findBestProviderByType(providerType, organizationId)
            .orElseGet(() -> {
                // Return default free provider
                if ("AD_COPY_LLM".equals(providerType)) {
                    return aiAdProviderRepository.findByProviderCode("GROQ").orElse(null);
                } else if ("AD_IMAGE".equals(providerType)) {
                    return aiAdProviderRepository.findByProviderCode("POLLINATIONS").orElse(null);
                }
                return null;
            });
    }
}
