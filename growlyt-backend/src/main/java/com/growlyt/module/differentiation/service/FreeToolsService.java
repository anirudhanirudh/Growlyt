package com.growlyt.module.differentiation.service;

import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.FreeToolUsage;
import com.growlyt.module.differentiation.repository.FreeToolUsageRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for free public tools (lead generation).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FreeToolsService {

    private final FreeToolUsageRepository usageRepository;

    // Power words for headline analysis
    private static final List<String> POWER_WORDS = List.of(
            "amazing", "breakthrough", "exclusive", "free", "guaranteed", "instant",
            "new", "proven", "secret", "ultimate", "you", "your"
    );

    // Emotional words for headline analysis
    private static final List<String> EMOTIONAL_WORDS = List.of(
            "love", "hate", "fear", "joy", "anger", "surprise", "disgust", "trust",
            "anticipation", "sadness", "happy", "sad", "worried", "excited", "anxious"
    );

    /**
     * Run SEO audit on a URL.
     */
    @Transactional
    public SeoAuditResponse runSeoAudit(SeoAuditRequest request, HttpServletRequest httpRequest) {
        // Track usage
        FreeToolUsage usage = trackUsage(FreeToolUsage.ToolType.SEO_AUDIT, request.getUrl(), null, request.getEmail(), httpRequest);

        // In a real implementation, this would scrape and analyze the URL
        // For now, we return simulated results
        SeoAuditResponse response = simulateSeoAudit(request.getUrl());

        // Update usage with results
        usage.setOutputScore(response.getOverallScore());
        usage.setOutputSummary(Map.of(
                "grade", response.getGrade(),
                "issueCount", response.getIssues().size()
        ));
        usageRepository.save(usage);

        log.info("SEO audit completed for URL: {}", request.getUrl());

        return response;
    }

    /**
     * Grade content quality.
     */
    @Transactional
    public ContentGraderResponse gradeContent(ContentGraderRequest request, HttpServletRequest httpRequest) {
        // Track usage
        FreeToolUsage usage = trackUsage(FreeToolUsage.ToolType.CONTENT_GRADER, null, request.getContent(), request.getEmail(), httpRequest);

        // Analyze content
        ContentGraderResponse response = analyzeContent(request.getContent(), request.getTargetKeyword());

        // Update usage with results
        usage.setOutputScore(response.getOverallScore());
        usage.setOutputSummary(Map.of(
                "grade", response.getGrade(),
                "wordCount", response.getWordCount(),
                "readabilityScore", response.getReadability().getScore()
        ));
        usageRepository.save(usage);

        log.info("Content graded: score={}, wordCount={}", response.getOverallScore(), response.getWordCount());

        return response;
    }

    /**
     * Analyze headline effectiveness.
     */
    @Transactional
    public HeadlineAnalyzerResponse analyzeHeadline(HeadlineAnalyzerRequest request, HttpServletRequest httpRequest) {
        // Track usage
        FreeToolUsage usage = trackUsage(FreeToolUsage.ToolType.HEADLINE_ANALYZER, null, request.getHeadline(), request.getEmail(), httpRequest);

        // Analyze headline
        HeadlineAnalyzerResponse response = performHeadlineAnalysis(request.getHeadline());

        // Update usage with results
        usage.setOutputScore(response.getOverallScore());
        usage.setOutputSummary(Map.of(
                "grade", response.getGrade(),
                "headlineType", response.getHeadlineType()
        ));
        usageRepository.save(usage);

        log.info("Headline analyzed: score={}", response.getOverallScore());

        return response;
    }

    /**
     * Check keyword difficulty.
     */
    @Transactional
    public KeywordCheckerResponse checkKeyword(KeywordCheckerRequest request, HttpServletRequest httpRequest) {
        // Track usage
        FreeToolUsage usage = trackUsage(FreeToolUsage.ToolType.KEYWORD_CHECKER, null, request.getKeyword(), request.getEmail(), httpRequest);

        // Check keyword (in real implementation would use API data)
        KeywordCheckerResponse response = analyzeKeyword(request.getKeyword());

        // Update usage with results
        usage.setOutputScore(response.getDifficultyScore());
        usage.setOutputSummary(Map.of(
                "difficultyLevel", response.getDifficultyLevel(),
                "estimatedVolume", response.getEstimatedSearchVolume()
        ));
        usageRepository.save(usage);

        log.info("Keyword checked: {} - difficulty={}", request.getKeyword(), response.getDifficultyScore());

        return response;
    }

    // Helper methods

    private FreeToolUsage trackUsage(FreeToolUsage.ToolType toolType, String url, String text,
                                     String email, HttpServletRequest request) {
        FreeToolUsage usage = FreeToolUsage.builder()
                .toolType(toolType)
                .sessionId(request.getSession().getId())
                .email(email)
                .inputUrl(url)
                .inputText(text)
                .ipAddress(getClientIp(request))
                .userAgent(request.getHeader("User-Agent"))
                .referrerUrl(request.getHeader("Referer"))
                .utmSource(request.getParameter("utm_source"))
                .utmMedium(request.getParameter("utm_medium"))
                .utmCampaign(request.getParameter("utm_campaign"))
                .build();

        return usageRepository.save(usage);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private SeoAuditResponse simulateSeoAudit(String url) {
        // Simulated SEO audit results
        int score = 65 + new Random().nextInt(30); // 65-95
        String grade = score >= 90 ? "A" : score >= 80 ? "B" : score >= 70 ? "C" : score >= 60 ? "D" : "F";

        return SeoAuditResponse.builder()
                .url(url)
                .overallScore(score)
                .grade(grade)
                .categories(List.of(
                        SeoAuditResponse.AuditCategory.builder()
                                .name("Technical SEO")
                                .score(score - 5 + new Random().nextInt(10))
                                .status(score > 75 ? "good" : "needs_improvement")
                                .issueCount(3)
                                .build(),
                        SeoAuditResponse.AuditCategory.builder()
                                .name("On-Page SEO")
                                .score(score - 3 + new Random().nextInt(10))
                                .status(score > 75 ? "good" : "needs_improvement")
                                .issueCount(5)
                                .build(),
                        SeoAuditResponse.AuditCategory.builder()
                                .name("Content Quality")
                                .score(score + new Random().nextInt(10))
                                .status(score > 80 ? "good" : "average")
                                .issueCount(2)
                                .build()
                ))
                .issues(List.of(
                        SeoAuditResponse.Issue.builder()
                                .severity("high")
                                .category("Technical")
                                .title("Missing Meta Description")
                                .description("Your page does not have a meta description")
                                .howToFix("Add a unique meta description between 150-160 characters")
                                .build(),
                        SeoAuditResponse.Issue.builder()
                                .severity("medium")
                                .category("On-Page")
                                .title("Images Missing Alt Text")
                                .description("5 images are missing alt attributes")
                                .howToFix("Add descriptive alt text to all images")
                                .build()
                ))
                .recommendations(List.of(
                        "Add a unique meta description to improve CTR",
                        "Optimize page load speed by compressing images",
                        "Add internal links to related content"
                ))
                .technicalSeo(SeoAuditResponse.TechnicalSeo.builder()
                        .hasHttps(true)
                        .hasSitemap(true)
                        .hasRobotsTxt(true)
                        .pageLoadTime(2800)
                        .isMobileResponsive(true)
                        .brokenLinks(0)
                        .build())
                .contentAnalysis(SeoAuditResponse.ContentAnalysis.builder()
                        .wordCount(1450)
                        .headingCount(8)
                        .imageCount(5)
                        .imagesWithoutAlt(2)
                        .hasMetaDescription(false)
                        .hasMetaTitle(true)
                        .readabilityScore(72)
                        .build())
                .build();
    }

    private ContentGraderResponse analyzeContent(String content, String targetKeyword) {
        String[] words = content.split("\\s+");
        int wordCount = words.length;
        String[] sentences = content.split("[.!?]+");
        int sentenceCount = sentences.length;
        String[] paragraphs = content.split("\n\n+");
        int paragraphCount = paragraphs.length;

        double avgSentenceLength = (double) wordCount / Math.max(sentenceCount, 1);
        double avgWordLength = Arrays.stream(words)
                .mapToInt(String::length)
                .average()
                .orElse(5);

        // Calculate readability (simplified Flesch-Kincaid)
        int readabilityScore = Math.max(0, Math.min(100, 100 - (int)(avgSentenceLength * 1.5 + avgWordLength * 5)));

        // Calculate SEO score
        int seoScore = 50;
        if (targetKeyword != null && !targetKeyword.isEmpty()) {
            String lowerContent = content.toLowerCase();
            String lowerKeyword = targetKeyword.toLowerCase();
            int keywordCount = countOccurrences(lowerContent, lowerKeyword);
            int keywordDensity = (keywordCount * 100) / Math.max(wordCount, 1);

            if (keywordDensity >= 1 && keywordDensity <= 3) seoScore += 20;
            if (content.substring(0, Math.min(500, content.length())).toLowerCase().contains(lowerKeyword)) seoScore += 15;
            if (countOccurrences(content, "#") > 0) seoScore += 10; // Has headings
        } else {
            seoScore = 60;
        }

        // Calculate engagement score
        int engagementScore = 50;
        if (countOccurrences(content, "?") > 0) engagementScore += 15;
        if (content.contains("\n- ") || content.contains("\n* ")) engagementScore += 10; // Has lists
        if (wordCount > 1000) engagementScore += 10;

        int overallScore = (readabilityScore + seoScore + engagementScore) / 3;
        String grade = overallScore >= 90 ? "A+" : overallScore >= 80 ? "A" : overallScore >= 70 ? "B" :
                overallScore >= 60 ? "C" : overallScore >= 50 ? "D" : "F";

        return ContentGraderResponse.builder()
                .overallScore(overallScore)
                .grade(grade)
                .wordCount(wordCount)
                .sentenceCount(sentenceCount)
                .paragraphCount(paragraphCount)
                .readability(ContentGraderResponse.ReadabilityMetrics.builder()
                        .score(readabilityScore)
                        .level(readabilityScore >= 70 ? "Easy" : readabilityScore >= 50 ? "Moderate" : "Difficult")
                        .avgSentenceLength(avgSentenceLength)
                        .avgWordLength(avgWordLength)
                        .fleschKincaidGrade(Math.max(1, 12 - readabilityScore / 10))
                        .build())
                .seo(ContentGraderResponse.SeoMetrics.builder()
                        .score(seoScore)
                        .keywordDensity(targetKeyword != null ? (countOccurrences(content.toLowerCase(), targetKeyword.toLowerCase()) * 100) / Math.max(wordCount, 1) : 0)
                        .headingCount(countOccurrences(content, "#"))
                        .hasKeywordInFirstParagraph(targetKeyword != null && paragraphs.length > 0 && paragraphs[0].toLowerCase().contains(targetKeyword.toLowerCase()))
                        .hasKeywordInHeadings(targetKeyword != null && content.contains("#") && content.toLowerCase().contains(targetKeyword.toLowerCase()))
                        .internalLinkSuggestions(3)
                        .build())
                .engagement(ContentGraderResponse.EngagementMetrics.builder()
                        .score(engagementScore)
                        .questionCount(countOccurrences(content, "?"))
                        .bulletListCount(countOccurrences(content, "\n- ") + countOccurrences(content, "\n* "))
                        .hasCallToAction(content.toLowerCase().contains("sign up") || content.toLowerCase().contains("get started") || content.toLowerCase().contains("learn more"))
                        .estimatedReadTime(Math.max(1, wordCount / 200))
                        .build())
                .suggestions(List.of(
                        ContentGraderResponse.Suggestion.builder()
                                .type("readability")
                                .message("Consider breaking up longer sentences for better readability")
                                .priority("medium")
                                .impactScore(15)
                                .build(),
                        ContentGraderResponse.Suggestion.builder()
                                .type("seo")
                                .message("Add more internal links to related content")
                                .priority("high")
                                .impactScore(20)
                                .build()
                ))
                .build();
    }

    private HeadlineAnalyzerResponse performHeadlineAnalysis(String headline) {
        String[] words = headline.split("\\s+");
        int wordCount = words.length;
        int characterCount = headline.length();

        // Count power and emotional words
        List<String> foundPowerWords = new ArrayList<>();
        List<String> foundEmotionalWords = new ArrayList<>();
        String lowerHeadline = headline.toLowerCase();

        for (String word : POWER_WORDS) {
            if (lowerHeadline.contains(word)) {
                foundPowerWords.add(word);
            }
        }
        for (String word : EMOTIONAL_WORDS) {
            if (lowerHeadline.contains(word)) {
                foundEmotionalWords.add(word);
            }
        }

        boolean hasNumber = headline.matches(".*\\d+.*");
        boolean hasQuestion = headline.contains("?");

        // Calculate scores
        int emotionScore = Math.min(100, foundEmotionalWords.size() * 25 + 40);
        int powerScore = Math.min(100, foundPowerWords.size() * 20 + (hasNumber ? 15 : 0) + (hasQuestion ? 10 : 0) + 30);
        int clarityScore = wordCount >= 6 && wordCount <= 12 ? 80 : wordCount >= 4 && wordCount <= 15 ? 60 : 40;
        if (characterCount >= 40 && characterCount <= 70) clarityScore += 15;

        int overallScore = (emotionScore + powerScore + clarityScore) / 3;
        String grade = overallScore >= 85 ? "A+" : overallScore >= 75 ? "A" : overallScore >= 65 ? "B" :
                overallScore >= 55 ? "C" : overallScore >= 45 ? "D" : "F";

        // Determine headline type
        String headlineType = "Statement";
        if (hasQuestion) headlineType = "Question";
        else if (hasNumber) headlineType = "List/Number";
        else if (headline.toLowerCase().startsWith("how")) headlineType = "How-to";
        else if (headline.toLowerCase().startsWith("why")) headlineType = "Explainer";

        return HeadlineAnalyzerResponse.builder()
                .headline(headline)
                .overallScore(overallScore)
                .grade(grade)
                .wordCount(wordCount)
                .characterCount(characterCount)
                .headlineType(headlineType)
                .emotion(HeadlineAnalyzerResponse.EmotionAnalysis.builder()
                        .score(emotionScore)
                        .dominantEmotion(foundEmotionalWords.isEmpty() ? "Neutral" : foundEmotionalWords.get(0))
                        .emotionalWordCount(foundEmotionalWords.size())
                        .emotionalWords(foundEmotionalWords)
                        .build())
                .power(HeadlineAnalyzerResponse.PowerAnalysis.builder()
                        .score(powerScore)
                        .powerWordCount(foundPowerWords.size())
                        .powerWords(foundPowerWords)
                        .hasNumber(hasNumber)
                        .hasQuestion(hasQuestion)
                        .build())
                .clarity(HeadlineAnalyzerResponse.ClarityAnalysis.builder()
                        .score(clarityScore)
                        .isSpecific(hasNumber || headline.contains(":"))
                        .hasActionWord(headline.toLowerCase().matches(".*(get|learn|discover|find|create|build|start|stop|avoid).*"))
                        .readabilityLevel(wordCount <= 10 ? "Easy" : wordCount <= 15 ? "Moderate" : "Complex")
                        .build())
                .suggestions(generateHeadlineSuggestions(headline, hasNumber, hasQuestion, foundPowerWords.size()))
                .alternativeHeadlines(generateAlternativeHeadlines(headline))
                .build();
    }

    private List<String> generateHeadlineSuggestions(String headline, boolean hasNumber, boolean hasQuestion, int powerWordCount) {
        List<String> suggestions = new ArrayList<>();
        if (!hasNumber) {
            suggestions.add("Consider adding a number for specificity (e.g., '7 Ways to...')");
        }
        if (powerWordCount == 0) {
            suggestions.add("Add power words like 'Ultimate', 'Essential', or 'Proven'");
        }
        if (headline.length() > 70) {
            suggestions.add("Shorten headline for better display in search results (aim for 50-60 characters)");
        }
        if (headline.length() < 30) {
            suggestions.add("Consider making headline more descriptive");
        }
        return suggestions;
    }

    private List<String> generateAlternativeHeadlines(String headline) {
        return List.of(
                "The Ultimate Guide to " + headline.replaceAll("^(The|How to|Why|What)\\s+", ""),
                "10 " + headline.replaceAll("^(The|How to|Why|What)\\s+", "") + " Tips",
                headline + " (And Why It Matters)"
        );
    }

    private KeywordCheckerResponse analyzeKeyword(String keyword) {
        // Simulate keyword analysis (in real implementation would use API data)
        int wordCount = keyword.split("\\s+").length;

        // Simulate difficulty based on keyword length (longer = easier)
        int difficulty = Math.max(10, Math.min(90, 70 - (wordCount * 10) + new Random().nextInt(20)));
        String difficultyLevel = difficulty >= 70 ? "Hard" : difficulty >= 40 ? "Medium" : "Easy";

        // Simulate volume (longer keywords = lower volume)
        int volume = Math.max(100, 10000 - (wordCount * 2000) + new Random().nextInt(3000));

        // Simulate CPC
        BigDecimal cpc = new BigDecimal(String.format("%.2f", 0.5 + new Random().nextDouble() * 5));

        return KeywordCheckerResponse.builder()
                .keyword(keyword)
                .difficultyScore(difficulty)
                .difficultyLevel(difficultyLevel)
                .estimatedSearchVolume(volume)
                .estimatedCpc(cpc)
                .competitionLevel(difficulty >= 60 ? "High" : difficulty >= 30 ? "Medium" : "Low")
                .relatedKeywords(List.of(
                        KeywordCheckerResponse.RelatedKeyword.builder()
                                .keyword(keyword + " guide")
                                .estimatedVolume((int)(volume * 0.4))
                                .difficulty(difficulty - 10)
                                .type("variation")
                                .build(),
                        KeywordCheckerResponse.RelatedKeyword.builder()
                                .keyword("best " + keyword)
                                .estimatedVolume((int)(volume * 0.6))
                                .difficulty(difficulty + 5)
                                .type("modifier")
                                .build(),
                        KeywordCheckerResponse.RelatedKeyword.builder()
                                .keyword(keyword + " tips")
                                .estimatedVolume((int)(volume * 0.3))
                                .difficulty(difficulty - 15)
                                .type("variation")
                                .build()
                ))
                .contentSuggestions(List.of(
                        "Create a comprehensive guide targeting this keyword",
                        "Consider writing a comparison article",
                        "Add a FAQ section to capture question-based searches"
                ))
                .searchIntent(KeywordCheckerResponse.SearchIntent.builder()
                        .primaryIntent(keyword.startsWith("how") || keyword.startsWith("what") ? "informational" :
                                keyword.contains("buy") || keyword.contains("price") ? "transactional" : "informational")
                        .informationalScore(60)
                        .transactionalScore(20)
                        .navigationalScore(5)
                        .commercialScore(15)
                        .build())
                .build();
    }

    private int countOccurrences(String text, String search) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(search, index)) != -1) {
            count++;
            index += search.length();
        }
        return count;
    }
}
