package com.growlyt.module.competitor.service.extraction;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Service for extracting JSON-LD structured data from HTML pages.
 * Detects schema.org types like Article, FAQ, HowTo, BreadcrumbList, etc.
 */
@Service
@Slf4j
public class StructuredDataExtractorService {

    private final ObjectMapper objectMapper;

    public StructuredDataExtractorService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Extract structured data from HTML.
     *
     * @param html The raw HTML
     * @param url The page URL
     * @return Extracted structured data
     */
    public StructuredDataResult extract(String html, String url) {
        if (html == null || html.isBlank()) {
            return StructuredDataResult.empty();
        }

        StructuredDataResult result = new StructuredDataResult();

        try {
            Document doc = Jsoup.parse(html, url);

            // Find all JSON-LD scripts
            Elements jsonLdScripts = doc.select("script[type=application/ld+json]");

            for (Element script : jsonLdScripts) {
                String json = script.html().trim();
                if (json.isEmpty()) continue;

                try {
                    parseJsonLd(json, result);
                } catch (Exception e) {
                    log.debug("Error parsing JSON-LD from {}: {}", url, e.getMessage());
                }
            }

            log.debug("Extracted {} schema types from {}: {}", result.schemaTypes.size(), url, result.schemaTypes);
        } catch (Exception e) {
            log.error("Error extracting structured data from {}: {}", url, e.getMessage());
        }

        return result;
    }

    /**
     * Parse a JSON-LD block.
     */
    private void parseJsonLd(String json, StructuredDataResult result) throws Exception {
        JsonNode root = objectMapper.readTree(json);

        if (root.isArray()) {
            // Handle array of schema objects
            for (JsonNode node : root) {
                processSchemaNode(node, result);
            }
        } else if (root.isObject()) {
            // Check for @graph (common in WordPress)
            if (root.has("@graph")) {
                JsonNode graph = root.get("@graph");
                if (graph.isArray()) {
                    for (JsonNode node : graph) {
                        processSchemaNode(node, result);
                    }
                }
            } else {
                processSchemaNode(root, result);
            }
        }
    }

    /**
     * Process a single schema node.
     */
    private void processSchemaNode(JsonNode node, StructuredDataResult result) {
        if (!node.isObject()) return;

        String type = getSchemaType(node);
        if (type == null) return;

        result.schemaTypes.add(type);

        // Extract specific data based on type
        switch (type) {
            case "Article":
            case "NewsArticle":
            case "BlogPosting":
            case "TechArticle":
                extractArticleData(node, result);
                break;

            case "FAQPage":
                extractFaqData(node, result);
                break;

            case "HowTo":
                extractHowToData(node, result);
                break;

            case "BreadcrumbList":
                extractBreadcrumbData(node, result);
                break;

            case "Organization":
            case "LocalBusiness":
                extractOrganizationData(node, result);
                break;

            case "Product":
                extractProductData(node, result);
                break;

            case "WebPage":
                extractWebPageData(node, result);
                break;
        }
    }

    /**
     * Get the schema type from a node.
     */
    private String getSchemaType(JsonNode node) {
        JsonNode typeNode = node.get("@type");
        if (typeNode == null) return null;

        if (typeNode.isArray() && typeNode.size() > 0) {
            return typeNode.get(0).asText();
        } else if (typeNode.isTextual()) {
            return typeNode.asText();
        }

        return null;
    }

    /**
     * Extract Article schema data.
     */
    private void extractArticleData(JsonNode node, StructuredDataResult result) {
        // Headline
        if (node.has("headline")) {
            result.articleHeadline = node.get("headline").asText();
        }

        // Published date
        if (node.has("datePublished")) {
            result.publishedDate = parseDate(node.get("datePublished").asText());
        }

        // Modified date
        if (node.has("dateModified")) {
            result.modifiedDate = parseDate(node.get("dateModified").asText());
        }

        // Author
        if (node.has("author")) {
            JsonNode author = node.get("author");
            if (author.isObject() && author.has("name")) {
                result.author = author.get("name").asText();
            } else if (author.isArray() && author.size() > 0) {
                JsonNode firstAuthor = author.get(0);
                if (firstAuthor.has("name")) {
                    result.author = firstAuthor.get("name").asText();
                }
            } else if (author.isTextual()) {
                result.author = author.asText();
            }
        }

        // Word count
        if (node.has("wordCount")) {
            try {
                result.wordCount = node.get("wordCount").asInt();
            } catch (Exception ignored) {}
        }
    }

