package com.growlyt.module.competitor.service.extraction;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for extracting clean article content from HTML pages.
 * Uses a Readability-like algorithm to remove boilerplate and extract main content.
 */
@Service
@Slf4j
public class ContentExtractorService {

    // Tags to remove completely
    private static final Set<String> REMOVE_TAGS = Set.of(
            "script", "style", "noscript", "iframe", "svg", "form",
            "header", "footer", "nav", "aside", "advertisement"
    );

    // Tags likely to be boilerplate
    private static final Set<String> BOILERPLATE_PATTERNS = Set.of(
            "sidebar", "widget", "social", "share", "comment", "advertisement",
            "ad-", "ads-", "promo", "banner", "newsletter", "subscribe",
            "related", "recommended", "popular", "trending", "footer",
            "cookie", "modal", "popup"
    );

    // Content container patterns
    private static final Set<String> CONTENT_PATTERNS = Set.of(
            "article", "post", "entry", "content", "main", "body",
            "blog", "story", "text"
    );

    /**
     * Extract clean article content from HTML.
     *
     * @param html The raw HTML
     * @param url The page URL (for logging)
     * @return Extracted content
     */
    public ContentExtractionResult extract(String html, String url) {
        if (html == null || html.isBlank()) {
            return ContentExtractionResult.empty();
        }

        try {
            Document doc = Jsoup.parse(html, url);
            ContentExtractionResult result = new ContentExtractionResult();

            // Remove unwanted tags
            for (String tag : REMOVE_TAGS) {
                doc.select(tag).remove();
            }

            // Find the main content container
            Element mainContent = findMainContent(doc);

            if (mainContent != null) {
                // Remove boilerplate from within content
                removeBoilerplate(mainContent);

                // Extract clean text
                result.cleanText = extractCleanText(mainContent);
                result.wordCount = countWords(result.cleanText);

                // Extract author
                result.author = extractAuthor(doc);

                // Extract categories and tags
                result.categories = extractCategories(doc);
                result.tags = extractTags(doc);
            } else {
                // Fallback: extract from body
                result.cleanText = extractCleanText(doc.body());
                result.wordCount = countWords(result.cleanText);
            }

            log.debug("Extracted {} words from {}", result.wordCount, url);
            return result;
        } catch (Exception e) {
            log.error("Error extracting content from {}: {}", url, e.getMessage());
            return ContentExtractionResult.empty();
        }
    }

    /**
     * Find the main content container using heuristics.
     */
    private Element findMainContent(Document doc) {
        // Try semantic elements first
        Element article = doc.select("article").first();
        if (article != null && hasSubstantialContent(article)) {
            return article;
        }

        Element main = doc.select("main").first();
        if (main != null && hasSubstantialContent(main)) {
            return main;
        }

        // Try common content classes/IDs
        String[] contentSelectors = {
                "[class*=article-content]", "[class*=post-content]",
                "[class*=entry-content]", "[class*=blog-content]",
                "[id*=article]", "[id*=content]", "[id*=post]",
                ".content", "#content", ".post", "#post",
                "[itemprop=articleBody]", "[property=articleBody]"
        };

        for (String selector : contentSelectors) {
            Elements elements = doc.select(selector);
            for (Element el : elements) {
                if (hasSubstantialContent(el) && !isBoilerplate(el)) {
                    return el;
                }
            }
        }

        // Fallback: find the largest text block
        return findLargestTextBlock(doc.body());
    }

    /**
     * Find the element with the most text content.
     */
    private Element findLargestTextBlock(Element root) {
        if (root == null) return null;

        Element best = null;
        int bestScore = 0;

        for (Element el : root.getAllElements()) {
            if (isBoilerplate(el)) continue;

            int score = calculateContentScore(el);
            if (score > bestScore) {
                bestScore = score;
                best = el;
            }
        }

        return best;
    }

    /**
     * Calculate a content score for an element.
     */
    private int calculateContentScore(Element el) {
        String tag = el.tagName().toLowerCase();

        // Skip certain tags
        if (REMOVE_TAGS.contains(tag) || tag.equals("html") || tag.equals("body")) {
            return 0;
        }

        int score = 0;

        // Text length contributes to score
        String text = el.ownText();
        score += text.split("\\s+").length;

        // Paragraphs are good
        score += el.select("p").size() * 10;

        // Headings in content are good
        score += el.select("h1, h2, h3").size() * 5;

        // Links ratio penalty (too many links = boilerplate)
        int linkCount = el.select("a").size();
        int wordCount = el.text().split("\\s+").length;
        if (wordCount > 0 && linkCount > 0) {
            double linkDensity = (double) linkCount / wordCount;
            if (linkDensity > 0.3) {
                score = (int) (score * 0.5);
            }
        }

        // Bonus for content patterns
        String classId = (el.attr("class") + " " + el.attr("id")).toLowerCase();
        for (String pattern : CONTENT_PATTERNS) {
            if (classId.contains(pattern)) {
                score += 50;
                break;
            }
        }

        // Penalty for boilerplate patterns
        for (String pattern : BOILERPLATE_PATTERNS) {
            if (classId.contains(pattern)) {
                score -= 100;
                break;
            }
        }

        return Math.max(0, score);
    }

