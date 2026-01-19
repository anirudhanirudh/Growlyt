package com.growlyt.module.competitor.service.extraction;

import com.growlyt.module.competitor.entity.LinkContext;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Duration;
import java.util.*;

/**
 * Service for extracting SEO signals from HTML pages.
 * Extracts title, meta tags, headings, schema, canonicals, etc.
 */
@Service
@Slf4j
public class PageSeoExtractorService {

    private final WebClient webClient;

    public PageSeoExtractorService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(5 * 1024 * 1024)) // 5MB
                .build();
    }

    /**
     * Fetch and extract SEO data from a URL.
     *
     * @param url The URL to extract from
     * @return Extracted SEO data
     */
    public SeoExtractionResult extract(String url) {
        log.debug("Extracting SEO data from: {}", url);

        try {
            FetchResult fetchResult = fetchPage(url);
            if (fetchResult == null || fetchResult.html == null) {
                return SeoExtractionResult.failed(url, "Failed to fetch page");
            }

            Document doc = Jsoup.parse(fetchResult.html, url);
            SeoExtractionResult result = new SeoExtractionResult();
            result.url = url;
            result.finalUrl = fetchResult.finalUrl;
            result.httpStatus = fetchResult.httpStatus;

            // Extract core SEO elements
            extractTitle(doc, result);
            extractMetaDescription(doc, result);
            extractHeadings(doc, result);
            extractCanonical(doc, url, result);
            extractRobotsDirectives(doc, fetchResult.headers, result);
            extractLinks(doc, url, result);

            // Store raw HTML for content extraction
            result.rawHtml = fetchResult.html;

            log.debug("Extracted SEO data from {}: title='{}', h1='{}', {} internal links",
                    url, result.title, result.h1, result.internalLinks.size());

            return result;
        } catch (Exception e) {
            log.error("Error extracting SEO data from {}: {}", url, e.getMessage());
            return SeoExtractionResult.failed(url, e.getMessage());
        }
    }

    /**
     * Fetch a page with redirect following.
     */
    private FetchResult fetchPage(String url) {
        try {
            return webClient.get()
                    .uri(url)
                    .header("User-Agent", "GrowlytBot/1.0 (+https://growlyt.site/bot)")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .exchangeToMono(response -> {
                        FetchResult result = new FetchResult();
                        result.httpStatus = response.statusCode().value();
                        result.headers = new HashMap<>();

                        response.headers().asHttpHeaders().forEach((key, values) -> {
                            if (!values.isEmpty()) {
                                result.headers.put(key.toLowerCase(), values.get(0));
                            }
                        });

                        // Get final URL after redirects
                        String location = result.headers.get("location");
                        result.finalUrl = location != null ? location : url;

                        if (response.statusCode().is2xxSuccessful()) {
                            return response.bodyToMono(String.class)
                                    .map(html -> {
                                        result.html = html;
                                        return result;
                                    });
                        } else {
                            return Mono.just(result);
                        }
                    })
                    .timeout(Duration.ofSeconds(30))
                    .onErrorResume(e -> {
                        log.warn("Failed to fetch {}: {}", url, e.getMessage());
                        return Mono.empty();
                    })
                    .block();
        } catch (Exception e) {
            log.error("Error fetching {}: {}", url, e.getMessage());
            return null;
        }
    }

    /**
     * Extract title tag.
     */
    private void extractTitle(Document doc, SeoExtractionResult result) {
        Element titleElement = doc.select("title").first();
        if (titleElement != null) {
            result.title = titleElement.text().trim();
        }

        // Also check og:title
        Element ogTitle = doc.select("meta[property=og:title]").first();
        if (ogTitle != null) {
            result.ogTitle = ogTitle.attr("content").trim();
        }
    }

    /**
     * Extract meta description.
     */
    private void extractMetaDescription(Document doc, SeoExtractionResult result) {
        Element metaDesc = doc.select("meta[name=description]").first();
        if (metaDesc != null) {
            result.metaDescription = metaDesc.attr("content").trim();
        }

        // Also check og:description
        Element ogDesc = doc.select("meta[property=og:description]").first();
        if (ogDesc != null) {
            result.ogDescription = ogDesc.attr("content").trim();
        }
    }

    /**
     * Extract H1 and H2 headings.
     */
    private void extractHeadings(Document doc, SeoExtractionResult result) {
        // H1
        Element h1 = doc.select("h1").first();
        if (h1 != null) {
            result.h1 = h1.text().trim();
        }

        // H2s
        result.h2s = new ArrayList<>();
        for (Element h2 : doc.select("h2")) {
            String text = h2.text().trim();
            if (!text.isEmpty() && text.length() < 200) {
                result.h2s.add(text);
            }
        }
    }

    /**
     * Extract canonical URL.
     */
    private void extractCanonical(Document doc, String pageUrl, SeoExtractionResult result) {
        Element canonical = doc.select("link[rel=canonical]").first();
        if (canonical != null) {
            String href = canonical.attr("href").trim();
            if (!href.isEmpty()) {
                result.canonicalUrl = resolveUrl(pageUrl, href);
            }
        }
    }

    /**
     * Extract robots directives.
     */
    private void extractRobotsDirectives(Document doc, Map<String, String> headers, SeoExtractionResult result) {
        result.isIndexable = true;

        // Check meta robots
        Element metaRobots = doc.select("meta[name=robots]").first();
        if (metaRobots != null) {
            String content = metaRobots.attr("content").toLowerCase();
            if (content.contains("noindex")) {
                result.isIndexable = false;
            }
            result.metaRobots = content;
        }

        // Check X-Robots-Tag header
        if (headers != null) {
            String xRobots = headers.get("x-robots-tag");
            if (xRobots != null && xRobots.toLowerCase().contains("noindex")) {
                result.isIndexable = false;
            }
        }
    }

    /**
     * Extract and categorize links.
     */
    private void extractLinks(Document doc, String pageUrl, SeoExtractionResult result) {
        result.internalLinks = new ArrayList<>();
        result.externalLinks = new ArrayList<>();

        String pageDomain;
        try {
            pageDomain = new URI(pageUrl).getHost();
        } catch (Exception e) {
            pageDomain = "";
        }

        Elements allLinks = doc.select("a[href]");
        for (Element link : allLinks) {
            String href = link.attr("href").trim();
            if (href.isEmpty() || href.startsWith("#") || href.startsWith("javascript:") ||
                href.startsWith("mailto:") || href.startsWith("tel:")) {
                continue;
            }

            String absoluteUrl = resolveUrl(pageUrl, href);
            if (absoluteUrl == null) continue;

            ExtractedLink extractedLink = new ExtractedLink();
            extractedLink.url = absoluteUrl;
            extractedLink.anchorText = link.text().trim();
            extractedLink.isNofollow = link.attr("rel").toLowerCase().contains("nofollow");
            extractedLink.context = detectLinkContext(link);

            try {
                String linkDomain = new URI(absoluteUrl).getHost();
                if (linkDomain != null && linkDomain.equalsIgnoreCase(pageDomain)) {
                    result.internalLinks.add(extractedLink);
                } else {
                    result.externalLinks.add(extractedLink);
                }
            } catch (Exception e) {
                // Skip malformed URLs
            }
        }

        result.internalLinkCount = result.internalLinks.size();
        result.externalLinkCount = result.externalLinks.size();
    }

    /**
     * Detect the context where a link appears.
     */
    private LinkContext detectLinkContext(Element link) {
        Element parent = link.parent();
        int depth = 0;

        while (parent != null && depth < 10) {
            String tag = parent.tagName().toLowerCase();
            String classAttr = parent.attr("class").toLowerCase();
            String idAttr = parent.attr("id").toLowerCase();
            String roleAttr = parent.attr("role").toLowerCase();

            // Navigation
            if (tag.equals("nav") || classAttr.contains("nav") || idAttr.contains("nav") ||
                roleAttr.equals("navigation") || classAttr.contains("menu")) {
                return LinkContext.NAVIGATION;
            }

            // Header
            if (tag.equals("header") || classAttr.contains("header") || idAttr.contains("header")) {
                return LinkContext.HEADER;
            }

            // Footer
            if (tag.equals("footer") || classAttr.contains("footer") || idAttr.contains("footer")) {
                return LinkContext.FOOTER;
            }

            // Sidebar
            if (tag.equals("aside") || classAttr.contains("sidebar") || idAttr.contains("sidebar") ||
                classAttr.contains("widget")) {
                return LinkContext.SIDEBAR;
            }

            // Author
            if (classAttr.contains("author") || idAttr.contains("author") ||
                classAttr.contains("byline")) {
                return LinkContext.AUTHOR;
            }

            // Article/main content
            if (tag.equals("article") || tag.equals("main") ||
                classAttr.contains("content") || classAttr.contains("post") ||
                classAttr.contains("article") || classAttr.contains("entry")) {
                return LinkContext.BODY;
            }

            parent = parent.parent();
            depth++;
        }

        return LinkContext.BODY; // Default to body
    }

    /**
     * Resolve a relative URL to absolute.
     */
    private String resolveUrl(String baseUrl, String href) {
        try {
            if (href.startsWith("http://") || href.startsWith("https://")) {
                return href;
            }
            return new URI(baseUrl).resolve(href).toString();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Result of fetching a page.
     */
    private static class FetchResult {
        String html;
        String finalUrl;
        int httpStatus;
        Map<String, String> headers;
    }

    /**
     * Result of SEO extraction.
     */
    public static class SeoExtractionResult {
        public String url;
        public String finalUrl;
        public int httpStatus;
        public boolean success = true;
        public String error;

        // Title
        public String title;
        public String ogTitle;

        // Meta
        public String metaDescription;
        public String ogDescription;
        public String metaRobots;
        public boolean isIndexable = true;

        // Headings
        public String h1;
        public List<String> h2s = new ArrayList<>();

        // Canonical
        public String canonicalUrl;

        // Links
        public List<ExtractedLink> internalLinks = new ArrayList<>();
        public List<ExtractedLink> externalLinks = new ArrayList<>();
        public int internalLinkCount;
        public int externalLinkCount;

        // Raw HTML for further processing
        public String rawHtml;

        public static SeoExtractionResult failed(String url, String error) {
            SeoExtractionResult result = new SeoExtractionResult();
            result.url = url;
            result.success = false;
            result.error = error;
            return result;
        }
    }

    /**
     * Extracted link with metadata.
     */
    public static class ExtractedLink {
        public String url;
        public String anchorText;
        public boolean isNofollow;
        public LinkContext context;
    }
}
