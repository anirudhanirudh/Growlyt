package com.growlyt.module.content.dto;

import com.growlyt.module.content.entity.ContentType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for topic-based AI article generation.
 * User provides a topic and options, AI generates complete article.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicGenerateArticleRequest {

    /**
     * The topic to generate an article about.
     * Examples: "how to make money online", "best productivity apps", "beginner's guide to investing"
     */
    @NotBlank(message = "Topic is required")
    @Size(min = 3, max = 500, message = "Topic must be between 3 and 500 characters")
    private String topic;

    /**
     * Type of content to generate.
     */
    @Builder.Default
    private ContentType contentType = ContentType.BLOG_POST;

    /**
     * Writing tone for the article.
     * Options: professional, casual, technical, conversational, authoritative
     */
    @Builder.Default
    private String tone = "professional";

    /**
     * Target word count for the article (minimum 3000 for comprehensive coverage).
     */
    @Min(value = 1000, message = "Target word count must be at least 1000")
    @Builder.Default
    private Integer targetWordCount = 3000;

    /**
     * Whether to generate image prompts for each section.
     */
    @Builder.Default
    private Boolean includeImages = true;

    /**
     * Style of images to generate prompts for.
     * Options: AI_GENERATED, STOCK, ILLUSTRATIONS
     */
    @Builder.Default
    private String imageStyle = "AI_GENERATED";

    /**
     * Whether to immediately generate images using DALL-E (adds ~2 min to generation time).
     */
    @Builder.Default
    private Boolean generateImagesImmediately = false;

    /**
     * Whether to include an FAQ section.
     */
    @Builder.Default
    private Boolean includeFaq = true;

    /**
     * Number of FAQ questions to generate (3-10).
     */
    @Builder.Default
    private Integer faqCount = 5;

    /**
     * Whether to include statistics and data points.
     */
    @Builder.Default
    private Boolean includeStats = true;

    /**
     * Whether to cite sources for claims and statistics.
     */
    @Builder.Default
    private Boolean citeSources = true;
}
