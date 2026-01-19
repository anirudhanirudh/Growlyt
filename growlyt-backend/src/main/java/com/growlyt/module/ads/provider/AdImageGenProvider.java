package com.growlyt.module.ads.provider;

/**
 * Interface for AI providers that generate ad images.
 */
public interface AdImageGenProvider {

    String getProviderCode();

    String getProviderName();

    boolean isAvailable();

    /**
     * Generate an ad image from a prompt
     */
    ImageGenResult generateImage(ImageGenRequest request);

    record ImageGenRequest(
        String prompt,
        String negativePrompt,
        int width,
        int height,
        String aspectRatio,
        String style,
        String model,
        int seed,
        int steps,
        double guidanceScale
    ) {}

    record ImageGenResult(
        String imageUrl,
        String thumbnailUrl,
        int width,
        int height,
        String aspectRatio,
        String providerCode,
        String modelUsed,
        long generationTimeMs,
        String seed
    ) {}
}
