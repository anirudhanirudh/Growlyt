package com.growlyt.module.onboarding.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service to analyze website content for business profile generation.
 */
@Service
@Slf4j
public class WebsiteAnalyzerService {

    private final WebClient webClient;

    public WebsiteAnalyzerService() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    /**
     * Analyze a website URL and extract business information.
     */
    public WebsiteAnalysis analyzeWebsite(String url) {
        try {
            // Normalize URL
            url = normalizeUrl(url);
            log.info("Analyzing website: {}", url);

            // Fetch the page
            String html = fetchPage(url);
            if (html == null || html.isBlank()) {
                return WebsiteAnalysis.builder()
                        .url(url)
                        .success(false)
                        .error("Failed to fetch website content")
                        .build();
            }

            // Parse the HTML
            Document doc = Jsoup.parse(html);
            doc.setBaseUri(url);

            // Extract information
            WebsiteAnalysis analysis = WebsiteAnalysis.builder()
                    .url(url)
                    .success(true)
                    .title(extractTitle(doc))
                    .metaDescription(extractMetaDescription(doc))
                    .headings(extractHeadings(doc))
                    .paragraphs(extractParagraphs(doc))
                    .links(extractLinks(doc))
                    .socialLinks(extractSocialLinks(doc))
                    .contactInfo(extractContactInfo(doc))
                    .logoUrl(extractLogo(doc))
                    .productsServices(extractProductsServices(doc))
                    .aboutContent(extractAboutContent(doc))
                    .testimonials(extractTestimonials(doc))
                    .keywords(extractKeywords(doc))
                    .build();

            // Create summary text for AI
            analysis.setSummaryText(createSummaryText(analysis));

            return analysis;

        } catch (Exception e) {
            log.error("Failed to analyze website: {}", url, e);
            return WebsiteAnalysis.builder()
                    .url(url)
                    .success(false)
                    .error(e.getMessage())
                    .build();
        }
    }

    private String normalizeUrl(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        return url;
    }

    private String fetchPage(String url) {
        try {
            return webClient.get()
                    .uri(url)
                    .header("User-Agent", "Mozilla/5.0 (compatible; Growlyt/1.0; +https://growlyt.com)")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
        } catch (Exception e) {
            log.warn("Failed to fetch page: {}", e.getMessage());
            return null;
        }
    }

    private String extractTitle(Document doc) {
        Element title = doc.selectFirst("title");
        if (title != null) {
            return title.text().trim();
        }
        Element h1 = doc.selectFirst("h1");
        return h1 != null ? h1.text().trim() : "";
    }

    private String extractMetaDescription(Document doc) {
        Element meta = doc.selectFirst("meta[name=description]");
        if (meta != null) {
            return meta.attr("content").trim();
        }
        Element ogDesc = doc.selectFirst("meta[property=og:description]");
        return ogDesc != null ? ogDesc.attr("content").trim() : "";
    }