    /**
     * Extract FAQ schema data.
     */
    private void extractFaqData(JsonNode node, StructuredDataResult result) {
        result.hasFaqSchema = true;

        if (node.has("mainEntity")) {
            JsonNode questions = node.get("mainEntity");
            if (questions.isArray()) {
                result.faqQuestionCount = questions.size();

                result.faqQuestions = new ArrayList<>();
                for (JsonNode q : questions) {
                    if (q.has("name")) {
                        result.faqQuestions.add(q.get("name").asText());
                    }
                }
            }
        }
    }

    /**
     * Extract HowTo schema data.
     */
    private void extractHowToData(JsonNode node, StructuredDataResult result) {
        result.hasHowToSchema = true;

        if (node.has("name")) {
            result.howToName = node.get("name").asText();
        }

        if (node.has("step")) {
            JsonNode steps = node.get("step");
            if (steps.isArray()) {
                result.howToStepCount = steps.size();
            }
        }

        if (node.has("totalTime")) {
            result.howToTotalTime = node.get("totalTime").asText();
        }
    }

    /**
     * Extract BreadcrumbList schema data.
     */
    private void extractBreadcrumbData(JsonNode node, StructuredDataResult result) {
        result.hasBreadcrumbSchema = true;

        if (node.has("itemListElement")) {
            JsonNode items = node.get("itemListElement");
            if (items.isArray()) {
                result.breadcrumbItems = new ArrayList<>();
                for (JsonNode item : items) {
                    if (item.has("name")) {
                        result.breadcrumbItems.add(item.get("name").asText());
                    } else if (item.has("item") && item.get("item").has("name")) {
                        result.breadcrumbItems.add(item.get("item").get("name").asText());
                    }
                }
            }
        }
    }

    /**
     * Extract Organization schema data.
     */
    private void extractOrganizationData(JsonNode node, StructuredDataResult result) {
        if (node.has("name")) {
            result.organizationName = node.get("name").asText();
        }
    }

    /**
     * Extract Product schema data.
     */
    private void extractProductData(JsonNode node, StructuredDataResult result) {
        result.hasProductSchema = true;

        if (node.has("name")) {
            result.productName = node.get("name").asText();
        }

        if (node.has("aggregateRating")) {
            JsonNode rating = node.get("aggregateRating");
            if (rating.has("ratingValue")) {
                try {
                    result.productRating = rating.get("ratingValue").asDouble();
                } catch (Exception ignored) {}
            }
            if (rating.has("reviewCount")) {
                try {
                    result.productReviewCount = rating.get("reviewCount").asInt();
                } catch (Exception ignored) {}
            }
        }
    }

    /**
     * Extract WebPage schema data.
     */
    private void extractWebPageData(JsonNode node, StructuredDataResult result) {
        if (node.has("name")) {
            result.webPageName = node.get("name").asText();
        }
        if (node.has("description")) {
            result.webPageDescription = node.get("description").asText();
        }
    }

    /**
     * Parse an ISO date string to Instant.
     */
    private Instant parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;

        try {
            // Handle various formats
            if (dateStr.contains("T")) {
                return java.time.OffsetDateTime.parse(dateStr).toInstant();
            } else if (dateStr.length() == 10) {
                return java.time.LocalDate.parse(dateStr)
                        .atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
            }
        } catch (Exception e) {
            log.debug("Could not parse date: {}", dateStr);
        }
        return null;
    }

    /**
     * Result of structured data extraction.
     */
    public static class StructuredDataResult {
        public Set<String> schemaTypes = new LinkedHashSet<>();

        // Article data
        public String articleHeadline;
        public Instant publishedDate;
        public Instant modifiedDate;
        public String author;
        public Integer wordCount;

        // FAQ data
        public boolean hasFaqSchema = false;
        public int faqQuestionCount = 0;
        public List<String> faqQuestions;

        // HowTo data
        public boolean hasHowToSchema = false;
        public String howToName;
        public int howToStepCount = 0;
        public String howToTotalTime;

        // Breadcrumb data
        public boolean hasBreadcrumbSchema = false;
        public List<String> breadcrumbItems;

        // Organization data
        public String organizationName;

        // Product data
        public boolean hasProductSchema = false;
        public String productName;
        public Double productRating;
        public Integer productReviewCount;

        // WebPage data
        public String webPageName;
        public String webPageDescription;

        public static StructuredDataResult empty() {
            return new StructuredDataResult();
        }

        public List<String> getSchemaTypesList() {
            return new ArrayList<>(schemaTypes);
        }
    }
}