    /**
     * Check if an element has substantial content.
     */
    private boolean hasSubstantialContent(Element el) {
        String text = el.text();
        int words = text.split("\\s+").length;
        return words >= 100;
    }

    /**
     * Check if an element is likely boilerplate.
     */
    private boolean isBoilerplate(Element el) {
        String classId = (el.attr("class") + " " + el.attr("id")).toLowerCase();
        for (String pattern : BOILERPLATE_PATTERNS) {
            if (classId.contains(pattern)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Remove boilerplate elements from content.
     */
    private void removeBoilerplate(Element content) {
        // Remove elements with boilerplate patterns
        for (String pattern : BOILERPLATE_PATTERNS) {
            content.select("[class*=" + pattern + "]").remove();
            content.select("[id*=" + pattern + "]").remove();
        }

        // Remove elements with low content scores
        for (Element el : content.children()) {
            if (isBoilerplate(el) || calculateContentScore(el) < 10) {
                el.remove();
            }
        }
    }

    /**
     * Extract clean text from content.
     */
    private String extractCleanText(Element content) {
        if (content == null) return "";

        StringBuilder text = new StringBuilder();
        extractTextRecursive(content, text);

        // Clean up the text
        String result = text.toString()
                .replaceAll("\\s+", " ") // Normalize whitespace
                .replaceAll("\\n\\s*\\n+", "\n\n") // Normalize paragraph breaks
                .trim();

        return result;
    }

    /**
     * Recursively extract text while preserving some structure.
     */
    private void extractTextRecursive(Element element, StringBuilder text) {
        for (Node child : element.childNodes()) {
            if (child instanceof TextNode) {
                String nodeText = ((TextNode) child).text().trim();
                if (!nodeText.isEmpty()) {
                    text.append(nodeText).append(" ");
                }
            } else if (child instanceof Element) {
                Element childEl = (Element) child;
                String tag = childEl.tagName().toLowerCase();

                // Skip removed tags
                if (REMOVE_TAGS.contains(tag)) continue;

                // Add breaks for block elements
                if (isBlockElement(tag)) {
                    text.append("\n");
                }

                extractTextRecursive(childEl, text);

                if (isBlockElement(tag)) {
                    text.append("\n");
                }
            }
        }
    }

    private boolean isBlockElement(String tag) {
        return Set.of("p", "div", "h1", "h2", "h3", "h4", "h5", "h6",
                "li", "blockquote", "br", "hr").contains(tag);
    }

    /**
     * Count words in text.
     */
    private int countWords(String text) {
        if (text == null || text.isBlank()) return 0;
        return text.split("\\s+").length;
    }

    /**
     * Extract author from the page.
     */
    private String extractAuthor(Document doc) {
        // Try structured data
        Element authorMeta = doc.select("meta[name=author]").first();
        if (authorMeta != null) {
            String author = authorMeta.attr("content").trim();
            if (!author.isEmpty()) return author;
        }

        // Try JSON-LD (handled separately in StructuredDataExtractorService)

        // Try common patterns
        String[] authorSelectors = {
                "[class*=author-name]", "[class*=author_name]",
                "[rel=author]", ".author", ".byline",
                "[itemprop=author]", "[property*=author]"
        };

        for (String selector : authorSelectors) {
            Element el = doc.select(selector).first();
            if (el != null) {
                String author = el.text().trim()
                        .replaceAll("^[Bb]y\\s+", "") // Remove "By " prefix
                        .trim();
                if (!author.isEmpty() && author.length() < 100) {
                    return author;
                }
            }
        }

        return null;
    }

    /**
     * Extract categories from the page.
     */
    private List<String> extractCategories(Document doc) {
        Set<String> categories = new LinkedHashSet<>();

        // Common category patterns
        String[] selectors = {
                "[rel=category]", "[class*=category]",
                ".cat-links a", ".categories a"
        };

        for (String selector : selectors) {
            for (Element el : doc.select(selector)) {
                String cat = el.text().trim();
                if (!cat.isEmpty() && cat.length() < 50) {
                    categories.add(cat);
                }
            }
        }

        return new ArrayList<>(categories);
    }

    /**
     * Extract tags from the page.
     */
    private List<String> extractTags(Document doc) {
        Set<String> tags = new LinkedHashSet<>();

        // Common tag patterns
        String[] selectors = {
                "[rel=tag]", "[class*=tag-link]",
                ".tags a", ".tag-links a", ".post-tags a"
        };

        for (String selector : selectors) {
            for (Element el : doc.select(selector)) {
                String tag = el.text().trim();
                if (!tag.isEmpty() && tag.length() < 50) {
                    tags.add(tag);
                }
            }
        }

        return new ArrayList<>(tags);
    }

    /**
     * Result of content extraction.
     */
    public static class ContentExtractionResult {
        public String cleanText;
        public int wordCount;
        public String author;
        public List<String> categories = new ArrayList<>();
        public List<String> tags = new ArrayList<>();

        public static ContentExtractionResult empty() {
            ContentExtractionResult result = new ContentExtractionResult();
            result.cleanText = "";
            result.wordCount = 0;
            return result;
        }
    }
}
