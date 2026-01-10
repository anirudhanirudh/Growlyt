package com.growlyt.module.content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for parsing AI-generated article response.
 * This structure matches the JSON output expected from the AI model.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiArticleResponse {

    /**
     * SEO-optimized article title with focus keyphrase.
     */
    private String title;

    /**
     * Primary keyword phrase for SEO optimization.
     */
    private String focusKeyphrase;

    /**
     * SEO title for search results (under 60 characters).
     */
    private String metaTitle;

    /**
     * Meta description for search results (150-160 characters).
     */
    private String metaDescription;

    /**
     * Article excerpt/summary (150-300 characters).
     */
    private String excerpt;

    /**
     * Article sections with headings, content, and image prompts.
     */
    private List<Section> sections;

    /**
     * FAQ items for the FAQ section.
     */
    private List<FaqItem> faq;

    /**
     * Suggested tags for the article.
     */
    private List<String> tags;

    /**
     * Suggested category for the article.
     */
    private String category;

    /**
     * Represents a section of the article with heading, content, and image prompt.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Section {
        /**
         * Heading level: H2 or H3.
         */
        private String headingLevel;

        /**
         * Section heading text.
         */
        private String heading;

        /**
         * Section content in HTML format.
         */
        private String content;

        /**
         * DALL-E image prompt for this section.
         */
        private String imagePrompt;

        /**
         * Suggested alt text for the image.
         */
        private String suggestedImageAlt;
    }

    /**
     * Represents an FAQ question and answer.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FaqItem {
        /**
         * The question.
         */
        private String question;

        /**
         * The answer.
         */
        private String answer;
    }
}
