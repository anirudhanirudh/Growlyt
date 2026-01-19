package com.growlyt.module.competitor.service.extraction;

import com.growlyt.module.competitor.entity.ContentFormat;
import com.growlyt.module.competitor.entity.SearchIntent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Service for classifying content format and search intent.
 * Uses pattern-based classification and winning content pattern detection.
 */
@Service
@Slf4j
public class ContentClassifierService {

    // How-to patterns
    private static final List<Pattern> HOW_TO_PATTERNS = Arrays.asList(
            Pattern.compile("^how\\s+to\\s+", Pattern.CASE_INSENSITIVE),
            Pattern.compile("step[\\s-]by[\\s-]step", Pattern.CASE_INSENSITIVE),
            Pattern.compile("guide\\s+to\\s+", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\d+\\s+steps?\\s+to", Pattern.CASE_INSENSITIVE)
    );

    // Listicle patterns
    private static final List<Pattern> LISTICLE_PATTERNS = Arrays.asList(
            Pattern.compile("^\\d+\\s+(best|top|ways|tips|tricks|reasons|things|ideas)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("^(best|top)\\s+\\d+", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\d+\\s+.{5,50}\\s+(you|for|to|in)\\s+", Pattern.CASE_INSENSITIVE)
    );

    // Comparison patterns
    private static final List<Pattern> COMPARISON_PATTERNS = Arrays.asList(
            Pattern.compile("\\bvs\\.?\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bversus\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bcompare[d]?\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bcomparison\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\balternatives?\\s+to\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bdifference[s]?\\s+between\\b", Pattern.CASE_INSENSITIVE)
    );

    // Guide patterns
    private static final List<Pattern> GUIDE_PATTERNS = Arrays.asList(
            Pattern.compile("\\b(complete|ultimate|definitive|comprehensive|beginner'?s?)\\s+guide", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bguide\\s+to\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\beverything\\s+(you\\s+need\\s+to\\s+)?know", Pattern.CASE_INSENSITIVE)
    );

    // Review patterns
    private static final List<Pattern> REVIEW_PATTERNS = Arrays.asList(
            Pattern.compile("\\breview\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(honest|in-depth|detailed)\\s+.*\\breview", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bpros\\s+and\\s+cons\\b", Pattern.CASE_INSENSITIVE)
    );

    // Case study patterns
    private static final List<Pattern> CASE_STUDY_PATTERNS = Arrays.asList(
            Pattern.compile("\\bcase\\s+stud(y|ies)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bhow\\s+.+\\s+(grew|increased|achieved|generated|got)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bsuccess\\s+story\\b", Pattern.CASE_INSENSITIVE)
    );

    // Tutorial patterns
    private static final List<Pattern> TUTORIAL_PATTERNS = Arrays.asList(
            Pattern.compile("\\btutorial\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(learn|learning)\\s+.+\\s+(with|using|in)", Pattern.CASE_INSENSITIVE)
    );

    // FAQ patterns
    private static final List<Pattern> FAQ_PATTERNS = Arrays.asList(
            Pattern.compile("\\bfaq\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bfrequently\\s+asked\\s+questions", Pattern.CASE_INSENSITIVE),
            Pattern.compile("^(what|why|how|when|where|who|which)\\s+is\\s+", Pattern.CASE_INSENSITIVE)
    );

    // News patterns
    private static final List<Pattern> NEWS_PATTERNS = Arrays.asList(
            Pattern.compile("\\b(announces?|launches?|releases?|unveils?)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(new|latest|breaking|just\\s+in)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b\\d{4}\\b") // Year in title often indicates news/updates
    );

    // Winning patterns for SEO
    private static final Map<String, Pattern> WINNING_PATTERNS = new LinkedHashMap<>() {{
        put("X vs Y comparison", Pattern.compile("\\b\\w+\\s+vs\\.?\\s+\\w+", Pattern.CASE_INSENSITIVE));
        put("Best [tools/software]", Pattern.compile("\\b(best|top)\\s+\\w+\\s+(tools?|software|apps?|platforms?|services?)", Pattern.CASE_INSENSITIVE));
        put("Alternatives to X", Pattern.compile("\\b\\w+\\s+alternatives?", Pattern.CASE_INSENSITIVE));
        put("How to [action]", Pattern.compile("\\bhow\\s+to\\s+\\w+", Pattern.CASE_INSENSITIVE));
        put("Ultimate/Complete Guide", Pattern.compile("\\b(ultimate|complete|definitive)\\s+guide", Pattern.CASE_INSENSITIVE));
        put("[Number] Tips/Ways", Pattern.compile("\\b\\d+\\s+(tips?|ways?|tricks?|ideas?|methods?)", Pattern.CASE_INSENSITIVE));
        put("What is [topic]", Pattern.compile("\\bwhat\\s+is\\s+\\w+", Pattern.CASE_INSENSITIVE));
        put("[Year] Guide/Review", Pattern.compile("\\b(20\\d{2})\\s+(guide|review|best)", Pattern.CASE_INSENSITIVE));
        put("Free [resource]", Pattern.compile("\\bfree\\s+\\w+\\s+(template|tool|guide|download)", Pattern.CASE_INSENSITIVE));
        put("Step-by-step", Pattern.compile("\\bstep[\\s-]by[\\s-]step", Pattern.CASE_INSENSITIVE));
    }};

    // Search intent patterns
    private static final Map<SearchIntent, List<Pattern>> INTENT_PATTERNS = new EnumMap<>(SearchIntent.class);

    static {
        INTENT_PATTERNS.put(SearchIntent.INFORMATIONAL, Arrays.asList(
                Pattern.compile("\\b(how|what|why|when|where|who|which)\\s+", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(guide|tutorial|learn|understand|explain|definition)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(tips|tricks|ideas|ways|examples)", Pattern.CASE_INSENSITIVE)
        ));

        INTENT_PATTERNS.put(SearchIntent.COMMERCIAL, Arrays.asList(
                Pattern.compile("\\b(best|top|review|compare|vs|versus|alternative)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(pros|cons|features|pricing|cost)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(comparison|benchmark|rating)", Pattern.CASE_INSENSITIVE)
        ));

        INTENT_PATTERNS.put(SearchIntent.TRANSACTIONAL, Arrays.asList(
                Pattern.compile("\\b(buy|purchase|order|get|download|subscribe)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(free|trial|demo|discount|coupon|deal)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(sign[\\s-]?up|register|start|begin)", Pattern.CASE_INSENSITIVE)
        ));

        INTENT_PATTERNS.put(SearchIntent.NAVIGATIONAL, Arrays.asList(
                Pattern.compile("\\b(login|signin|sign[\\s-]?in|account|dashboard)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(support|help|contact|about)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\b(official|home|main|site)", Pattern.CASE_INSENSITIVE)
        ));
    }

    /**
     * Classify content format and search intent.
     *
     * @param title The page title
     * @param h1 The H1 heading
     * @param url The page URL
     * @param hasHowToSchema Whether the page has HowTo schema
     * @param hasFaqSchema Whether the page has FAQ schema
     * @return Classification result
     */
    public ClassificationResult classify(String title, String h1, String url, boolean hasHowToSchema, boolean hasFaqSchema) {
        ClassificationResult result = new ClassificationResult();

        // Combine title and H1 for analysis
        String combinedText = (title != null ? title : "") + " " + (h1 != null ? h1 : "");
        combinedText = combinedText.trim();

        // Classify format
        result.format = classifyFormat(combinedText, hasHowToSchema, hasFaqSchema);

        // Detect winning patterns
        result.winningPatterns = detectWinningPatterns(combinedText);

        // Classify search intent
        result.intent = classifyIntent(combinedText, url);

        log.debug("Classified '{}': format={}, intent={}, patterns={}",
                truncate(combinedText, 50), result.format, result.intent, result.winningPatterns);

        return result;
    }

    /**
     * Classify content format.
     */
    private ContentFormat classifyFormat(String text, boolean hasHowToSchema, boolean hasFaqSchema) {
        if (text == null || text.isBlank()) {
            return ContentFormat.OTHER;
        }

        // Schema takes priority
        if (hasHowToSchema) return ContentFormat.HOW_TO;
        if (hasFaqSchema) return ContentFormat.FAQ;

        // Pattern matching
        if (matchesAny(text, HOW_TO_PATTERNS)) return ContentFormat.HOW_TO;
        if (matchesAny(text, COMPARISON_PATTERNS)) return ContentFormat.COMPARISON;
        if (matchesAny(text, LISTICLE_PATTERNS)) return ContentFormat.LISTICLE;
        if (matchesAny(text, GUIDE_PATTERNS)) return ContentFormat.GUIDE;
        if (matchesAny(text, REVIEW_PATTERNS)) return ContentFormat.REVIEW;
        if (matchesAny(text, CASE_STUDY_PATTERNS)) return ContentFormat.CASE_STUDY;
        if (matchesAny(text, TUTORIAL_PATTERNS)) return ContentFormat.TUTORIAL;
        if (matchesAny(text, FAQ_PATTERNS)) return ContentFormat.FAQ;
        if (matchesAny(text, NEWS_PATTERNS)) return ContentFormat.NEWS;

        return ContentFormat.OTHER;
    }

    /**
     * Detect winning content patterns.
     */
    private List<String> detectWinningPatterns(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        List<String> detected = new ArrayList<>();
        for (Map.Entry<String, Pattern> entry : WINNING_PATTERNS.entrySet()) {
            if (entry.getValue().matcher(text).find()) {
                detected.add(entry.getKey());
            }
        }
        return detected;
    }

    /**
     * Classify search intent.
     */
    private SearchIntent classifyIntent(String text, String url) {
        if (text == null || text.isBlank()) {
            return SearchIntent.INFORMATIONAL;
        }

        String combined = text + " " + (url != null ? url : "");

        // Count matches for each intent
        Map<SearchIntent, Integer> scores = new EnumMap<>(SearchIntent.class);
        for (SearchIntent intent : SearchIntent.values()) {
            scores.put(intent, 0);
        }

        for (Map.Entry<SearchIntent, List<Pattern>> entry : INTENT_PATTERNS.entrySet()) {
            for (Pattern pattern : entry.getValue()) {
                if (pattern.matcher(combined).find()) {
                    scores.merge(entry.getKey(), 1, Integer::sum);
                }
            }
        }

        // Find highest scoring intent
        SearchIntent bestIntent = SearchIntent.INFORMATIONAL;
        int bestScore = 0;

        for (Map.Entry<SearchIntent, Integer> entry : scores.entrySet()) {
            if (entry.getValue() > bestScore) {
                bestScore = entry.getValue();
                bestIntent = entry.getKey();
            }
        }

        return bestIntent;
    }

    /**
     * Check if text matches any pattern in the list.
     */
    private boolean matchesAny(String text, List<Pattern> patterns) {
        for (Pattern pattern : patterns) {
            if (pattern.matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Truncate text for logging.
     */
    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }

    /**
     * Result of content classification.
     */
    public static class ClassificationResult {
        public ContentFormat format = ContentFormat.OTHER;
        public SearchIntent intent = SearchIntent.INFORMATIONAL;
        public List<String> winningPatterns = new ArrayList<>();
    }
}