    private List<String> extractHeadings(Document doc) {
        List<String> headings = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Elements hs = doc.select("h" + i);
            for (Element h : hs) {
                String text = h.text().trim();
                if (!text.isBlank() && text.length() > 3 && text.length() < 200) {
                    headings.add(text);
                }
            }
        }
        return headings.stream().distinct().limit(20).collect(Collectors.toList());
    }

    private List<String> extractParagraphs(Document doc) {
        List<String> paragraphs = new ArrayList<>();
        Elements ps = doc.select("p, .description, .intro, .about-text, .content p");
        for (Element p : ps) {
            String text = p.text().trim();
            if (text.length() > 50 && text.length() < 1000) {
                paragraphs.add(text);
            }
        }
        return paragraphs.stream().distinct().limit(15).collect(Collectors.toList());
    }

    private List<String> extractLinks(Document doc) {
        List<String> links = new ArrayList<>();
        Elements anchors = doc.select("nav a, .menu a, .navigation a");
        for (Element a : anchors) {
            String text = a.text().trim();
            if (!text.isBlank() && text.length() < 50) {
                links.add(text);
            }
        }
        return links.stream().distinct().limit(20).collect(Collectors.toList());
    }

    private Map<String, String> extractSocialLinks(Document doc) {
        Map<String, String> social = new HashMap<>();
        String[] platforms = {"facebook", "twitter", "linkedin", "instagram", "youtube", "tiktok", "pinterest"};

        for (String platform : platforms) {
            Elements links = doc.select("a[href*=" + platform + "]");
            if (!links.isEmpty()) {
                social.put(platform, links.first().attr("abs:href"));
            }
        }

        return social;
    }

    private Map<String, String> extractContactInfo(Document doc) {
        Map<String, String> contact = new HashMap<>();

        // Email
        Elements emails = doc.select("a[href^=mailto:]");
        if (!emails.isEmpty()) {
            contact.put("email", emails.first().attr("href").replace("mailto:", ""));
        }

        // Phone
        Elements phones = doc.select("a[href^=tel:]");
        if (!phones.isEmpty()) {
            contact.put("phone", phones.first().attr("href").replace("tel:", ""));
        }

        // Address - look for common patterns
        Elements addresses = doc.select(".address, address, .location, .contact-address");
        if (!addresses.isEmpty()) {
            contact.put("address", addresses.first().text().trim());
        }

        return contact;
    }

    private String extractLogo(Document doc) {
        // Try common logo selectors
        String[] selectors = {
                "img.logo", "img#logo", ".logo img", "#logo img",
                "header img", ".navbar-brand img", "a.brand img",
                "meta[property=og:image]"
        };

        for (String selector : selectors) {
            Element img = doc.selectFirst(selector);
            if (img != null) {
                String src = img.tagName().equals("meta") ? img.attr("content") : img.attr("abs:src");
                if (!src.isBlank()) {
                    return src;
                }
            }
        }

        return null;
    }

    private List<String> extractProductsServices(Document doc) {
        List<String> items = new ArrayList<>();

        // Look for common product/service sections
        String[] selectors = {
                ".services li", ".products li", ".offerings li",
                ".service-item h3", ".product-item h3",
                ".service-card h3", ".product-card h3",
                ".services h3", ".products h3"
        };

        for (String selector : selectors) {
            Elements elements = doc.select(selector);
            for (Element e : elements) {
                String text = e.text().trim();
                if (!text.isBlank() && text.length() < 100) {
                    items.add(text);
                }
            }
        }

        return items.stream().distinct().limit(15).collect(Collectors.toList());
    }

    private String extractAboutContent(Document doc) {
        // Look for about section
        String[] selectors = {
                "#about", ".about", ".about-us", ".about-section",
                "section.about", ".company-info", ".mission"
        };

        for (String selector : selectors) {
            Element section = doc.selectFirst(selector);
            if (section != null) {
                String text = section.text().trim();
                if (text.length() > 100) {
                    return text.length() > 2000 ? text.substring(0, 2000) : text;
                }
            }
        }

        return null;
    }

    private List<String> extractTestimonials(Document doc) {
        List<String> testimonials = new ArrayList<>();

        String[] selectors = {
                ".testimonial", ".review", ".quote", ".client-feedback",
                ".testimonial-text", ".review-text", "blockquote"
        };

        for (String selector : selectors) {
            Elements elements = doc.select(selector);
            for (Element e : elements) {
                String text = e.text().trim();
                if (text.length() > 30 && text.length() < 500) {
                    testimonials.add(text);
                }
            }
        }

        return testimonials.stream().distinct().limit(5).collect(Collectors.toList());
    }

    private List<String> extractKeywords(Document doc) {
        List<String> keywords = new ArrayList<>();

        // Meta keywords
        Element meta = doc.selectFirst("meta[name=keywords]");
        if (meta != null) {
            String content = meta.attr("content");
            keywords.addAll(Arrays.asList(content.split(",")));
        }

        return keywords.stream()
                .map(String::trim)
                .filter(k -> !k.isBlank())
                .distinct()
                .limit(20)
                .collect(Collectors.toList());
    }

    private String createSummaryText(WebsiteAnalysis analysis) {
        StringBuilder sb = new StringBuilder();

        sb.append("# Website Analysis Summary\n\n");

        sb.append("## Title\n").append(analysis.getTitle()).append("\n\n");

        if (analysis.getMetaDescription() != null && !analysis.getMetaDescription().isBlank()) {
            sb.append("## Description\n").append(analysis.getMetaDescription()).append("\n\n");
        }

        if (!analysis.getHeadings().isEmpty()) {
            sb.append("## Key Headings\n");
            analysis.getHeadings().forEach(h -> sb.append("- ").append(h).append("\n"));
            sb.append("\n");
        }

        if (!analysis.getParagraphs().isEmpty()) {
            sb.append("## Content\n");
            analysis.getParagraphs().forEach(p -> sb.append(p).append("\n\n"));
        }

        if (analysis.getAboutContent() != null) {
            sb.append("## About Section\n").append(analysis.getAboutContent()).append("\n\n");
        }

        if (!analysis.getProductsServices().isEmpty()) {
            sb.append("## Products/Services\n");
            analysis.getProductsServices().forEach(ps -> sb.append("- ").append(ps).append("\n"));
            sb.append("\n");
        }

        if (!analysis.getTestimonials().isEmpty()) {
            sb.append("## Testimonials\n");
            analysis.getTestimonials().forEach(t -> sb.append("\"").append(t).append("\"\n\n"));
        }

        return sb.toString();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WebsiteAnalysis {
        private String url;
        private boolean success;
        private String error;
        private String title;
        private String metaDescription;
        private List<String> headings;
        private List<String> paragraphs;
        private List<String> links;
        private Map<String, String> socialLinks;
        private Map<String, String> contactInfo;
        private String logoUrl;
        private List<String> productsServices;
        private String aboutContent;
        private List<String> testimonials;
        private List<String> keywords;
        private String summaryText;
    }
}
