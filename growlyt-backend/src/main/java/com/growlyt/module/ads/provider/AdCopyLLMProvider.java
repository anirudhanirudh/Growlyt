package com.growlyt.module.ads.provider;

import java.util.List;

/**
 * Interface for AI providers that generate ad copy (headlines, descriptions, etc.)
 */
public interface AdCopyLLMProvider {

    String getProviderCode();

    String getProviderName();

    boolean isAvailable();

    /**
     * Generate ad headlines
     */
    List<GeneratedText> generateHeadlines(AdCopyRequest request);

    /**
     * Generate ad descriptions
     */
    List<GeneratedText> generateDescriptions(AdCopyRequest request);

    /**
     * Generate primary text for social ads
     */
    List<GeneratedText> generatePrimaryTexts(AdCopyRequest request);

    /**
     * Generate complete ad copy set
     */
    AdCopyResult generateAdCopy(AdCopyRequest request);

    record AdCopyRequest(
        String productName,
        String productDescription,
        String targetAudience,
        String objective,
        String tone,
        List<String> keywords,
        String platform,
        int headlineCount,
        int descriptionCount,
        int maxHeadlineLength,
        int maxDescriptionLength
    ) {}

    record GeneratedText(
        String text,
        int characterCount,
        double score,
        String variant
    ) {}

    record AdCopyResult(
        List<GeneratedText> headlines,
        List<GeneratedText> descriptions,
        List<GeneratedText> primaryTexts,
        String providerCode,
        String modelUsed,
        long generationTimeMs
    ) {}
}
