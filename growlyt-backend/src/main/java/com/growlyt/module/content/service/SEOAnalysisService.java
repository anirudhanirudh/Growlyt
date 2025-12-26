package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.SEOAnalysisResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class SEOAnalysisService {

    private static final int MIN_TITLE_LENGTH = 30;
    private static final int MAX_TITLE_LENGTH = 60;
    private static final int MIN_META_DESC_LENGTH = 120;
    private static final int MAX_META_DESC_LENGTH = 160;
    private static final int MIN_WORD_COUNT = 300;
    private static final int RECOMMENDED_WORD_COUNT = 1500;
    private static final double MIN_KEYWORD_DENSITY = 0.5;
    private static final double MAX_KEYWORD_DENSITY = 2.5;

    public SEOAnalysisResponse analyzeContent(String content, String title, String metaTitle,
                                               String metaDescription, String primaryKeyword) {
        Map<String, SEOAnalysisResponse.CheckResult> checks = new LinkedHashMap<>();
        List<SEOAnalysisResponse.SEORecommendation> recommendations = new ArrayList<>();

        int score = 100;

        // Title checks
        score -= checkTitle(title, metaTitle, primaryKeyword, checks, recommendations);

        // Meta description checks
        score -= checkMetaDescription(metaDescription, primaryKeyword, checks, recommendations);

        // Content checks
        score -= checkContent(content, primaryKeyword, checks, recommendations);

        // Keyword checks
        if (primaryKeyword != null && !primaryKeyword.isBlank()) {
            score -= checkKeywordUsage(content, title, metaTitle, metaDescription, primaryKeyword, checks, recommendations);
        }

        // Readability checks
        score -= checkReadability(content, checks, recommendations);

        // Structure checks
        score -= checkStructure(content, checks, recommendations);

        // Internal linking suggestions
        addInternalLinkingSuggestions(content, recommendations);

        return SEOAnalysisResponse.builder()
                .overallScore(Math.max(0, Math.min(100, score)))
                .checks(checks)
                .recommendations(recommendations)
                .build();
    }

    private int checkTitle(String title, String metaTitle, String primaryKeyword,
                           Map<String, SEOAnalysisResponse.CheckResult> checks,
                           List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        int penalty = 0;
        String effectiveTitle = metaTitle != null && !metaTitle.isBlank() ? metaTitle : title;

        if (effectiveTitle == null || effectiveTitle.isBlank()) {
            checks.put("title_present", SEOAnalysisResponse.CheckResult.builder()
                    .status("ERROR")
                    .message("No title found")
                    .value(null)
                    .recommended("Add a compelling title between 30-60 characters")
                    .build());
            penalty += 20;
            return penalty;
        }

        int titleLength = effectiveTitle.length();

        if (titleLength < MIN_TITLE_LENGTH) {
            checks.put("title_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Title is too short")
                    .value(titleLength)
                    .recommended(MIN_TITLE_LENGTH + "-" + MAX_TITLE_LENGTH + " characters")
                    .build());
            penalty += 10;
            recommendations.add(createRecommendation("TITLE", "MEDIUM",
                    "Expand your title to be more descriptive (currently " + titleLength + " characters, aim for " + MIN_TITLE_LENGTH + "-" + MAX_TITLE_LENGTH + ")"));
        } else if (titleLength > MAX_TITLE_LENGTH) {
            checks.put("title_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Title may be truncated in search results")
                    .value(titleLength)
                    .recommended(MIN_TITLE_LENGTH + "-" + MAX_TITLE_LENGTH + " characters")
                    .build());
            penalty += 5;
            recommendations.add(createRecommendation("TITLE", "LOW",
                    "Consider shortening your title to avoid truncation in search results"));
        } else {
            checks.put("title_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Title length is optimal")
                    .value(titleLength)
                    .recommended(MIN_TITLE_LENGTH + "-" + MAX_TITLE_LENGTH + " characters")
                    .build());
        }

        // Check keyword in title
        if (primaryKeyword != null && !primaryKeyword.isBlank()) {
            boolean keywordInTitle = effectiveTitle.toLowerCase().contains(primaryKeyword.toLowerCase());
            if (!keywordInTitle) {
                checks.put("keyword_in_title", SEOAnalysisResponse.CheckResult.builder()
                        .status("WARNING")
                        .message("Primary keyword not found in title")
                        .value(false)
                        .recommended("Include '" + primaryKeyword + "' in your title")
                        .build());
                penalty += 10;
                recommendations.add(createRecommendation("KEYWORD", "HIGH",
                        "Add your primary keyword '" + primaryKeyword + "' to the title"));
            } else {
                checks.put("keyword_in_title", SEOAnalysisResponse.CheckResult.builder()
                        .status("OK")
                        .message("Primary keyword found in title")
                        .value(true)
                        .recommended(null)
                        .build());
            }
        }

        return penalty;
    }

    private int checkMetaDescription(String metaDescription, String primaryKeyword,
                                      Map<String, SEOAnalysisResponse.CheckResult> checks,
                                      List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        int penalty = 0;

        if (metaDescription == null || metaDescription.isBlank()) {
            checks.put("meta_description_present", SEOAnalysisResponse.CheckResult.builder()
                    .status("ERROR")
                    .message("No meta description found")
                    .value(null)
                    .recommended("Add a meta description between 120-160 characters")
                    .build());
            penalty += 15;
            recommendations.add(createRecommendation("META", "HIGH",
                    "Add a compelling meta description to improve click-through rates"));
            return penalty;
        }

        int descLength = metaDescription.length();

        if (descLength < MIN_META_DESC_LENGTH) {
            checks.put("meta_description_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Meta description is too short")
                    .value(descLength)
                    .recommended(MIN_META_DESC_LENGTH + "-" + MAX_META_DESC_LENGTH + " characters")
                    .build());
            penalty += 8;
            recommendations.add(createRecommendation("META", "MEDIUM",
                    "Expand your meta description to provide more context (currently " + descLength + " characters)"));
        } else if (descLength > MAX_META_DESC_LENGTH) {
            checks.put("meta_description_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Meta description may be truncated")
                    .value(descLength)
                    .recommended(MIN_META_DESC_LENGTH + "-" + MAX_META_DESC_LENGTH + " characters")
                    .build());
            penalty += 5;
        } else {
            checks.put("meta_description_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Meta description length is optimal")
                    .value(descLength)
                    .recommended(MIN_META_DESC_LENGTH + "-" + MAX_META_DESC_LENGTH + " characters")
                    .build());
        }

        // Check keyword in meta description
        if (primaryKeyword != null && !primaryKeyword.isBlank()) {
            boolean keywordInMeta = metaDescription.toLowerCase().contains(primaryKeyword.toLowerCase());
            if (!keywordInMeta) {
                checks.put("keyword_in_meta", SEOAnalysisResponse.CheckResult.builder()
                        .status("WARNING")
                        .message("Primary keyword not found in meta description")
                        .value(false)
                        .recommended("Include '" + primaryKeyword + "' in your meta description")
                        .build());
                penalty += 5;
            } else {
                checks.put("keyword_in_meta", SEOAnalysisResponse.CheckResult.builder()
                        .status("OK")
                        .message("Primary keyword found in meta description")
                        .value(true)
                        .recommended(null)
                        .build());
            }
        }

        return penalty;
    }

    private int checkContent(String content, String primaryKeyword,
                             Map<String, SEOAnalysisResponse.CheckResult> checks,
                             List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        int penalty = 0;

        if (content == null || content.isBlank()) {
            checks.put("content_present", SEOAnalysisResponse.CheckResult.builder()
                    .status("ERROR")
                    .message("No content found")
                    .value(null)
                    .recommended("Add content to your article")
                    .build());
            return 30;
        }

        // Strip HTML for word count
        String textContent = content.replaceAll("<[^>]+>", " ").trim();
        int wordCount = textContent.split("\\s+").length;

        if (wordCount < MIN_WORD_COUNT) {
            checks.put("word_count", SEOAnalysisResponse.CheckResult.builder()
                    .status("ERROR")
                    .message("Content is too short for good SEO")
                    .value(wordCount)
                    .recommended("At least " + MIN_WORD_COUNT + " words, ideally " + RECOMMENDED_WORD_COUNT + "+")
                    .build());
            penalty += 20;
            recommendations.add(createRecommendation("CONTENT", "HIGH",
                    "Add more content - currently " + wordCount + " words, aim for at least " + RECOMMENDED_WORD_COUNT));
        } else if (wordCount < RECOMMENDED_WORD_COUNT) {
            checks.put("word_count", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Content could be more comprehensive")
                    .value(wordCount)
                    .recommended(RECOMMENDED_WORD_COUNT + "+ words for comprehensive coverage")
                    .build());
            penalty += 5;
            recommendations.add(createRecommendation("CONTENT", "MEDIUM",
                    "Consider expanding content for better ranking potential (currently " + wordCount + " words)"));
        } else {
            checks.put("word_count", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Good content length")
                    .value(wordCount)
                    .recommended(null)
                    .build());
        }

        return penalty;
    }

    private int checkKeywordUsage(String content, String title, String metaTitle, String metaDescription,
                                   String primaryKeyword, Map<String, SEOAnalysisResponse.CheckResult> checks,
                                   List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        int penalty = 0;

        String textContent = content.replaceAll("<[^>]+>", " ").toLowerCase();
        String keywordLower = primaryKeyword.toLowerCase();

        // Count keyword occurrences
        int keywordCount = 0;
        int index = 0;
        while ((index = textContent.indexOf(keywordLower, index)) != -1) {
            keywordCount++;
            index += keywordLower.length();
        }

        int wordCount = textContent.split("\\s+").length;
        double keywordDensity = wordCount > 0 ? (double) keywordCount * 100 / wordCount : 0;

        if (keywordDensity < MIN_KEYWORD_DENSITY) {
            checks.put("keyword_density", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Keyword density is too low")
                    .value(String.format("%.2f%%", keywordDensity))
                    .recommended(MIN_KEYWORD_DENSITY + "%-" + MAX_KEYWORD_DENSITY + "%")
                    .build());
            penalty += 8;
            recommendations.add(createRecommendation("KEYWORD", "MEDIUM",
                    "Use your primary keyword '" + primaryKeyword + "' more naturally throughout the content"));
        } else if (keywordDensity > MAX_KEYWORD_DENSITY) {
            checks.put("keyword_density", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Keyword density may be too high (keyword stuffing risk)")
                    .value(String.format("%.2f%%", keywordDensity))
                    .recommended(MIN_KEYWORD_DENSITY + "%-" + MAX_KEYWORD_DENSITY + "%")
                    .build());
            penalty += 10;
            recommendations.add(createRecommendation("KEYWORD", "HIGH",
                    "Reduce keyword usage to avoid over-optimization penalties"));
        } else {
            checks.put("keyword_density", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Keyword density is optimal")
                    .value(String.format("%.2f%%", keywordDensity))
                    .recommended(MIN_KEYWORD_DENSITY + "%-" + MAX_KEYWORD_DENSITY + "%")
                    .build());
        }

        // Check keyword in first paragraph
        String firstParagraph = extractFirstParagraph(content).toLowerCase();
        boolean keywordInFirstPara = firstParagraph.contains(keywordLower);

        if (!keywordInFirstPara) {
            checks.put("keyword_in_intro", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Primary keyword not found in first paragraph")
                    .value(false)
                    .recommended("Include keyword in the introduction")
                    .build());
            penalty += 5;
            recommendations.add(createRecommendation("KEYWORD", "MEDIUM",
                    "Add your primary keyword to the first paragraph for better relevance signals"));
        } else {
            checks.put("keyword_in_intro", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Primary keyword found in introduction")
                    .value(true)
                    .recommended(null)
                    .build());
        }

        return penalty;
    }

    private int checkReadability(String content, Map<String, SEOAnalysisResponse.CheckResult> checks,
                                  List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        int penalty = 0;

        String textContent = content.replaceAll("<[^>]+>", " ").trim();
        String[] sentences = textContent.split("[.!?]+");
        int sentenceCount = sentences.length;

        if (sentenceCount == 0) return 0;

        // Calculate average sentence length
        int totalWords = textContent.split("\\s+").length;
        double avgSentenceLength = (double) totalWords / sentenceCount;

        if (avgSentenceLength > 25) {
            checks.put("sentence_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Sentences are too long on average")
                    .value(String.format("%.1f words", avgSentenceLength))
                    .recommended("15-20 words per sentence")
                    .build());
            penalty += 5;
            recommendations.add(createRecommendation("READABILITY", "MEDIUM",
                    "Break up long sentences to improve readability"));
        } else {
            checks.put("sentence_length", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Good average sentence length")
                    .value(String.format("%.1f words", avgSentenceLength))
                    .recommended(null)
                    .build());
        }

        // Check for passive voice (simple heuristic)
        int passiveCount = countPassiveVoice(textContent);
        double passivePercentage = sentenceCount > 0 ? (double) passiveCount * 100 / sentenceCount : 0;

        if (passivePercentage > 20) {
            checks.put("passive_voice", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("High use of passive voice")
                    .value(String.format("%.0f%%", passivePercentage))
                    .recommended("Less than 20%")
                    .build());
            penalty += 3;
            recommendations.add(createRecommendation("READABILITY", "LOW",
                    "Consider using more active voice for engaging content"));
        } else {
            checks.put("passive_voice", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Good use of active voice")
                    .value(String.format("%.0f%%", passivePercentage))
                    .recommended(null)
                    .build());
        }

        return penalty;
    }

    private int checkStructure(String content, Map<String, SEOAnalysisResponse.CheckResult> checks,
                                List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        int penalty = 0;

        // Check for headings
        Pattern h2Pattern = Pattern.compile("<h2[^>]*>", Pattern.CASE_INSENSITIVE);
        Pattern h3Pattern = Pattern.compile("<h3[^>]*>", Pattern.CASE_INSENSITIVE);

        int h2Count = countMatches(h2Pattern, content);
        int h3Count = countMatches(h3Pattern, content);

        if (h2Count == 0) {
            checks.put("headings", SEOAnalysisResponse.CheckResult.builder()
                    .status("ERROR")
                    .message("No H2 headings found")
                    .value(0)
                    .recommended("Use H2 headings to structure your content")
                    .build());
            penalty += 10;
            recommendations.add(createRecommendation("STRUCTURE", "HIGH",
                    "Add H2 headings to break up your content and improve scannability"));
        } else if (h2Count < 3) {
            checks.put("headings", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("Few H2 headings")
                    .value(h2Count)
                    .recommended("3-8 H2 headings for comprehensive content")
                    .build());
            penalty += 5;
            recommendations.add(createRecommendation("STRUCTURE", "MEDIUM",
                    "Add more H2 headings to improve content structure"));
        } else {
            checks.put("headings", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Good heading structure")
                    .value(h2Count + " H2, " + h3Count + " H3")
                    .recommended(null)
                    .build());
        }

        // Check for images
        Pattern imgPattern = Pattern.compile("<img[^>]*>", Pattern.CASE_INSENSITIVE);
        int imgCount = countMatches(imgPattern, content);

        if (imgCount == 0) {
            checks.put("images", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("No images found in content")
                    .value(0)
                    .recommended("Add relevant images with alt text")
                    .build());
            penalty += 5;
            recommendations.add(createRecommendation("MEDIA", "MEDIUM",
                    "Add images to make your content more engaging and shareable"));
        } else {
            // Check for alt text
            Pattern imgWithAltPattern = Pattern.compile("<img[^>]*alt=['\"][^'\"]+['\"][^>]*>", Pattern.CASE_INSENSITIVE);
            int imgWithAltCount = countMatches(imgWithAltPattern, content);

            if (imgWithAltCount < imgCount) {
                checks.put("images", SEOAnalysisResponse.CheckResult.builder()
                        .status("WARNING")
                        .message("Some images missing alt text")
                        .value(imgWithAltCount + "/" + imgCount + " with alt text")
                        .recommended("All images should have descriptive alt text")
                        .build());
                penalty += 3;
                recommendations.add(createRecommendation("MEDIA", "MEDIUM",
                        "Add alt text to all images for accessibility and SEO"));
            } else {
                checks.put("images", SEOAnalysisResponse.CheckResult.builder()
                        .status("OK")
                        .message("Images with proper alt text")
                        .value(imgCount + " images")
                        .recommended(null)
                        .build());
            }
        }

        // Check for internal links
        Pattern linkPattern = Pattern.compile("<a[^>]*href=['\"][^'\"]+['\"][^>]*>", Pattern.CASE_INSENSITIVE);
        int linkCount = countMatches(linkPattern, content);

        if (linkCount == 0) {
            checks.put("internal_links", SEOAnalysisResponse.CheckResult.builder()
                    .status("WARNING")
                    .message("No links found in content")
                    .value(0)
                    .recommended("Add 2-5 relevant internal links")
                    .build());
            penalty += 5;
        } else {
            checks.put("internal_links", SEOAnalysisResponse.CheckResult.builder()
                    .status("OK")
                    .message("Links present in content")
                    .value(linkCount + " links")
                    .recommended(null)
                    .build());
        }

        return penalty;
    }

    private void addInternalLinkingSuggestions(String content, List<SEOAnalysisResponse.SEORecommendation> recommendations) {
        // This would integrate with the article database to suggest relevant internal links
        // For now, add a generic recommendation

        Pattern linkPattern = Pattern.compile("<a[^>]*href=['\"][^'\"]+['\"][^>]*>", Pattern.CASE_INSENSITIVE);
        int linkCount = countMatches(linkPattern, content);

        if (linkCount < 3) {
            SEOAnalysisResponse.SEORecommendation linkRec = SEOAnalysisResponse.SEORecommendation.builder()
                    .type("INTERNAL_LINKS")
                    .priority("MEDIUM")
                    .message("Add more internal links to related content to improve site structure and user engagement")
                    .suggestions(Collections.emptyList()) // Would be populated with actual suggestions
                    .build();
            recommendations.add(linkRec);
        }
    }

    private SEOAnalysisResponse.SEORecommendation createRecommendation(String type, String priority, String message) {
        return SEOAnalysisResponse.SEORecommendation.builder()
                .type(type)
                .priority(priority)
                .message(message)
                .suggestions(Collections.emptyList())
                .build();
    }

    private String extractFirstParagraph(String content) {
        Pattern pPattern = Pattern.compile("<p[^>]*>(.*?)</p>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pPattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).replaceAll("<[^>]+>", "");
        }
        // Fallback: first 200 characters
        String text = content.replaceAll("<[^>]+>", " ").trim();
        return text.length() > 200 ? text.substring(0, 200) : text;
    }

    private int countPassiveVoice(String text) {
        // Simple heuristic: count "was/were/been + past participle" patterns
        Pattern passivePattern = Pattern.compile("\\b(was|were|been|being|is|are)\\s+\\w+ed\\b", Pattern.CASE_INSENSITIVE);
        return countMatches(passivePattern, text);
    }

    private int countMatches(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }
}
